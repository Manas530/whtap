package com.linkedinbot.controller;

import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.io.FileInputStream;

@RestController
public class DownloadController {

    @GetMapping("/download")
    public ResponseEntity<InputStreamResource>
    downloadExcel() throws Exception {

        File file =
                new File(
                        "candidate_tracker.xlsx"
                );

        InputStreamResource resource =
                new InputStreamResource(
                        new FileInputStream(file)
                );

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=candidate_tracker.xlsx"
                )
                .contentLength(
                        file.length()
                )
                .contentType(
                        MediaType.APPLICATION_OCTET_STREAM
                )
                .body(resource);
    }
}