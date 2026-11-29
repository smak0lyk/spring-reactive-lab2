package org.example.lb2.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.lb2.entity.Message;
import org.example.lb2.service.MessageService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/controller")
@RequiredArgsConstructor
public class MainController {
    private final MessageService messageService;

    @GetMapping
    public Flux<Message> list(
            @RequestParam(defaultValue = "0") long start,
            @RequestParam(defaultValue = "3") long count) {
        return messageService.list(start, count);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<Message> create(@Valid @RequestBody Message message) {
        return messageService.addOne(message);
    }
}
