package com.linkedinbot.service;

import com.linkedinbot.model.Candidate;
import com.linkedinbot.model.SearchCriteria;
import com.linkedinbot.selenium.LinkedInBrowserService;
import com.linkedinbot.selenium.LinkedInSearchExtractor;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class LinkedInCandidateService {

    private static final LinkedInBrowserService browser =
            new LinkedInBrowserService();

    private boolean isBrowserAlive() {

        try {

            browser.getDriver()
                    .getTitle();

            return true;

        } catch (Exception e) {

            return false;
        }
    }

    public List<Candidate> searchCandidates(
            String keyword)
            throws InterruptedException {

        if (!browser.isAlive()) {

            System.out.println(
                    "Starting new browser session..."
            );

            browser.startBrowser();

            browser.loginManually();

        } else {

            System.out.println(
                    "Reusing existing browser session..."
            );
        }


        browser.openSearch(keyword);

        Thread.sleep(5000);

        LinkedInSearchExtractor extractor =
                new LinkedInSearchExtractor();

        List<Candidate> candidates =
                extractor.extractCandidates(
                        browser.getDriver()
                );

        SearchCriteria criteria =
                new SearchCriteria();

        criteria.setTitles(
                Arrays.asList(
                        keyword,
                        "Backend Developer"
                )
        );

        criteria.setSkills(
                Arrays.asList(
                        "Java",
                        "Spring Boot",
                        "AWS",
                        "Microservices",
                        "Reltio",
                        "MDM"
                )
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