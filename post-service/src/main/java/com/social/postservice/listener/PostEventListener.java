package com.social.postservice.listener;

import com.social.postservice.entity.Post;
import com.social.postservice.repository.PostRepository;
import com.social.processingservice.sagaEvent.PostEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
public class PostEventListener {

    @Autowired
    private PostRepository postRepository;

    @JmsListener(destination = "post.queue")
    @Transactional
    public void handlePostEvent(PostEvent event) {
        try {
            System.out.println("Received PostEvent: " + event.getEventType() + " for saga: " + event.getEventId());

            if ("POST_CREATE".equals(event.getEventType())) {
                // Создание поста
                Post post = new Post();
                post.setTitle(event.getTitle());
                post.setContent(event.getContent());
                post.setAuthor(event.getAuthor());
                post.setCreatedAt(LocalDateTime.now());
                post.setUpdatedAt(LocalDateTime.now());
                post.setStatus("ACTIVE");

                Post savedPost = postRepository.save(post);

                System.out.println("Post created with ID: " + savedPost.getId());

            } else if ("COMPENSATE".equals(event.getEventType())) {
                // Компенсационное действие: удаление поста
                postRepository.deleteAll();
                System.out.println("Post compensation: deleted post with ID: " + event.getPostId());

            }
        } catch (Exception e) {
            System.err.println("Error processing post event: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to process PostEvent", e);
        }
    }
}