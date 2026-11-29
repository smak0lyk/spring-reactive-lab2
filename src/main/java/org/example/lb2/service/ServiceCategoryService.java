package org.example.lb2.service;

import lombok.RequiredArgsConstructor;
import org.example.lb2.entity.ServiceCategory;
import org.example.lb2.repository.ServiceCategoryRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class ServiceCategoryService {
    private final ServiceCategoryRepository repository;

    public Flux<ServiceCategory> list() {
        return repository.findAllByOrderByIdAsc();
    }

    public Mono<ServiceCategory> get(long id) {
        return repository.findById(id)
                .switchIfEmpty(Mono.error(new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "ServiceCategory not found")));
    }

    public Mono<ServiceCategory> create(ServiceCategory entity) {
        entity.setId(null);
        return repository.save(entity);
    }

    public Mono<ServiceCategory> update(long id, ServiceCategory entity) {
        return get(id).flatMap(existing -> {
            entity.setId(id);
            return repository.save(entity);
        });
    }

    public Mono<Void> delete(long id) {
        return get(id).flatMap(repository::delete);
    }
}
