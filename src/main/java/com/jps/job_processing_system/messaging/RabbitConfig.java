package com.jps.job_processing_system.messaging;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String JOBS_EXCHANGE    = "jobs.exchange";
    public static final String JOBS_QUEUE       = "jobs.queue";
    public static final String JOBS_ROUTING_KEY = "jobs.process";
    public static final String DLX              = "jobs.dlx";
    public static final String DLQ              = "jobs.dlq";
    public static final String DEAD_ROUTING_KEY = "jobs.dead";

    @Bean
    DirectExchange jobsExchange() {
        return new DirectExchange(JOBS_EXCHANGE, true, false);
    }

    @Bean
    Queue jobsQueue() {
        return QueueBuilder.durable(JOBS_QUEUE).deadLetterExchange(DLX).deadLetterRoutingKey(DEAD_ROUTING_KEY).build();
    }

    @Bean
    Binding jobsBinding() {
        return BindingBuilder.bind(jobsQueue()).to(jobsExchange()).with(JOBS_ROUTING_KEY);
    }

    @Bean
    DirectExchange deadLetterExchange() {
        return new DirectExchange(DLX, true, false);
    }

    @Bean
    Queue deadLetterQueue() {
        return QueueBuilder.durable(DLQ).build();
    }

    @Bean
    Binding deadLetterBinding() {
        return BindingBuilder.bind(deadLetterQueue()).to(deadLetterExchange()).with(DEAD_ROUTING_KEY);
    }
}
