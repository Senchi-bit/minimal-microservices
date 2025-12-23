package com.social.likeservice.listener;

import com.social.likeservice.entity.LikeStatistics;
import com.social.likeservice.repository.LikeRepository;
import com.social.likeservice.repository.LikeStatisticsRepository;
import com.social.processingservice.sagaEvent.LikeEvent;
import com.social.processingservice.sagaEvent.PostEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class LikeEventListener {

    @Autowired
    private LikeRepository likeRepository;

    @Autowired
    private LikeStatisticsRepository statisticsRepository;

    @JmsListener(destination = "like.queue")
    @Transactional
    public void handleLikeEvent(@Payload LikeEvent event) {
        try {
            if ("LIKE_INIT".equals(event.getEventType())) {
                // Инициализация статистики для нового поста
                LikeStatistics stats = new LikeStatistics();
                stats.setPostId(event.getPostId());
                stats.setLikeCount(0L);
                statisticsRepository.save(stats);

                System.out.println("Like statistics initialized for post: " + event.getPostId());

            } else if ("LIKE_ADD".equals(event.getEventType())) {
                // Добавление лайка
                com.social.likeservice.entity.Like like =
                        new com.social.likeservice.entity.Like();
                like.setPostId(event.getPostId());
                like.setUserId(event.getLikeId()); // Используем likeId как userId
                likeRepository.save(like);

                // Обновляем статистику
                updateStatistics(event.getPostId());


            } else if ("COMPENSATE".equals(event.getEventType())) {
                // Компенсационное действие: удаление статистики
                if (event.getPostId() != null) {
                    statisticsRepository.deleteById(event.getPostId());
                    likeRepository.deleteAllByPostId(event.getPostId());
                    System.out.println("Like compensation: deleted stats for post: " + event.getPostId());
                }
            }
        } catch (Exception e) {
            System.err.println("Error processing like event: " + e.getMessage());
            throw e;
        }
    }

    @JmsListener(destination = "compensation.queue")
    @Transactional
    public void handleCompensation(@Payload PostEvent event) {
        // Компенсация при откате Saga
        if (event.getPostId() != null) {
            statisticsRepository.deleteById(event.getPostId());
            likeRepository.deleteAllByPostId(event.getPostId());
            System.out.println("Compensation: deleted like data for post: " + event.getPostId());
        }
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
