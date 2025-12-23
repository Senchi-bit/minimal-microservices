package com.social.likeservice.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "like_statistics")
@Data
public class LikeStatistics {
    @Id
    private Long postId;

    private Long likeCount = 0L;
    private LocalDateTime lastUpdated;

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        lastUpdated = LocalDateTime.now();
    }
}



