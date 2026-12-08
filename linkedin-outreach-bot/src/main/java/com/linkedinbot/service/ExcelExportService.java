package com.linkedinbot.service;

import com.linkedinbot.model.Candidate;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;
import java.util.List;

public class ExcelExportService {

    public void exportCandidates(List<Candidate> candidates) {

        try {

            Workbook workbook =
                    new XSSFWorkbook();

            Sheet sheet =
                    workbook.createSheet(
                            "Candidates"
                    );

            Row header =
                    sheet.createRow(0);

            header.createCell(0)
                    .setCellValue("Name");

            header.createCell(1)
                    .setCellValue("Title");

            header.createCell(2)
                    .setCellValue("Company");

            header.createCell(3)
                    .setCellValue("Location");

            header.createCell(4)
                    .setCellValue("Score");

            header.createCell(5)
                    .setCellValue("Why Matched");

            header.createCell(6)
                    .setCellValue("Profile URL");

            header.createCell(6)
                    .setCellValue("Skills");

            header.createCell(7)
                    .setCellValue("Generated Message");

            header.createCell(8)
                    .setCellValue("Profile URL");

            int rowNum = 1;

            for (Candidate candidate : candidates) {

                Row row =
                        sheet.createRow(
                                rowNum++
                        );

                row.createCell(0)
                        .setCellValue(candidate.getName());

                row.createCell(1)
                        .setCellValue(candidate.getTitle());

                row.createCell(2)
                        .setCellValue(candidate.getCompany());

                row.createCell(3)
                        .setCellValue(candidate.getLocation());

                row.createCell(4)
                        .setCellValue(candidate.getScore());

                row.createCell(5)
                        .setCellValue(candidate.getWhyMatched());

                row.createCell(6)
                        .setCellValue(candidate.getSkills());

                row.createCell(7)
                        .setCellValue(candidate.getMessage());

                row.createCell(8)
                        .setCellValue(candidate.getProfileUrl());
            }

            FileOutputStream fileOut =
                    new FileOutputStream(
                            "candidate_tracker.xlsx"
                    );

            workbook.write(fileOut);

            fileOut.close();

            workbook.close();

            System.out.println(
                    "Excel file created successfully!"
            );

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}