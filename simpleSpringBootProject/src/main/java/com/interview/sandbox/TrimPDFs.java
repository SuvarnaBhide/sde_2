package com.interview.sandbox;

import org.apache.pdfbox.pdmodel.PDDocument;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class TrimPDFs {

    public static void main(String[] args) {

        String path = "C:/Users/Suvarna Bhide/OneDrive/Desktop/Suvarna SY/5. LoyLogic/MIT Marksheets/";
        List<String> pdfFiles = List.of(
                path + "Suvarna Bhide_Year 1_Trimester 2.pdf",
                path + "Suvarna Bhide_Year 1_Trimester 3.pdf",
                path + "Suvarna Bhide_Year 2_Trimester 4.pdf",
                path + "Suvarna Bhide_Year 2_Trimester 5.pdf"
        );

        for (String filePath : pdfFiles) {

            File inputFile = new File(filePath);

            // Get name without extension
            String fileName = inputFile.getName();
            String trimmedName = fileName + "_trimmed.pdf";

            // Save in same directory
            String outputPath = inputFile.getParent() + File.separator + trimmedName;

            try (PDDocument document = PDDocument.load(inputFile)) {

                int pages = document.getNumberOfPages();

                if (pages > 0) {
                    document.removePage(pages - 1);
                }

                document.save(outputPath);
                System.out.println("Saved: " + outputPath);

            } catch (IOException e) {
                System.err.println("Failed for: " + filePath);
                e.printStackTrace();
            }
        }
    }
}
