package com.linkedinbot.service;

import com.linkedinbot.model.Candidate;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

public class CsvReaderService {

    public List<Candidate> readCandidates(String filePath) {

        List<Candidate> candidates = new ArrayList<>();

        try {

            BufferedReader reader =
                    new BufferedReader(
                            new FileReader(filePath)
                    );

            String line;

            // Skip header row
            reader.readLine();

            while ((line = reader.readLine()) != null) {

                String[] data = line.split(",");

                // Skip invalid rows
                if (data.length < 6) {

                    System.out.println(
                            "Skipping invalid row: " + line
                    );

                    continue;
                }

                Candidate candidate =
                        new Candidate();

                candidate.setName(data[0].trim());

                candidate.setTitle(data[1].trim());

                candidate.setCompany(data[2].trim());

                candidate.setLocation(data[3].trim());

                candidate.setSkills(data[4].trim());

                candidate.setProfileUrl(data[5].trim());

                candidates.add(candidate);
            }

            reader.close();

        } catch (Exception e) {

            e.printStackTrace();
        }

        return candidates;
    }
}