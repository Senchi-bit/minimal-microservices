package com.social.processingservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.jms.annotation.EnableJms;

@SpringBootApplication
@EnableDiscoveryClient
@EnableJms
public class PostProcessingApplication {
    public static void main(String[] args) {
        SpringApplication.run(PostProcessingApplication.class, args);
        System.out.println("Post processing сервер запущен!");
    }
}