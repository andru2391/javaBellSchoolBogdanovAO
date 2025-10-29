package ru.bell.config.kafka;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    @Value("${kafka.topic.cars}")
    private String carsTopic;

    @Value("${kafka.topic.clients}")
    private String clientsTopic;

    @Value("${kafka.topic.contracts}")
    private String contractsTopic;

    @Value("${kafka.topic.payments}")
    private String paymentsTopic;

    @Bean
    public NewTopic carsTopic() {
        return TopicBuilder.name(carsTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic clientsTopic() {
        return TopicBuilder.name(clientsTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic contractsTopic() {
        return TopicBuilder.name(contractsTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic paymentsTopic() {
        return TopicBuilder.name(paymentsTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }
}