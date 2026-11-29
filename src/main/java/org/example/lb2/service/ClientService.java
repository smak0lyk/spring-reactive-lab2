package org.example.lb2.service;

import lombok.RequiredArgsConstructor;
import org.example.lb2.entity.Client;
import org.example.lb2.repository.ClientRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class ClientService {
    private final ClientRepository repository;

    public Flux<Client> list() {
        return repository.findAllByOrderByIdAsc();
    }

    public Mono<Client> get(long id) {
        return repository.findById(id)
                .switchIfEmpty(Mono.error(new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Client not found")));
    }

    public Mono<Client> create(Client entity) {
        entity.setId(null);
        return repository.save(entity);
    }

    public Mono<Client> update(long id, Client entity) {
        return get(id).flatMap(existing -> {
            entity.setId(id);
            return repository.save(entity);
        });
    }

    public Mono<Void> delete(long id) {
        return get(id).flatMap(repository::delete);
    }
}
