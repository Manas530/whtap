package com.linkedinbot.model;

import lombok.Data;

@Data
public class Candidate {

    private int score;

    private String whyMatched;

    private String skills;

    private String message;

    private String name;

    private String title;

    private String company;

    private String location;

    private String profileUrl;

}