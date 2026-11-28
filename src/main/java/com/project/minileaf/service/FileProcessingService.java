package com.project.minileaf.service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import javax.swing.filechooser.FileNameExtensionFilter;

import org.apache.commons.io.FilenameUtils;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import freemarker.core.TemplateElement;
import freemarker.template.Configuration;
import freemarker.template.Template;

@Service
public class FileProcessingService {

    private final String TARGET_DIR = "C:\\Users\\suvit\\IdeaProjects\\minileaf\\src\\main\\resources\\templates";
    private final String S3 = "sasta_s3_storage\\";
    private final String USER_COPY = "user_copy\\latex_styling\\";
    private final Configuration freemarkerConfig;
    private final Validator validator;

    public FileProcessingService(Configuration freemarkerConfig, Validator validator) {
        this.freemarkerConfig = freemarkerConfig;
        this.validator = validator;
    }

    private void findVariables(TemplateElement templateElement, Set<String> fieldNames) {
        if (templateElement == null)
            return;

        // Check if the element contains an expression (like ${variable})
        for (int i = 0; i < templateElement.getChildCount(); i++) {
            TemplateElement child = (TemplateElement) templateElement.getChildAt(i);

            // In FreeMarker internals, DollarVariable holds ${...} values
            if (child.getClass().getSimpleName().equals("DollarVariable")) {
                // Extract the expression inside the ${}
                String canonicalForm = child.getCanonicalForm();
                // Clean up the ${...} wrapper to get just the variable name
                if (canonicalForm.startsWith("${") && canonicalForm.endsWith("}")) {
                    fieldNames.add(canonicalForm.substring(2, canonicalForm.length() - 1).trim());
                }
            }
            // Recurse deeper into the tree
            findVariables(child, fieldNames);
        }
    }

    private Boolean validateFile(String templateContent, String targetFile) throws IOException {
        Template template = new Template(targetFile, templateContent, freemarkerConfig);
        Set<String> fieldNames = new HashSet<>();
        TemplateElement templateElement = template.getRootTreeNode();
        findVariables(templateElement, fieldNames);
        System.out.println(fieldNames);
        return validator.areTemplateVariablesValid(fieldNames);
    }

    private String convertZipInputStreamToString(ZipInputStream zis) {
        return new BufferedReader(new InputStreamReader(zis, StandardCharsets.UTF_8))
                .lines().collect(Collectors.joining("\n"));
    }

    private ResponseEntity<Map<String, Object>> processZipFiles(MultipartFile file) {
        Boolean hasValid = false;
        Map<Path, String> validFiles = new HashMap<>();

        if (file.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("Error", "Zip file is empty"));
        }

        Path root = Paths.get(TARGET_DIR);
        try (ZipInputStream zis = new ZipInputStream(file.getInputStream())) {

            ZipEntry entry;

            while ((entry = zis.getNextEntry()) != null) {

                if (!entry.isDirectory()) {
                    String content = convertZipInputStreamToString(zis);
                    if (entry.getName().matches(".*template.*ftl")) {

                        if (validateFile(content, entry.getName())) {
                            hasValid = true;
                            Path target = root.resolve(
                                    S3 + FilenameUtils.removeExtension(file.getOriginalFilename()) + "\\"
                                            + entry.getName())
                                    .normalize();
                            if (!target.startsWith(root)) {
                                throw new IOException("Invalid ZIP entry");
                            }
                            validFiles.put(target, content);
                        } else
                            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                    .body(Map.of("Error", "Template has missing/extra placeholder variable"));
                    } else {
                        Path target = root.resolve(
                                USER_COPY + entry.getName())
                                .normalize();
                        if (!target.startsWith(root)) {
                            throw new IOException("Invalid ZIP entry");
                        }
                        validFiles.put(target, content);
                    }
                } else
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                            .body(Map.of("Error", "Input zip file must not contain folder"));

                zis.closeEntry();
            }
            if (hasValid) {
                validFiles.forEach((filename, content) -> {
                    try {
                        Files.createDirectories(filename.getParent());
                        Files.writeString(filename, content, StandardCharsets.UTF_8);
                    } catch (IOException e) {
                        // TODO Auto-generated catch block
                        e.printStackTrace();
                    }
                });
            } else
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("Error", "Could not find template file"));
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to process ZIP file: " + e.getMessage()));
        }
        return ResponseEntity.status(HttpStatus.OK).body(Map.of("Success", "Uploaded zip file successfully"));
    }

    public ResponseEntity<Map<String, Object>> processFiles(List<MultipartFile> files) {
        if (files.size() == 1) {
            String extension = StringUtils.getFilenameExtension(files.getFirst().getOriginalFilename());
            if (extension.equals("zip")) {
                return processZipFiles(files.getFirst());
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("Error", "Uploaded zip file successfully"));
            }
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("Error", "One file was expected"));
    }
}