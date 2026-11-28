package com.project.minileaf.service;

import java.io.IOException;

import org.springframework.stereotype.Service;

@Service
public class PDFGeneration {
    // PUT YOUR MACHINE PATH
    private String TARGET_DIR = "C:\\Users\\suvit\\IdeaProjects\\minileaf\\src\\main\\resources\\templates\\user_copy";

    public void generatePDF(String texFileName) {
        String output = null, errors = null;
        int exitCode = 0;
        ProcessBuilder pb = new ProcessBuilder(
                "docker",
                "run",
                "--rm",
                "-v",
                TARGET_DIR + ":/work",
                "-w",
                "/work",
                "latex-worker",
                "pdflatex",
                "-interaction=nonstopmode",
                "-halt-on-error",
                texFileName);
        pb.redirectErrorStream(true);
        Process process;
        try {
            process = pb.start();
            output = new String(process.getInputStream().readAllBytes());
            errors = new String(process.getErrorStream().readAllBytes());
            exitCode = process.waitFor();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("=== OUTPUT ===");
        System.out.println(output);

        System.out.println("=== ERRORS ===");
        System.out.println(errors);

        System.out.println("EXIT CODE = " + exitCode);
    }

}
