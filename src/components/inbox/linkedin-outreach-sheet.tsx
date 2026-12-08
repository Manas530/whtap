"use client";

import { useState, useRef, useMemo, useCallback } from "react";
import {
  Sheet,
  SheetContent,
  SheetDescription,
  SheetHeader,
  SheetTitle,
} from "@/components/ui/sheet";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Badge } from "@/components/ui/badge";
import { Textarea } from "@/components/ui/textarea";
import {
  Briefcase,
  Check,
  Copy,
  Download,
  ExternalLink,
  FileSpreadsheet,
  MessageSquarePlus,
  RotateCcw,
  Sparkles,
  Upload,
} from "lucide-react";
import { toast } from "sonner";
import {
  DEFAULT_SENDER_NAME,
  DEFAULT_SKILLS,
  DEFAULT_TITLES,
  SAMPLE_LINKEDIN_CSV,
  exportCandidatesToCsv,
  parseCandidatesCsv,
  scoreAndRankCandidates,
} from "@/lib/linkedin-outreach/candidates";
import { cn } from "@/lib/utils";

interface LinkedInOutreachSheetProps {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  hasActiveConversation?: boolean;
  canInsertMessage?: boolean;
  insertButtonLabel?: string;
  insertDisabledTitle?: string;
  insertToastMessage?: string;
  onInsertMessage?: (message: string) => void;
}

function safeHttpUrl(url: string): string | null {
  try {
    const parsed = new URL(url.trim());
    if (parsed.protocol === "https:" || parsed.protocol === "http:") {
      return parsed.toString();
    }
    return null;
  } catch {
    return null;
  }
}

