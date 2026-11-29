package org.example.lb2.repository;

import org.example.lb2.entity.ServiceRequest;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

public interface ServiceRequestRepository extends ReactiveCrudRepository<ServiceRequest, Long> {
    Flux<ServiceRequest> findAllByOrderByIdAsc();
}
