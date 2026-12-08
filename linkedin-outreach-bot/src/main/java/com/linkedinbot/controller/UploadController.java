package com.linkedinbot.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Controller
public class UploadController {

    @GetMapping("/upload")
    public String uploadPage() {

        return "upload";
    }

    @PostMapping("/upload")
    public String uploadFile(
            MultipartFile file) {

        try {

            Path path =
                    Paths.get(
                            "linkedin_export.csv"
                    );

            Files.write(
                    path,
                    file.getBytes()
            );

        } catch (Exception e) {

            e.printStackTrace();
        }

        return "redirect:/dashboard";
    }
}