package com.forohub.domain.port;

import com.forohub.domain.model.Topic;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface TopicRepositoryPort {
    Topic save(Topic topic);
    Optional<Topic> findById(Long id);
    Optional<Topic> findByTitulo(String titulo);
    Page<Topic> findAll(Pageable pageable);
    void deleteById(Long id);
}
