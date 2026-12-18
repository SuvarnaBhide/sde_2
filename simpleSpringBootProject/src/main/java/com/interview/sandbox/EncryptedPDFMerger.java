package com.interview.sandbox;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.multipdf.PDFMergerUtility;

import java.io.File;
import java.io.IOException;

public class EncryptedPDFMerger {

    public static void main(String[] args) {

        String path = "C:/Users/Suvarna Bhide/Downloads/";
        String[] inputFiles = {
                path + "SH81838_SalarySlipwithTaxDetails.pdf"
        };

        // Temporary decrypted files
        File[] decryptedFiles = new File[inputFiles.length];

        try {
            // Step 1: Decrypt each PDF and save temporarily
            for (int i = 0; i < inputFiles.length; i++) {
                try (PDDocument doc = PDDocument.load(new File(inputFiles[i]), "SH81838")) {
                    if (doc.isEncrypted()) {
                        doc.setAllSecurityToBeRemoved(true);
                    }
                    decryptedFiles[i] = File.createTempFile(path + "decrypted_" + i, ".pdf");
                    doc.save(decryptedFiles[i]);
                }
            }

            // Step 2: Merge decrypted PDFs
            PDFMergerUtility merger = new PDFMergerUtility();
            for (File file : decryptedFiles) {
                merger.addSource(file);
            }
            merger.setDestinationFileName(path + "merged_output.pdf");
            merger.mergeDocuments(null); // null = default memory usage

            System.out.println("Merged PDF created: merged_output.pdf");

        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            // Step 3: Clean up temporary files
            for (File file : decryptedFiles) {
                if (file != null && file.exists()) {
                    file.delete();
                }
            }
        }
    }
}

