package com.project.minileaf.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.project.minileaf.dto.UserData;
import com.project.minileaf.publisher.RabbitMQProducer;
import com.project.minileaf.service.FileProcessingService;
import com.project.minileaf.service.Validator;

@RestController
@RequestMapping("/api/v1")
public class MessageController {

    private final RabbitMQProducer producer;
    private final Validator validator;
    private final FileProcessingService fileProcessingService;

    public MessageController(RabbitMQProducer producer, Validator validator,
            FileProcessingService fileProcessingService) {
        this.producer = producer;
        this.validator = validator;
        this.fileProcessingService = fileProcessingService;
    }

    @PostMapping("/injectdata")
    public ResponseEntity<String> injectData(@RequestBody UserData data) {

        if (!validator.isTemplateNameValid(data.getTemplateName())) {
            ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Incorrect template Name or no such template found"));
        }
        // also we can sanitize user data and transform into clean data which can be
        // inserted into .tex file and compiled with no issues
        try {
            producer.sendInjectData(data);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return ResponseEntity.ok("Message sent to RabbitMQ");
    }

    @PostMapping("/admin/upload/file")
    public ResponseEntity<Map<String, Object>> storeFile(@RequestParam("file") List<MultipartFile> files) {
        if (files == null || files.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "File not found"));
        }

        return fileProcessingService.processFiles(files);
    }

    @GetMapping("/user/{userID}/template/{templateID}")
    public ResponseEntity<Map<String, Object>> getTemplateMetaData(@RequestParam("userID") String userID,
            @RequestParam("templateID") String templateID) {
        try {
            validator.userExists(userID);
            validator.templateExists(templateID);
        } catch (Exception e) {
            // TODO: handle exception
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "asith"));
    }

}
