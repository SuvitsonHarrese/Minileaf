package com.project.minileaf.service;

import java.io.File;
import java.io.FileWriter;
import java.io.Writer;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import org.springframework.stereotype.Service;

import com.project.minileaf.dto.UserData;

import freemarker.core.ParseException;
import freemarker.template.Configuration;
import freemarker.template.MalformedTemplateNameException;
import freemarker.template.Template;
import freemarker.template.TemplateNotFoundException;

@Service
public class TemplateEngine {

    private final Configuration configuration;

    private final String TARGET_DIR = "src\\main\\resources\\templates\\user_copy\\";

    private final String SOURCE_DIR = "sasta_s3_storage/faang.flth";

    private final String fileExtension = ".tex";

    public TemplateEngine(Configuration configuration) {
        this.configuration = configuration;
    }

    public void injectData(UserData data)
            throws TemplateNotFoundException, MalformedTemplateNameException, ParseException, IOException {

        Map<String, Object> userDetails = new HashMap<>();
        userDetails.put("countryCode", data.getCountryCode());
        userDetails.put("email", data.getEmail());
        userDetails.put("linkedin", data.getLinkedin());
        userDetails.put("phoneNumber", data.getPhoneNumber());
        userDetails.put("porfolio", data.getPortfolio());
        userDetails.put("city", data.getCity());
        userDetails.put("pooley", data.getCity());

        Template template = configuration.getTemplate(SOURCE_DIR);
        String texOutput = data.getTemplateName() + fileExtension;
        File output = new File(TARGET_DIR + texOutput);
        if (output.exists()) {
            output.delete();
        }
        try (Writer filewriter = new FileWriter(output)) {
            template.process(userDetails, filewriter);
            new PDFGeneration().generatePDF(texOutput);
        } catch (Exception e) {
            // TODO: handle exception
            System.out.println(e.getMessage() + " error while injecting data");
        }
    }

}