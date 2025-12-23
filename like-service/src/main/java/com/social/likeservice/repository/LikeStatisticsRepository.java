package com.social.likeservice.repository;

import com.social.likeservice.entity.LikeStatistics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LikeStatisticsRepository extends JpaRepository<LikeStatistics, Long> {
}