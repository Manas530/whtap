package com.linkedinbot.service;

import com.linkedinbot.model.Candidate;
import com.linkedinbot.model.SearchCriteria;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class CandidateService {

    public List<Candidate> getCandidates(
            String titles,
            String skills) {

        SearchCriteria criteria =
                new SearchCriteria();

        criteria.setTitles(
                Arrays.asList(
                        titles.split(",")
                )
        );

        criteria.setSkills(
                Arrays.asList(
                        skills.split(",")
                )
        );

        CsvReaderService csvReader =
                new CsvReaderService();

        List<Candidate> candidates =
                csvReader.readCandidates(
                        "linkedin_export.csv"
                );

        CandidateScoreService scorer =
                new CandidateScoreService();

        MessageGeneratorService messageService =
                new MessageGeneratorService();

        for (Candidate candidate : candidates) {

            scorer.scoreCandidate(
                    candidate,
                    criteria
            );

            messageService.generateMessage(
                    candidate
            );
        }

        candidates.sort(
                Comparator.comparingInt(
                        Candidate::getScore
                ).reversed()
        );

        return candidates;
    }
}