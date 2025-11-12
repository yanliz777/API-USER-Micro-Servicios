package com.jwt.yf.demojwt.services;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.stereotype.Component;

import static com.jwt.yf.demojwt.config.RabbitConfig.EXCHANGE_NOTIF;
import static com.jwt.yf.demojwt.config.RabbitConfig.ROUTING_KEY;

@Component
@RequiredArgsConstructor
public class NotifierEventService {

    private final AmqpTemplate amqpTemplate;

    public void sendTest(String message) {
        amqpTemplate.convertAndSend(EXCHANGE_NOTIF, ROUTING_KEY, message);
    }
}
