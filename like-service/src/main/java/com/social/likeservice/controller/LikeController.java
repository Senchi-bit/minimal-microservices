package com.social.likeservice.controller;

import com.social.likeservice.entity.Like;
import com.social.likeservice.entity.LikeStatistics;
import com.social.likeservice.repository.LikeRepository;
import com.social.likeservice.repository.LikeStatisticsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/likes")
public class LikeController {

    @Autowired
    private LikeRepository likeRepository;

    @Autowired
    private LikeStatisticsRepository statisticsRepository;

    @PostMapping("/{postId}/{userId}")
    public ResponseEntity<Map<String, Object>> addLike(
            @PathVariable Long postId,
            @PathVariable Long userId) {

        Map<String, Object> response = new HashMap<>();

        if (likeRepository.existsByPostIdAndUserId(postId, userId)) {
            response.put("message", "User already liked this post");
            return ResponseEntity.badRequest().body(response);
        }

        Like like = new Like();
        like.setPostId(postId);
        like.setUserId(userId);
        likeRepository.save(like);

        // Обновляем статистику
        updateStatistics(postId);

        response.put("message", "Like added successfully");
        response.put("likeId", like.getId());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/statistics/{postId}")
    public ResponseEntity<LikeStatistics> getStatistics(@PathVariable Long postId) {
        Optional<LikeStatistics> stats = statisticsRepository.findById(postId);
        return stats.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/count/{postId}")
    public ResponseEntity<Map<String, Long>> getLikeCount(@PathVariable Long postId) {
        Long count = likeRepository.countByPostId(postId);
        Map<String, Long> response = new HashMap<>();
        response.put("postId", postId);
        response.put("likeCount", count);
        return ResponseEntity.ok(response);
    }

    private void updateStatistics(Long postId) {
        LikeStatistics stats = statisticsRepository.findById(postId)
                .orElseGet(() -> {
                    LikeStatistics newStats = new LikeStatistics();
                    newStats.setPostId(postId);
                    return newStats;
                });

        Long count = likeRepository.countByPostId(postId);
        stats.setLikeCount(count);
        statisticsRepository.save(stats);
    }
}