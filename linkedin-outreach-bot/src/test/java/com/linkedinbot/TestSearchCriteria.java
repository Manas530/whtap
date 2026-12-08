package com.linkedinbot;

import com.linkedinbot.model.SearchCriteria;
import com.linkedinbot.service.LinkedInSearchBuilder;

import java.util.Arrays;

public class TestSearchCriteria {

    public static void main(String[] args) {

        SearchCriteria criteria = new SearchCriteria();

        criteria.setTitles(
                Arrays.asList(
                        "Java Developer",
                        "Backend Developer"
                )
        );

        criteria.setSkills(
                Arrays.asList(
                        "Spring Boot",
                        "AWS",
                        "Microservices"
                )
        );

        criteria.setLocation("India");

        criteria.setExperience("5+ Years");

        LinkedInSearchBuilder builder =
                new LinkedInSearchBuilder();

        String searchString =
                builder.build(criteria);

        System.out.println(searchString);
    }
}