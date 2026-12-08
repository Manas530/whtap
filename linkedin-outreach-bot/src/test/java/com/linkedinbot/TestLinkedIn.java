package com.linkedinbot;

import com.linkedinbot.model.Candidate;
import com.linkedinbot.service.ExcelExportService;
import com.linkedinbot.service.LinkedInCandidateService;

import java.util.List;

public class TestLinkedIn {

    public static void main(String[] args)
            throws InterruptedException {

        LinkedInCandidateService linkedInService =
                new LinkedInCandidateService();

        List<Candidate> candidates =
                linkedInService.searchCandidates(
                        "Java Developer"
                );

        System.out.println(
                "\nCandidates Found: "
                        + candidates.size()
        );

        for (Candidate candidate : candidates) {

            System.out.println(
                    "\n=================="
            );

            System.out.println(
                    "Name: "
                            + candidate.getName()
            );

            System.out.println(
                    "Title: "
                            + candidate.getTitle()
            );

            System.out.println(
                    "Location: "
                            + candidate.getLocation()
            );

            System.out.println(
                    "Profile URL: "
                            + candidate.getProfileUrl()
            );

            System.out.println(
                    "Score: "
                            + candidate.getScore()
            );

            System.out.println(
                    "Reason: "
                            + candidate.getWhyMatched()
            );

            System.out.println(
                    "\nGenerated Message:"
            );

            System.out.println(
                    candidate.getMessage()
            );
        }

        ExcelExportService excelExport =
                new ExcelExportService();

        excelExport.exportCandidates(
                candidates
        );
    }
}