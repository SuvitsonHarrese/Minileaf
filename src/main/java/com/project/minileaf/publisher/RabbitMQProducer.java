package com.project.minileaf.publisher;

import java.util.logging.Logger;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.project.minileaf.dto.UserData;

@Service
public class RabbitMQProducer {

    private static final Logger logger = Logger.getLogger(RabbitMQProducer.class.getName());

    @Value("${sampleExchange}")
    private String exchange;

    @Value("${sampleRoutingKey}")
    private String routingKey;

    private RabbitTemplate rabbitTemplate;

    public RabbitMQProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendInjectData(UserData userData) {
        logger.info(String.format("User data sent : %s", userData));
        rabbitTemplate.convertAndSend(exchange, routingKey, userData);
        logger.info(String.format("User data sent complete : %s", userData));

    }
}
