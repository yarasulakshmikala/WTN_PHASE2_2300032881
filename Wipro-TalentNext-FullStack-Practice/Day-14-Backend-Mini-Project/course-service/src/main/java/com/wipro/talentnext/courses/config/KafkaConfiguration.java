package com.wipro.talentnext.courses.config;

import com.wipro.talentnext.shared.events.StudentRegisteredEvent;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.serializer.ErrorHandlingDeserializer;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.boot.autoconfigure.kafka.KafkaProperties;
import org.springframework.util.backoff.FixedBackOff;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import java.util.HashMap;

@Configuration
public class KafkaConfiguration {
    @Bean
    NewTopic studentRegisteredTopic(@Value("${app.kafka.topics.student-registered:student-registered}") String name) {
        return TopicBuilder.name(name).partitions(1).replicas(1).build();
    }

    @Bean
    NewTopic studentRegisteredDlt(@Value("${app.kafka.topics.student-registered-dlt:student-registered-dlt}") String name) {
        return TopicBuilder.name(name).partitions(1).replicas(1).build();
    }

    @Bean
    NewTopic courseCreatedTopic(@Value("${app.kafka.topics.course-created:course-created}") String name) {
        return TopicBuilder.name(name).partitions(1).replicas(1).build();
    }

    @Bean
    NewTopic studentEnrolledTopic(@Value("${app.kafka.topics.student-enrolled:student-enrolled}") String name) {
        return TopicBuilder.name(name).partitions(1).replicas(1).build();
    }

    @Bean
    ConsumerFactory<String, StudentRegisteredEvent> studentEventConsumerFactory(KafkaProperties properties) {
        var config = new HashMap<>(properties.buildConsumerProperties());
        var valueDeserializer = new ErrorHandlingDeserializer<>(
                new JsonDeserializer<>(StudentRegisteredEvent.class, false).trustedPackages("com.wipro.talentnext.shared.events"));
        return new DefaultKafkaConsumerFactory<>(config, new StringDeserializer(), valueDeserializer);
    }

    @Bean
    ConcurrentKafkaListenerContainerFactory<String, StudentRegisteredEvent> kafkaListenerContainerFactory(
            ConsumerFactory<String, StudentRegisteredEvent> studentEventConsumerFactory,
            KafkaTemplate<Object, Object> kafkaTemplate,
            @Value("${app.kafka.topics.student-registered-dlt:student-registered-dlt}") String dlt) {
        var factory = new ConcurrentKafkaListenerContainerFactory<String, StudentRegisteredEvent>();
        factory.setConsumerFactory(studentEventConsumerFactory);
        var recoverer = new DeadLetterPublishingRecoverer(kafkaTemplate,
                (record, exception) -> new TopicPartition(dlt, record.partition()));
        factory.setCommonErrorHandler(new DefaultErrorHandler(recoverer, new FixedBackOff(1000L, 2L)));
        return factory;
    }
}
