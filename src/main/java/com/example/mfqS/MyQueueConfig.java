package com.example.mfqS;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MyQueueConfig {

    @Bean
    public Queue myFirstQueue() {
        return QueueBuilder.durable("my_first_queue").build();
    }

}
