package com.forohub.domain.service;

import com.forohub.domain.exception.DuplicateTitleException;
import com.forohub.domain.exception.NotFoundException;
import com.forohub.domain.model.Topic;
import com.forohub.domain.port.TopicRepositoryPort;
import com.forohub.domain.usecase.TopicUseCase;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class TopicService implements TopicUseCase {

    private final TopicRepositoryPort repository;

    public TopicService(TopicRepositoryPort repository) {
        this.repository = repository;
    }

    @Override
    public Topic createTopic(Topic topic) {
        Optional<Topic> existing = repository.findByTitulo(topic.getTitulo());
        if (existing.isPresent()) {
            throw new DuplicateTitleException("Título ya existente");
        }
        topic.setFechaCreacion(LocalDateTime.now());
        topic.setStatus("ACTIVE");
        return repository.save(topic);
    }

    @Override
    public Page<Topic> listTopics(Pageable pageable) {
        return repository.findAll(pageable);
    }

    @Override
    public Optional<Topic> getTopic(Long id) {
        return repository.findById(id);
    }

    @Override
    public Topic updateTopic(Long id, Topic updated) {
        Topic topic = repository.findById(id).orElseThrow(() -> new NotFoundException("Tópico no encontrado"));
        topic.setTitulo(updated.getTitulo());
        topic.setMensaje(updated.getMensaje());
        return repository.save(topic);
    }

    @Override
    public void deleteTopic(Long id) {
        repository.deleteById(id);
    }
}
