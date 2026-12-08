/**
 * LinkedIn Outreach candidate parsing, scoring, outreach message generation,
 * and CSV export — ported from `linkedin-outreach-bot` so it runs natively
 * inside the Next.js `/inbox` UI on Vercel without requiring a local JVM.
 */

export interface LinkedInCandidate {
  id: string;
  name: string;
  title: string;
  company: string;
  location: string;
  skills: string;
  profileUrl: string;
  score: number;
  whyMatched: string;
  message: string;
}

export interface SearchCriteriaInput {
  titles: string;
  skills: string;
  senderName?: string;
}

export const DEFAULT_TITLES = "Java Developer, Backend Developer";
export const DEFAULT_SKILLS = "Java, Spring Boot, AWS, Microservices";
export const DEFAULT_SENDER_NAME = "Asif";

/**
 * Default sample rows from `linkedin-outreach-bot/linkedin_export.csv` so users
 * can preview scoring and outreach generation immediately without uploading a file.
 */
export const SAMPLE_LINKEDIN_CSV = `Name,Title,Company,Location,Skills,ProfileUrl
John Doe,Senior Java Developer,Infosys,Bangalore,Java|Spring Boot|AWS,https://linkedin.com/in/johndoe
Jane Smith,Backend Developer,TCS,Hyderabad,Microservices|Docker,https://linkedin.com/in/janesmith
Mike Johnson,Java Engineer,Wipro,Pune,Java|AWS|Kafka,https://linkedin.com/in/mikejohnson`;

/**
 * Parse a single CSV line respecting RFC-4180 double-quoted fields.
 */
function splitCsvLine(line: string): string[] {
  const fields: string[] = [];
  let current = "";
  let inQuotes = false;

  for (let i = 0; i < line.length; i++) {
    const ch = line[i];
    if (ch === '"') {
      if (inQuotes && line[i + 1] === '"') {
        current += '"';
        i++;
      } else {
        inQuotes = !inQuotes;
      }
    } else if (ch === "," && !inQuotes) {
      fields.push(current.trim());
      current = "";
    } else {
      current += ch;
    }
  }
  fields.push(current.trim());
  return fields;
}

/**
 * Parse candidate rows from a `linkedin_export.csv` payload.
 * Mirrors `CsvReaderService.java`: expects 6 columns
 * (`Name,Title,Company,Location,Skills,ProfileUrl`) and skips invalid rows.
 */
export function parseCandidatesCsv(csvText: string): Omit<LinkedInCandidate, "score" | "whyMatched" | "message">[] {
  const lines = csvText
    .replace(/^\uFEFF/, "")
    .split(/\r?\n/)
    .map((l) => l.trim())
    .filter(Boolean);

  if (lines.length === 0) return [];

  const firstFields = splitCsvLine(lines[0]).map((f) => f.toLowerCase());
  const hasHeader =
    firstFields[0] === "name" &&
    (firstFields[1]?.includes("title") || firstFields.length >= 6);

  const dataLines = hasHeader ? lines.slice(1) : lines;
  const candidates: Omit<LinkedInCandidate, "score" | "whyMatched" | "message">[] = [];

  for (let idx = 0; idx < dataLines.length; idx++) {
    const cols = splitCsvLine(dataLines[idx]);
    if (cols.length < 6 || !cols[0]) continue;

    candidates.push({
      id: `cand-${idx}-${cols[0].toLowerCase().replace(/[^a-z0-9]+/g, "-")}`,
      name: cols[0],
      title: cols[1],
      company: cols[2],
      location: cols[3],
      skills: cols[4],
      profileUrl: cols[5],
    });
  }

  return candidates;
}

/**
 * Generate a personalized outreach message for a candidate.
 * Mirrors `MessageGeneratorService.java`.
 */
export function generateOutreachMessage(
  candidate: Pick<LinkedInCandidate, "name" | "title" | "company" | "skills">,
  senderName = DEFAULT_SENDER_NAME,
): string {
  const firstName = candidate.name.trim().split(/\s+/)[0] || "there";
  const company = candidate.company?.trim();
  const companyPart =
    company && company !== "Not Available" ? ` at ${company}` : "";
  const signOff = senderName.trim() || DEFAULT_SENDER_NAME;

  return (
    `Hi ${firstName},\n\n` +
    `I noticed your experience as ${candidate.title}${companyPart}.\n\n` +
    `Your background in ${candidate.skills} aligns well with opportunities I'm currently working on.\n\n` +
    `I'd love to connect and share more details.\n\n` +
    `Regards,\n` +
    signOff
  );
}

/**
 * Score and rank candidates against comma-separated title & skill criteria,
 * then generate personalized outreach messages.
 * Mirrors `CandidateScoreService.java` (+40 per title match, +20 per skill match, capped at 100).
 */
export function scoreAndRankCandidates(
  rawCandidates: Omit<LinkedInCandidate, "score" | "whyMatched" | "message">[],
  criteria: SearchCriteriaInput,
): LinkedInCandidate[] {
  const titles = criteria.titles
    .split(",")
    .map((t) => t.trim())
    .filter(Boolean);
  const skills = criteria.skills
    .split(",")
    .map((s) => s.trim())
    .filter(Boolean);

  const scored = rawCandidates.map((candidate) => {
    let score = 0;
    const reasons: string[] = [];
    const candidateTitle = candidate.title.toLowerCase();
    const candidateSkills = candidate.skills.toLowerCase();

    for (const title of titles) {
      if (candidateTitle.includes(title.toLowerCase())) {
        score += 40;
        reasons.push(`Matched title: ${title}; `);
      }
    }

    for (const skill of skills) {
      if (candidateSkills.includes(skill.toLowerCase())) {
        score += 20;
        reasons.push(`Matched skill: ${skill}; `);
      }
    }

    const cappedScore = Math.min(100, score);

    return {
      ...candidate,
      score: cappedScore,
      whyMatched: reasons.join(""),
      message: generateOutreachMessage(candidate, criteria.senderName),
    };
  });

  scored.sort((a, b) => b.score - a.score);
  return scored;
}

function escapeCsvCell(value: string | number): string {
  const str = String(value ?? "");
  if (/[",\r\n]/.test(str)) {
    return `"${str.replace(/"/g, '""')}"`;
  }
  return str;
}

/**
 * Serialize ranked candidates to UTF-8 BOM CSV (Excel-ready).
 */
export function exportCandidatesToCsv(candidates: LinkedInCandidate[]): string {
  const header = [
    "Name",
    "Title",
    "Company",
    "Location",
    "Score",
    "Skills",
    "Why Matched",
    "Generated Message",
    "LinkedIn URL",
  ].join(",");

  const rows = candidates.map((c) =>
    [
      escapeCsvCell(c.name),
      escapeCsvCell(c.title),
      escapeCsvCell(c.company),
      escapeCsvCell(c.location),
      escapeCsvCell(c.score),
      escapeCsvCell(c.skills),
      escapeCsvCell(c.whyMatched),
      escapeCsvCell(c.message),
      escapeCsvCell(c.profileUrl),
    ].join(","),
  );

  return `\uFEFF${[header, ...rows].join("\r\n")}`;
}
