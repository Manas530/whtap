package com.linkedinbot.selenium;

import com.linkedinbot.model.Candidate;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import java.util.Arrays;
import com.linkedinbot.model.SearchCriteria;
import java.util.ArrayList;
import java.util.List;

public class LinkedInSearchExtractor {

    public void inspectPage(WebDriver driver) {

        try {

            Thread.sleep(5000);

        } catch (Exception e) {

            e.printStackTrace();
        }

        List<WebElement> elements =
                driver.findElements(
                        By.xpath("//*[text()]")
                );

        System.out.println(
                "Elements found: "
                        + elements.size()
        );

        int count = 0;

        for (WebElement element : elements) {

            try {

                String text =
                        element.getText()
                                .trim();

                if (!text.isEmpty()) {

                    System.out.println(text);

                    count++;

                    if (count >= 100) {
                        break;
                    }
                }

            } catch (Exception ignored) {

            }
        }
    }

    public void extractSimpleCandidates(
            WebDriver driver) {

        List<WebElement> elements =
                driver.findElements(
                        By.xpath("//*[text()]")
                );

        for (WebElement element : elements) {

            try {

                String text =
                        element.getText()
                                .trim();

                if (text.contains("Java Developer")
                        || text.contains("Java developer")) {

                    System.out.println(
                            "MATCH FOUND: "
                                    + text
                    );
                }

            } catch (Exception ignored) {
            }
        }
    }

    public List<Candidate> extractCandidates(
            WebDriver driver) {

        List<Candidate> candidates =
                new ArrayList<>();

        List<WebElement> cards =
                driver.findElements(
                        By.xpath("//div[@role='listitem']")
                );

        System.out.println(
                "Cards Found: "
                        + cards.size()
        );

        for (WebElement card : cards) {

            try {

                Candidate candidate =
                        new Candidate();

                String cardText =
                        card.getText();

                String[] lines =
                        cardText.split("\n");

                if (lines.length < 3) {
                    continue;
                }

                String name =
                        lines[0]
                                .replace("• 2nd", "")
                                .replace("• 1st", "")
                                .replace("• 3rd+", "")
                                .trim();

                candidate.setName(name);

                int startIndex = 1;

                if (lines[1].contains("1st")
                        || lines[1].contains("2nd")
                        || lines[1].contains("3rd")) {

                    startIndex = 2;
                }

                candidate.setTitle(
                        lines[startIndex].trim()
                );

                candidate.setSkills(
                        candidate.getTitle()
                );


                candidate.setLocation(
                        lines[startIndex + 1].trim()
                );

                try {

                    String profileUrl =
                            card.findElement(
                                    By.xpath(".//a")
                            ).getAttribute("href");

                    candidate.setProfileUrl(
                            profileUrl
                    );

                } catch (Exception ignored) {

                }

                String company = "Not Available";

                /*
                 * First preference:
                 * Current:
                 */

                for (String line : lines) {

                    if (line.startsWith("Current:")) {

                        company = line
                                .replace("Current:", "")
                                .trim();

                        if (company.contains(" at ")) {

                            company =
                                    company.substring(
                                            company.indexOf(" at ")
                                                    + 4
                                    );
                        }

                        break;
                    }
                }

                /*
                 * Second preference:
                 * Title contains " at "
                 */

                if (company.equals(
                        "Not Available"
                )) {

                    String title =
                            candidate.getTitle();

                    if (title.contains(" at ")) {

                        company =
                                title.substring(
                                        title.indexOf(" at ")
                                                + 4
                                );

                        title =
                                title.substring(
                                        0,
                                        title.indexOf(" at ")
                                );

                        candidate.setTitle(
                                title.trim()
                        );
                    }
                }

                candidate.setCompany(
                        company
                );

                candidates.add(
                        candidate
                );

            } catch (Exception ignored) {

            }
        }

        return candidates;
    }

    public List<Candidate> findResultCards(
            WebDriver driver) {

        List<Candidate> candidates =
                new ArrayList<>();

        List<WebElement> cards =
                driver.findElements(
                        By.tagName("li")
                );

        System.out.println(
                "Cards Found: "
                        + cards.size()
        );

        int count = 0;

        for (WebElement card : cards) {

            try {

                String text =
                        card.getText().trim();

                if (text.contains("Kolkata")
                        || text.contains("India")) {

                    Candidate candidate =
                            new Candidate();

                    candidate.setTitle(text);

                    candidate.setCompany(
                            "LinkedIn Search"
                    );

                    candidate.setLocation(
                            "Kolkata"
                    );

                    candidates.add(candidate);

                    count++;

                    if (count >= 5) {
                        break;
                    }
                }

            } catch (Exception ignored) {

            }
        }

        return candidates;
    }


}