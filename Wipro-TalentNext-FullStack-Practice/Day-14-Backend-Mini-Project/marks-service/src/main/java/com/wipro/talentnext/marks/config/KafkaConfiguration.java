package com.wipro.talentnext.marks.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfiguration {
    @Bean
    NewTopic marksRecordedTopic(@Value("${app.kafka.topics.marks-recorded:marks-recorded}") String name) {
        return TopicBuilder.name(name).partitions(1).replicas(1).build();
    }
}
