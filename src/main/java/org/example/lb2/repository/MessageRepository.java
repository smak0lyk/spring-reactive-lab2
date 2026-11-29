package org.example.lb2.repository;

import org.example.lb2.entity.Message;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

public interface MessageRepository extends ReactiveCrudRepository<Message, Long> {
    @Query("SELECT id, data FROM message ORDER BY id LIMIT :count OFFSET :start")
    Flux<Message> findPage(long start, long count);
}
