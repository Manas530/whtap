package com.linkedinbot.service;

import com.linkedinbot.model.Candidate;

public class MessageGeneratorService {

    public void generateMessage(
            Candidate candidate) {

        String firstName =
                candidate.getName()
                        .split(" ")[0];

        String companyPart = "";

        if (candidate.getCompany() != null
                && !candidate.getCompany().equals("Not Available")) {

            companyPart =
                    " at "
                            + candidate.getCompany();
        }

        String message =
                "Hi "
                        + firstName
                        + ",\n\n"
                        + "I noticed your experience as "
                        + candidate.getTitle()
                        + companyPart
                        + ".\n\n"
                        + "Your background in "
                        + candidate.getSkills()
                        + " aligns well with opportunities I'm currently working on.\n\n"
                        + "I'd love to connect and share more details.\n\n"
                        + "Regards,\n"
                        + "Asif";

        candidate.setMessage(
                message
        );
    }
}