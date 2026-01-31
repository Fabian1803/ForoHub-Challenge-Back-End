package com.forohub.adapters.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SpringDataTopicRepository extends JpaRepository<TopicEntity, Long> {
    Optional<TopicEntity> findByTitulo(String titulo);
}
