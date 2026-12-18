package com.university.queue;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class QueueManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(QueueManagementApplication.class, args);
    }
}
