package com.social.postservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.jms.annotation.EnableJms;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
@EnableJms
public class PostStorageApplication {
    public static void main(String[] args) {
        SpringApplication.run(PostStorageApplication.class, args);
        System.out.println("Post Storage сервис запущен!");
    }
}