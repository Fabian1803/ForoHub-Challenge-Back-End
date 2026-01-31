package com.forohub.domain.usecase;

import com.forohub.domain.model.Topic;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface TopicUseCase {
    Topic createTopic(Topic topic);
    Page<Topic> listTopics(Pageable pageable);
    Optional<Topic> getTopic(Long id);
    Topic updateTopic(Long id, Topic updated);
    void deleteTopic(Long id);
}
