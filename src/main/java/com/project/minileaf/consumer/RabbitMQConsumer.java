package com.project.minileaf.consumer;

import java.io.IOException;
import java.util.logging.Logger;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import com.project.minileaf.dto.UserData;
import com.project.minileaf.service.TemplateEngine;

import freemarker.core.ParseException;
import freemarker.template.MalformedTemplateNameException;
import freemarker.template.TemplateNotFoundException;

@Service
public class RabbitMQConsumer {

    private static final Logger logger = Logger.getLogger(RabbitMQConsumer.class.getName());
    private TemplateEngine templateEngine;

    public RabbitMQConsumer(TemplateEngine templateEngine) {
        this.templateEngine = templateEngine;
    }

    @RabbitListener(queues = "sampleQueue")
    public void consume(UserData userData)
            throws TemplateNotFoundException, MalformedTemplateNameException, ParseException, IOException {

        // first store data in snapshot table
        templateEngine.injectData(userData);
        logger.info(String.format("Recieved message :  %s", userData));
    }

}
