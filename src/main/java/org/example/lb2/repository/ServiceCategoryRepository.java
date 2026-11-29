package org.example.lb2.repository;

import org.example.lb2.entity.ServiceCategory;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

public interface ServiceCategoryRepository extends ReactiveCrudRepository<ServiceCategory, Long> {
    Flux<ServiceCategory> findAllByOrderByIdAsc();
}
