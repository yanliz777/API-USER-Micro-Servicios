package com.jwt.yf.demojwt.rabbit;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import static com.jwt.yf.demojwt.config.RabbitConfig.QUEUE_NOTIF;

@Component
public class NotificationListener {

    @RabbitListener(queues = QUEUE_NOTIF)
    public void onMessage(String msg) {
        System.out.println("[Rabbit] Mensaje recibido: " + msg);
    }
}