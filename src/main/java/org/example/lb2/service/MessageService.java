package org.example.lb2.service;

import lombok.RequiredArgsConstructor;
import org.example.lb2.entity.Message;
import org.example.lb2.repository.MessageRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class MessageService {
    private final MessageRepository messageRepository;

    public Flux<Message> list(long start, long count) {
        if (start < 0 || count < 1 || count > 100) {
            return Flux.error(new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "start must be >= 0 and count must be between 1 and 100"));
        }
        return messageRepository.findPage(start, count);
    }

    public Mono<Message> addOne(Message message) {
        message.setId(null);
        return messageRepository.save(message);
    }
}
