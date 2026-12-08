package com.linkedinbot.service;

import com.linkedinbot.model.SearchCriteria;

public class LinkedInSearchBuilder {

    public String build(SearchCriteria criteria) {

        String titlePart =
                "(" +
                        criteria.getTitles()
                                .stream()
                                .map(title -> "\"" + title + "\"")
                                .reduce((a, b) -> a + " OR " + b)
                                .orElse("")
                        + ")";

        String skillPart =
                "(" +
                        criteria.getSkills()
                                .stream()
                                .map(skill -> "\"" + skill + "\"")
                                .reduce((a, b) -> a + " OR " + b)
                                .orElse("")
                        + ")";

        return titlePart
                + " AND "
                + skillPart
                + " AND Location:"
                + criteria.getLocation();
    }
}