package com.linkedinbot.controller;

import com.linkedinbot.model.Candidate;
import com.linkedinbot.model.CandidateResponse;
import com.linkedinbot.model.SearchCriteria;
import com.linkedinbot.service.CandidateScoreService;
import com.linkedinbot.service.CsvReaderService;
import com.linkedinbot.service.MessageGeneratorService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

@RestController
public class BotController {

    @GetMapping("/candidates")
    public List<CandidateResponse> candidates() {

        SearchCriteria criteria =
                new SearchCriteria();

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

        CsvReaderService csvReader =
                new CsvReaderService();

        List<Candidate> candidates =
                csvReader.readCandidates(
                        "linkedin_export.csv"
                );

        CandidateScoreService scorer =
                new CandidateScoreService();

        MessageGeneratorService messages =
                new MessageGeneratorService();

        for (Candidate c : candidates) {

            scorer.scoreCandidate(
                    c,
                    criteria
            );

            messages.generateMessage(
                    c
            );
        }

        candidates.sort(
                Comparator.comparingInt(
                        Candidate::getScore
                ).reversed()
        );

        List<CandidateResponse> response =
                new ArrayList<>();

        for (Candidate c : candidates) {

            response.add(
                    new CandidateResponse(
                            c.getName(),
                            c.getScore(),
                            c.getCompany()
                    )
            );
        }

        return response;
    }
}