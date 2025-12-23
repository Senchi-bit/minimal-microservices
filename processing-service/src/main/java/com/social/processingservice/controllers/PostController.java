package com.social.processingservice.controllers;

import com.social.processingservice.dto.PostRequest;
import com.social.processingservice.dto.PostResponse;
import com.social.processingservice.service.SagaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    @Autowired
    private SagaService sagaService;

    @PostMapping
    public ResponseEntity<PostResponse> createPost(@RequestBody PostRequest request) {
        PostResponse response = sagaService.createPostWithSaga(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<String> getPostStatus(@PathVariable Long id) {
        return ResponseEntity.ok("Post processing status for id: " + id);
    }
}
