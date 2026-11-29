package org.example.lb2.service;

import lombok.RequiredArgsConstructor;
import org.example.lb2.entity.ServiceRequest;
import org.example.lb2.repository.ServiceRequestRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class ServiceRequestService {
    private final ServiceRequestRepository repository;

    public Flux<ServiceRequest> list() {
        return repository.findAllByOrderByIdAsc();
    }

    public Mono<ServiceRequest> get(long id) {
        return repository.findById(id)
                .switchIfEmpty(Mono.error(new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "ServiceRequest not found")));
    }

    public Mono<ServiceRequest> create(ServiceRequest entity) {
        entity.setId(null);
        return repository.save(entity);
    }

    public Mono<ServiceRequest> update(long id, ServiceRequest entity) {
        return get(id).flatMap(existing -> {
            entity.setId(id);
            return repository.save(entity);
        });
    }

    public Mono<Void> delete(long id) {
        return get(id).flatMap(repository::delete);
    }
}
