package com.ratnesh.distributedbuildly.workspaceservice.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {
    @Bean
    public NewTopic fileStorageResponseTopic() {
        return new NewTopic("file-store-responses",3, (short) 1);
    }


}
