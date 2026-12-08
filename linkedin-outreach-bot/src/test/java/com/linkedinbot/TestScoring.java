package com.linkedinbot;

import com.linkedinbot.model.Candidate;
import com.linkedinbot.model.SearchCriteria;
import com.linkedinbot.service.CandidateScoreService;
import com.linkedinbot.service.CsvReaderService;
import com.linkedinbot.service.ExcelExportService;
import com.linkedinbot.service.MessageGeneratorService;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class TestScoring {

    public static void main(String[] args) {

        // Create search criteria
        SearchCriteria criteria = new SearchCriteria();

        criteria.setTitles(
                Arrays.asList(
                        "Java Developer",
                        "Backend Developer"
                )
        );

        criteria.setSkills(
                Arrays.asList(
                        "Java",
                        "Spring Boot",
                        "AWS",
                        "Microservices"
                )
        );

        criteria.setLocation("India");
        criteria.setExperience("5+ Years");

        // Read candidates from CSV
        CsvReaderService csvReader =
                new CsvReaderService();

        List<Candidate> candidates =
                csvReader.readCandidates(
                        "linkedin_export.csv"
                );

        // Score candidates
        CandidateScoreService scorer =
                new CandidateScoreService();

        for (Candidate c : candidates) {

            scorer.scoreCandidate(
                    c,
                    criteria
            );
        }

        // Generate messages
        MessageGeneratorService messageService =
                new MessageGeneratorService();

        for (Candidate c : candidates) {

            messageService.generateMessage(c);
        }

        // Sort by score descending
        candidates.sort(
                Comparator.comparingInt(
                        Candidate::getScore
                ).reversed()
        );

        // Print ranking
        System.out.println(
                "===== Candidate Ranking ====="
        );

        for (Candidate c : candidates) {

            System.out.println(
                    c.getName()
                            + " | Score = "
                            + c.getScore()
                            + " | "
                            + c.getWhyMatched()
            );
        }

        // Print generated messages
        for (Candidate c : candidates) {

            System.out.println(
                    "\n=============================="
            );

            System.out.println(
                    "Candidate: "
                            + c.getName()
            );

            System.out.println(
                    "\nMessage:\n"
                            + c.getMessage()
            );
        }

        // Export to Excel AFTER messages exist
        ExcelExportService excelExport =
                new ExcelExportService();

        excelExport.exportCandidates(
                candidates
        );

        System.out.println(
                "\nExcel file created successfully!"
        );
    }
}