export function LinkedInOutreachSheet({
  open,
  onOpenChange,
  hasActiveConversation,
  canInsertMessage,
  insertButtonLabel = "Use in Chat",
  insertDisabledTitle = "Select a conversation first to insert into chat",
  insertToastMessage = "Inserted outreach message into chat composer",
  onInsertMessage,
}: LinkedInOutreachSheetProps) {
  const canInsert = (canInsertMessage ?? hasActiveConversation ?? false) && Boolean(onInsertMessage);
  const [csvText, setCsvText] = useState(SAMPLE_LINKEDIN_CSV);
  const [titles, setTitles] = useState(DEFAULT_TITLES);
  const [skills, setSkills] = useState(DEFAULT_SKILLS);
  const [senderName, setSenderName] = useState(DEFAULT_SENDER_NAME);
  const [appliedCriteria, setAppliedCriteria] = useState({
    titles: DEFAULT_TITLES,
    skills: DEFAULT_SKILLS,
    senderName: DEFAULT_SENDER_NAME,
  });
  const [showCsvEditor, setShowCsvEditor] = useState(false);
  const [copiedId, setCopiedId] = useState<string | null>(null);
  const fileInputRef = useRef<HTMLInputElement>(null);

  const rawCandidates = useMemo(() => parseCandidatesCsv(csvText), [csvText]);

  const rankedCandidates = useMemo(
    () => scoreAndRankCandidates(rawCandidates, appliedCriteria),
    [rawCandidates, appliedCriteria],
  );

  const handleGenerateRanking = useCallback(
    (e: React.FormEvent) => {
      e.preventDefault();
      setAppliedCriteria({ titles, skills, senderName });
      toast.success(
        `Ranked ${rawCandidates.length} candidate${rawCandidates.length === 1 ? "" : "s"}`,
      );
    },
    [titles, skills, senderName, rawCandidates.length],
  );

  const handleFileUpload = useCallback(
    async (e: React.ChangeEvent<HTMLInputElement>) => {
      const file = e.target.files?.[0];
      if (!file) return;
      try {
        const text = await file.text();
        const parsed = parseCandidatesCsv(text);
        if (parsed.length === 0) {
          toast.error(
            "No valid candidate rows found. Expected columns: Name,Title,Company,Location,Skills,ProfileUrl",
          );
          return;
        }
        setCsvText(text);
        toast.success(`Loaded ${parsed.length} candidates from ${file.name}`);
      } catch {
        toast.error("Failed to read CSV file");
      } finally {
        e.target.value = "";
      }
    },
    [],
  );

  const handleDownloadCsv = useCallback(() => {
    if (rankedCandidates.length === 0) {
      toast.error("No candidates to export");
      return;
    }
    const csv = exportCandidatesToCsv(rankedCandidates);
    const blob = new Blob([csv], { type: "text/csv;charset=utf-8;" });
    const url = URL.createObjectURL(blob);
    const link = document.createElement("a");
    link.href = url;
    link.download = "candidate_tracker.csv";
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    URL.revokeObjectURL(url);
  }, [rankedCandidates]);

  const handleCopyMessage = useCallback(async (id: string, message: string) => {
    try {
      await navigator.clipboard.writeText(message);
      setCopiedId(id);
      toast.success("Outreach message copied");
      setTimeout(() => setCopiedId((prev) => (prev === id ? null : prev)), 2000);
    } catch {
      toast.error("Could not copy to clipboard");
    }
  }, []);

  const handleUseInChat = useCallback(
    (message: string) => {
      if (!onInsertMessage) return;
      onInsertMessage(message);
      onOpenChange(false);
      toast.success(insertToastMessage);
    },
    [onInsertMessage, onOpenChange, insertToastMessage],
  );

  const handleResetSample = useCallback(() => {
    setCsvText(SAMPLE_LINKEDIN_CSV);
    setTitles(DEFAULT_TITLES);
    setSkills(DEFAULT_SKILLS);
    setSenderName(DEFAULT_SENDER_NAME);
    setAppliedCriteria({
      titles: DEFAULT_TITLES,
      skills: DEFAULT_SKILLS,
      senderName: DEFAULT_SENDER_NAME,
    });
    toast.success("Loaded sample LinkedIn export");
  }, []);

  return (
    <Sheet open={open} onOpenChange={onOpenChange}>
      <SheetContent
        side="right"
        className="flex w-full flex-col gap-0 p-0 sm:max-w-2xl"
      >
        <SheetHeader className="border-b border-border px-5 py-4 pr-12">
          <div className="flex items-center gap-2">
            <div className="flex h-8 w-8 items-center justify-center rounded-lg bg-primary/15 text-primary">
              <Briefcase className="h-4 w-4" />
            </div>
            <div>
              <SheetTitle className="text-base">
                LinkedIn Outreach Bot
              </SheetTitle>
              <SheetDescription className="text-xs">
                Upload your LinkedIn export CSV, score &amp; rank candidates, and
                drop outreach messages straight into WhatsApp Inbox.
              </SheetDescription>
            </div>
          </div>
        </SheetHeader>

        <div className="flex-1 space-y-5 overflow-y-auto px-5 py-4">
          {/* CSV Upload & Controls */}
          <div className="flex flex-wrap items-center justify-between gap-2 rounded-lg border border-border bg-muted/40 p-3">
            <div className="flex flex-wrap items-center gap-2">
              <input
                ref={fileInputRef}
                type="file"
                accept=".csv,text/csv"
                onChange={handleFileUpload}
                className="hidden"
              />
              <Button
                type="button"
                size="sm"
                variant="outline"
                onClick={() => fileInputRef.current?.click()}
              >
                <Upload className="mr-1.5 h-3.5 w-3.5" />
                Upload CSV
              </Button>
              <Button
                type="button"
                size="sm"
                variant="ghost"
                onClick={() => setShowCsvEditor((v) => !v)}
              >
                <FileSpreadsheet className="mr-1.5 h-3.5 w-3.5" />
                {showCsvEditor ? "Hide CSV" : "Edit / Paste CSV"}
              </Button>
              <Button
                type="button"
                size="sm"
                variant="ghost"
                onClick={handleResetSample}
                title="Reset to sample linkedin_export.csv"
              >
                <RotateCcw className="mr-1.5 h-3.5 w-3.5" />
                Sample
              </Button>
            </div>

            <Button
              type="button"
              size="sm"
              variant="secondary"
              onClick={handleDownloadCsv}
            >
              <Download className="mr-1.5 h-3.5 w-3.5" />
              Export CSV ({rankedCandidates.length})
            </Button>
          </div>

          {showCsvEditor && (
            <div className="space-y-1.5">
              <Label htmlFor="linkedin-csv-input" className="text-xs">
                CSV Data (Name,Title,Company,Location,Skills,ProfileUrl)
              </Label>
              <Textarea
                id="linkedin-csv-input"
                value={csvText}
                onChange={(e) => setCsvText(e.target.value)}
                rows={5}
                className="font-mono text-xs"
              />
            </div>
          )}

          {/* Scoring Criteria Form */}
          <form
            onSubmit={handleGenerateRanking}
            className="grid gap-3 rounded-lg border border-border bg-card p-3.5 sm:grid-cols-2"
          >
            <div className="space-y-1.5">
              <Label htmlFor="linkedin-titles" className="text-xs">
                Target Titles (comma-separated)
              </Label>
              <Input
                id="linkedin-titles"
                value={titles}
                onChange={(e) => setTitles(e.target.value)}
                placeholder="Java Developer, Backend Developer"
                className="h-8 text-xs"
              />
            </div>

            <div className="space-y-1.5">
              <Label htmlFor="linkedin-skills" className="text-xs">
                Target Skills (comma-separated)
              </Label>
              <Input
                id="linkedin-skills"
                value={skills}
                onChange={(e) => setSkills(e.target.value)}
                placeholder="Java, Spring Boot, AWS, Microservices"
                className="h-8 text-xs"
              />
            </div>

            <div className="space-y-1.5">
              <Label htmlFor="linkedin-sender" className="text-xs">
                Signature Name
              </Label>
              <Input
                id="linkedin-sender"
                value={senderName}
                onChange={(e) => setSenderName(e.target.value)}
                placeholder="Asif"
                className="h-8 text-xs"
              />
            </div>

            <div className="flex items-end">
              <Button type="submit" size="sm" className="w-full">
                <Sparkles className="mr-1.5 h-3.5 w-3.5" />
                Generate Ranking
              </Button>
            </div>
          </form>

          {/* Ranked Candidates */}
          <div className="space-y-3">
            <div className="flex items-center justify-between">
              <h3 className="text-xs font-semibold tracking-wide text-muted-foreground uppercase">
                Ranked Candidates ({rankedCandidates.length})
              </h3>
            </div>

            {rankedCandidates.length === 0 ? (
              <div className="rounded-lg border border-dashed border-border p-6 text-center text-xs text-muted-foreground">
                No valid candidate rows found. Upload a CSV with columns{" "}
                <code className="text-foreground">
                  Name,Title,Company,Location,Skills,ProfileUrl
                </code>{" "}
                or click <strong>Sample</strong>.
              </div>
            ) : (
              <div className="space-y-3">
                {rankedCandidates.map((candidate) => {
                  const safeUrl = safeHttpUrl(candidate.profileUrl);
                  return (
                    <div
                      key={candidate.id}
                      className="space-y-2.5 rounded-lg border border-border bg-card p-3.5"
                    >
                      <div className="flex items-start justify-between gap-2">
                        <div className="min-w-0">
                          <div className="flex flex-wrap items-center gap-2">
                            <span className="text-sm font-semibold text-foreground">
                              {candidate.name}
                            </span>
                            <Badge
                              variant="outline"
                              className={cn(
                                "text-[11px]",
                                candidate.score >= 80
                                  ? "border-emerald-500/40 bg-emerald-500/10 text-emerald-400"
                                  : candidate.score >= 40
                                    ? "border-amber-500/40 bg-amber-500/10 text-amber-400"
                                    : "border-border text-muted-foreground",
                              )}
                            >
                              Score: {candidate.score}
                            </Badge>
                          </div>
                          <p className="mt-0.5 text-xs text-muted-foreground">
                            {candidate.title}
                            {candidate.company ? ` · ${candidate.company}` : ""}
                            {candidate.location
                              ? ` · ${candidate.location}`
                              : ""}
                          </p>
                        </div>

                        {safeUrl && (
                          <a
                            href={safeUrl}
                            target="_blank"
                            rel="noopener noreferrer"
                            className="inline-flex shrink-0 items-center gap-1 rounded-md border border-border px-2 py-1 text-[11px] font-medium text-muted-foreground transition-colors hover:bg-muted hover:text-foreground"
                          >
                            Profile
                            <ExternalLink className="h-3 w-3" />
                          </a>
                        )}
                      </div>

                      <div className="flex flex-wrap gap-1.5 text-[11px]">
                        {candidate.skills
                          .split(/[|,]/)
                          .map((s) => s.trim())
                          .filter(Boolean)
                          .map((skill) => (
                            <span
                              key={skill}
                              className="rounded bg-muted px-1.5 py-0.5 text-foreground"
                            >
                              {skill}
                            </span>
                          ))}
                      </div>

                      {candidate.whyMatched && (
                        <p className="text-[11px] text-muted-foreground">
                          <span className="font-medium text-foreground">
                            Why matched:
                          </span>{" "}
                          {candidate.whyMatched}
                        </p>
                      )}

                      <pre className="rounded-md border border-border bg-muted/40 p-2.5 font-sans text-xs whitespace-pre-wrap text-foreground">
                        {candidate.message}
                      </pre>

                      <div className="flex flex-wrap items-center justify-end gap-2">
                        <Button
                          type="button"
                          size="sm"
                          variant="outline"
                          className="h-7 text-xs"
                          onClick={() =>
                            void handleCopyMessage(
                              candidate.id,
                              candidate.message,
                            )
                          }
                        >
                          {copiedId === candidate.id ? (
                            <Check className="mr-1 h-3 w-3 text-emerald-400" />
                          ) : (
                            <Copy className="mr-1 h-3 w-3" />
                          )}
                          {copiedId === candidate.id ? "Copied" : "Copy"}
                        </Button>

                        {onInsertMessage && (
                          <Button
                            type="button"
                            size="sm"
                            className="h-7 text-xs"
                            disabled={!canInsert}
                            title={
                              canInsert
                                ? "Insert this outreach message"
                                : insertDisabledTitle
                            }
                            onClick={() => handleUseInChat(candidate.message)}
                          >
                            <MessageSquarePlus className="mr-1 h-3 w-3" />
                            {insertButtonLabel}
                          </Button>
                        )}
                      </div>
                    </div>
                  );
                })}
              </div>
            )}
          </div>
        </div>
      </SheetContent>
    </Sheet>
  );
}
