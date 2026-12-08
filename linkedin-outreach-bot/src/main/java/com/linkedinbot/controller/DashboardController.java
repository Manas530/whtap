package com.linkedinbot.controller;

import com.linkedinbot.model.SearchForm;
import com.linkedinbot.service.LinkedInCandidateService;
import com.linkedinbot.model.Candidate;
import com.linkedinbot.service.ExcelExportService;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class DashboardController {

    private final LinkedInCandidateService linkedInService =
            new LinkedInCandidateService();

    @GetMapping("/dashboard")
    public String dashboard(Model model) {

        SearchForm form =
                new SearchForm();

        form.setTitles(
                "Java Developer"
        );

        form.setSkills(
                "Java,Spring Boot,AWS,Microservices"
        );

        model.addAttribute(
                "searchForm",
                form
        );

        model.addAttribute(
                "candidates",
                java.util.Collections.emptyList()
        );

        return "dashboard";
    }

    @PostMapping("/search")
    public String search(
            @RequestParam String titles,
            @RequestParam String skills,
            Model model) {

        try {

            SearchForm form =
                    new SearchForm();

            form.setTitles(titles);
            form.setSkills(skills);

            model.addAttribute(
                    "searchForm",
                    form
            );

            List<Candidate> candidates =
                    linkedInService.searchCandidates(
                            titles
                    );

            ExcelExportService excelExport =
                    new ExcelExportService();

            excelExport.exportCandidates(
                    candidates
            );

            model.addAttribute(
                    "candidates",
                    candidates
            );

        } catch (Exception e) {

            e.printStackTrace();

            model.addAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "dashboard";
    }
}