package com.forohub.adapters.rest;

import com.forohub.adapters.rest.dto.CreateTopicRequest;
import com.forohub.adapters.rest.dto.UpdateTopicRequest;
import com.forohub.domain.exception.DuplicateTitleException;
import com.forohub.domain.exception.NotFoundException;
import com.forohub.domain.model.Topic;
import com.forohub.domain.usecase.TopicUseCase;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.Optional;

@RestController
@RequestMapping("/topicos")
public class TopicController {

    private final TopicUseCase service;

    @Autowired
    public TopicController(TopicUseCase service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<?> create(@Validated @RequestBody CreateTopicRequest dto) {
        Topic toCreate = new Topic();
        toCreate.setTitulo(dto.getTitulo());
        toCreate.setMensaje(dto.getMensaje());
        toCreate.setAutor(dto.getAutor());
        toCreate.setCurso(dto.getCurso());
        try {
            Topic created = service.createTopic(toCreate);
            HttpHeaders headers = new HttpHeaders();
            headers.setLocation(URI.create("/topicos/" + created.getId()));
            return new ResponseEntity<>(created, headers, HttpStatus.CREATED);
        } catch (DuplicateTitleException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<Page<Topic>> list(@RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Topic> result = service.listTopics(pageable);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable Long id) {
        Optional<Topic> topic = service.getTopic(id);
        return topic.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @Validated @RequestBody UpdateTopicRequest dto) {
        Topic toUpdate = new Topic();
        toUpdate.setTitulo(dto.getTitulo());
        toUpdate.setMensaje(dto.getMensaje());
        try {
            Topic updated = service.updateTopic(id, toUpdate);
            return ResponseEntity.ok(updated);
        } catch (NotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (DuplicateTitleException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deleteTopic(id);
        return ResponseEntity.noContent().build();
    }
}
