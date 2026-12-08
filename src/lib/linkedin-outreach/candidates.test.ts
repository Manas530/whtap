import { describe, expect, it } from "vitest";
import {
  SAMPLE_LINKEDIN_CSV,
  exportCandidatesToCsv,
  generateOutreachMessage,
  parseCandidatesCsv,
  scoreAndRankCandidates,
} from "./candidates";

describe("linkedin-outreach candidates", () => {
  it("parses the sample CSV and skips header + malformed rows", () => {
    const parsed = parseCandidatesCsv(
      `${SAMPLE_LINKEDIN_CSV}\nIncomplete,Row\n`,
    );
    expect(parsed).toHaveLength(3);
    expect(parsed[0]).toMatchObject({
      name: "John Doe",
      title: "Senior Java Developer",
      company: "Infosys",
      location: "Bangalore",
      skills: "Java|Spring Boot|AWS",
      profileUrl: "https://linkedin.com/in/johndoe",
    });
  });

  it("scores titles (+40), skills (+20), caps at 100, and sorts descending", () => {
    const parsed = parseCandidatesCsv(SAMPLE_LINKEDIN_CSV);
    const ranked = scoreAndRankCandidates(parsed, {
      titles: "Java Developer, Backend Developer",
      skills: "Java, Spring Boot, AWS, Microservices",
      senderName: "Manas",
    });

    // John Doe: Java Developer (+40) + Java (+20) + Spring Boot (+20) + AWS (+20) = 100
    expect(ranked[0].name).toBe("John Doe");
    expect(ranked[0].score).toBe(100);
    expect(ranked[0].whyMatched).toContain("Matched title: Java Developer;");
    expect(ranked[0].message).toContain("Regards,\nManas");

    // Mike Johnson: Java (+20) + AWS (+20) = 40; Jane Smith: Backend Developer (+40) + Microservices (+20) = 60
    expect(ranked[1].name).toBe("Jane Smith");
    expect(ranked[1].score).toBe(60);
    expect(ranked[2].name).toBe("Mike Johnson");
    expect(ranked[2].score).toBe(40);
  });

  it("omits company clause when company is Not Available", () => {
    const msg = generateOutreachMessage({
      name: "Alice Brown",
      title: "QA Engineer",
      company: "Not Available",
      skills: "Playwright",
    });
    expect(msg).toContain("I noticed your experience as QA Engineer.");
    expect(msg).not.toContain("Not Available");
  });

  it("exports ranked candidates as Excel-friendly CSV with escaped newlines", () => {
    const ranked = scoreAndRankCandidates(
      parseCandidatesCsv(SAMPLE_LINKEDIN_CSV),
      { titles: "Java Developer", skills: "Java, AWS" },
    );
    const csv = exportCandidatesToCsv(ranked);
    expect(csv.startsWith("\uFEFFName,Title,Company,Location,Score,Skills,Why Matched,Generated Message,LinkedIn URL")).toBe(true);
    expect(csv).toContain("John Doe,Senior Java Developer,Infosys,Bangalore,80,");
  });
});
