package com.ratnesh.distributedbuildly.intelligenceservice.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {
        @Bean
        public NewTopic fileStorageRequestTopic() {
            return TopicBuilder.name("file-storage-request-event")
                    .partitions(3)
                    .replicas(1)
                    .build();
        }


}
