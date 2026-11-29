package org.example.lb2.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.lb2.entity.ServiceCategory;
import org.example.lb2.service.ServiceCategoryService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class ServiceCategoryController {
    private final ServiceCategoryService service;

    @GetMapping
    public Flux<ServiceCategory> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public Mono<ServiceCategory> get(@PathVariable long id) {
        return service.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<ServiceCategory> create(@Valid @RequestBody ServiceCategory entity) {
        return service.create(entity);
    }

    @PutMapping("/{id}")
    public Mono<ServiceCategory> update(
            @PathVariable long id,
            @Valid @RequestBody ServiceCategory entity) {
        return service.update(id, entity);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> delete(@PathVariable long id) {
        return service.delete(id);
    }
}
