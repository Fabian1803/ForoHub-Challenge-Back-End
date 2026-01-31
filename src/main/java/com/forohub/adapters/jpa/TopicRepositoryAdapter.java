package com.forohub.adapters.out.persistence;

import com.forohub.domain.model.Topic;
import com.forohub.domain.port.TopicRepositoryPort;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class TopicRepositoryAdapter implements TopicRepositoryPort {

    private final SpringDataTopicRepository repo;

    public TopicRepositoryAdapter(SpringDataTopicRepository repo) {
        this.repo = repo;
    }

    private Topic toDomain(TopicEntity e) {
        Topic t = new Topic();
        t.setId(e.getId());
        t.setTitulo(e.getTitulo());
        t.setMensaje(e.getMensaje());
        t.setAutor(e.getAutor());
        t.setCurso(e.getCurso());
        t.setFechaCreacion(e.getFechaCreacion());
        t.setStatus(e.getStatus());
        return t;
    }

    private TopicEntity toEntity(Topic t) {
        TopicEntity e = new TopicEntity();
        e.setId(t.getId());
        e.setTitulo(t.getTitulo());
        e.setMensaje(t.getMensaje());
        e.setAutor(t.getAutor());
        e.setCurso(t.getCurso());
        e.setFechaCreacion(t.getFechaCreacion());
        e.setStatus(t.getStatus());
        return e;
    }

    @Override
    public Topic save(Topic topic) {
        TopicEntity e = toEntity(topic);
        TopicEntity saved = repo.save(e);
        return toDomain(saved);
    }

    @Override
    public Optional<Topic> findById(Long id) {
        return repo.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Topic> findByTitulo(String titulo) {
        return repo.findByTitulo(titulo).map(this::toDomain);
    }

    @Override
    public Page<Topic> findAll(Pageable pageable) {
        org.springframework.data.domain.Page<TopicEntity> p = repo.findAll(pageable);
        return new PageImpl<>(p.getContent().stream().map(this::toDomain).collect(Collectors.toList()), pageable, p.getTotalElements());
    }

    @Override
    public void deleteById(Long id) {
        repo.deleteById(id);
    }
}
