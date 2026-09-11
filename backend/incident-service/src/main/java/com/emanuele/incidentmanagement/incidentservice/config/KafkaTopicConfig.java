package com.emanuele.incidentmanagement.incidentservice.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {
    @Bean
    NewTopic incidentEventsTopic() {
        return TopicBuilder.name("incident-events").partitions(3).replicas(1).build();
    }

    @Bean
    NewTopic incidentEventsDltTopic() {
        return TopicBuilder.name("incident-events-dlt").partitions(3).replicas(1).build();
    }
}
