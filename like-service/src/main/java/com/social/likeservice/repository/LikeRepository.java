package com.social.likeservice.repository;

import com.social.likeservice.entity.Like;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface LikeRepository extends JpaRepository<Like, Long> {
    boolean existsByPostIdAndUserId(Long postId, Long userId);
    Long countByPostId(Long postId);

    @Transactional
    @Modifying
    @Query("DELETE FROM Like l WHERE l.postId = :postId")
    void deleteAllByPostId(@Param("postId") Long postId);
}

