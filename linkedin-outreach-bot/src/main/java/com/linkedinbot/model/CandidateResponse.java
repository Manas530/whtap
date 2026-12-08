package com.linkedinbot.model;

public class CandidateResponse {

    private String name;

    private int score;

    private String company;

    public CandidateResponse(
            String name,
            int score,
            String company) {

        this.name = name;
        this.score = score;
        this.company = company;
    }

    public String getName() {
        return name;
    }

    public int getScore() {
        return score;
    }

    public String getCompany() {
        return company;
    }
}