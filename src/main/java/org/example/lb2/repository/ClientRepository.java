package org.example.lb2.repository;

import org.example.lb2.entity.Client;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

public interface ClientRepository extends ReactiveCrudRepository<Client, Long> {
    Flux<Client> findAllByOrderByIdAsc();
}
