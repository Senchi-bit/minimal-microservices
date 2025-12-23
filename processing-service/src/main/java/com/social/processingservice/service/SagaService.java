package com.social.processingservice.service;

import com.social.processingservice.dto.PostRequest;
import com.social.processingservice.dto.PostResponse;
import com.social.processingservice.sagaEvent.LikeEvent;
import com.social.processingservice.sagaEvent.PostEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class SagaService {

    private static final String POST_QUEUE = "post.queue";
    private static final String LIKE_QUEUE = "like.queue";
    private static final String COMPENSATION_QUEUE = "compensation.queue";

    @Autowired
    private JmsTemplate jmsTemplate;

    @Transactional
    public PostResponse createPostWithSaga(PostRequest request) {
        String sagaId = UUID.randomUUID().toString();
        System.out.println("Starting Saga with ID: " + sagaId);


        try {


            System.out.println("Validation passed for post: " + request.getTitle());

            PostEvent postEvent = new PostEvent();
            postEvent.setEventId(sagaId);
            postEvent.setEventType("POST_CREATE");
            postEvent.setTitle(request.getTitle());
            postEvent.setContent(request.getContent());
            postEvent.setAuthor(request.getAuthor());
            postEvent.setTimestamp(LocalDateTime.now());

            System.out.println("Sending PostEvent to queue: " + POST_QUEUE);
            jmsTemplate.convertAndSend(POST_QUEUE, postEvent);
            System.out.println("PostEvent sent successfully");

            LikeEvent likeEvent = new LikeEvent();
            likeEvent.setEventId(sagaId);
            likeEvent.setEventType("LIKE_INIT");
            likeEvent.setPostId(1L);
            likeEvent.setTimestamp(LocalDateTime.now());

            System.out.println("Sending LikeEvent to queue: " + LIKE_QUEUE);
            jmsTemplate.convertAndSend(LIKE_QUEUE, likeEvent);
            System.out.println("LikeEvent sent successfully");


            PostResponse response = new PostResponse();
            response.setId(System.currentTimeMillis());
            response.setTitle(request.getTitle());
            response.setContent(request.getContent());
            response.setAuthor(request.getAuthor());
            response.setStatus("PROCESSING");
            response.setCreatedAt(LocalDateTime.now());

            System.out.println("Saga completed successfully for request: " + request.getTitle());


            if(true){
                throw new IllegalArgumentException("Content contains spam");
            }
            return response;


        } catch (Exception e) {
            System.err.println("Saga failed: " + e.getMessage());
            e.printStackTrace();


            try {
                sendCompensationEvent(sagaId, e.getMessage());
            } catch (Exception ex) {
                System.err.println("Failed to send compensation event: " + ex.getMessage());
            }

            throw new RuntimeException("Failed to create post: " + e.getMessage(), e);
        }
    }

    private void sendCompensationEvent(String sagaId, String reason) {
        System.out.println("Sending compensation event for Saga ID: " + sagaId);
        PostEvent compensationEvent = new PostEvent();
        compensationEvent.setEventId(sagaId);
        compensationEvent.setEventType("COMPENSATE");
        compensationEvent.setTimestamp(LocalDateTime.now());
        compensationEvent.setContent("Compensation reason: " + reason);
        jmsTemplate.convertAndSend(POST_QUEUE, compensationEvent);
        System.out.println("Compensation event sent");
    }
}