package com.linkedinbot.service;

import com.linkedinbot.model.Candidate;
import com.linkedinbot.model.SearchCriteria;

public class CandidateScoreService {

    public void scoreCandidate(
            Candidate candidate,
            SearchCriteria criteria) {

        int score = 0;

        StringBuilder reason =
                new StringBuilder();

        String candidateTitle =
                candidate.getTitle().toLowerCase();

        String candidateSkills =
                candidate.getSkills().toLowerCase();

        // Title matching
        for (String title : criteria.getTitles()) {

            if (candidateTitle.contains(
                    title.toLowerCase())) {

                score += 40;

                reason.append(
                        "Matched title: "
                                + title
                                + "; "
                );
            }
        }

        // Skills matching
        for (String skill : criteria.getSkills()) {

            if (candidateSkills.contains(
                    skill.toLowerCase())) {

                score += 20;

                reason.append(
                        "Matched skill: "
                                + skill
                                + "; "
                );
            }
        }

        if (score > 100) {
            score = 100;
        }

        candidate.setScore(score);

        candidate.setWhyMatched(
                reason.toString()
        );
    }
}