package com.social.processingservice.sagaEvent;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PostEvent implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private String eventId;
    private String eventType;
    private Long postId;
    private String title;
    private String content;
    private String author;
    private LocalDateTime timestamp;
}