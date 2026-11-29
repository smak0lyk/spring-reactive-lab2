package org.example.lb2.controller;

import lombok.RequiredArgsConstructor;
import org.example.lb2.service.RegistrationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.result.view.Rendering;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Controller
@RequiredArgsConstructor
public class RegistrationController {
    private final RegistrationService service;

    @GetMapping("/registration")
    public Rendering form() { return Rendering.view("registration").build(); }

    @PostMapping(value = "/registration", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public Mono<Rendering> register(ServerWebExchange exchange) {
        return exchange.getFormData()
                .flatMap(form -> service.register(form.getFirst("username"), form.getFirst("password")))
                .map(user -> Rendering.redirectTo("/login?registered").build())
                .onErrorResume(ResponseStatusException.class, error -> {
                    if (error.getStatusCode().equals(HttpStatus.BAD_REQUEST)
                            || error.getStatusCode().equals(HttpStatus.CONFLICT)) {
                        return Mono.just(Rendering.view("registration")
                                .status(error.getStatusCode())
                                .modelAttribute("error", error.getReason()).build());
                    }
                    return Mono.error(error);
                });
    }
}
