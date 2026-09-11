package com.emanuele.incidentmanagement.notificationservice.kafka;

import org.apache.kafka.common.TopicPartition;
import org.slf4j.*;
import org.springframework.context.annotation.*;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.*;
import org.springframework.util.backoff.ExponentialBackOff;

@Configuration
public class KafkaConsumerConfig {
    private static final Logger log=LoggerFactory.getLogger(KafkaConsumerConfig.class);
    @Bean DefaultErrorHandler kafkaErrorHandler(KafkaTemplate<Object,Object> template){
        DeadLetterPublishingRecoverer recoverer=new DeadLetterPublishingRecoverer(template,(record,ex)->new TopicPartition("incident-events-dlt",record.partition()));
        ExponentialBackOff backOff=new ExponentialBackOff(1000L,2.0); backOff.setMaxInterval(5000L); backOff.setMaxElapsedTime(10000L);
        DefaultErrorHandler handler=new DefaultErrorHandler(recoverer,backOff); handler.setRetryListeners((record,ex,attempt)->log.warn("Kafka retry attempt={} topic={} offset={}",attempt,record.topic(),record.offset())); return handler;
    }
}
