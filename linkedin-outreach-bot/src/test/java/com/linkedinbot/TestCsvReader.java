package com.linkedinbot;

import com.linkedinbot.model.Candidate;
import com.linkedinbot.service.CsvReaderService;

import java.util.List;

public class TestCsvReader {

    public static void main(String[] args) {

        CsvReaderService csvReader =
                new CsvReaderService();

        List<Candidate> candidates =
                csvReader.readCandidates(
                        "linkedin_export.csv"
                );

        for (Candidate candidate : candidates) {

            System.out.println(
                    candidate.getName()
                            + " | "
                            + candidate.getTitle()
                            + " | "
                            + candidate.getCompany()
            );
        }
    }
}