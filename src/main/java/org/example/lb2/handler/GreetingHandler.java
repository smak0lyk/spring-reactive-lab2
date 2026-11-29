package org.example.lb2.handler;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import org.example.lb2.entity.Client;
import org.example.lb2.entity.Greeting;

@Component
public class GreetingHandler {
    private final org.example.lb2.repository.UserRepository userRepository;

    public GreetingHandler(org.example.lb2.repository.UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Mono<ServerResponse> hello(ServerRequest request) {

        return ServerResponse
                .ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(BodyInserters.fromValue(new Greeting("Hello, Spring")));
    }

    public Mono<ServerResponse> home(ServerRequest request) {
        return ServerResponse
                .ok()
                .contentType(MediaType.TEXT_HTML)
                .bodyValue("""
                        <!doctype html><html lang="uk"><head><meta charset="UTF-8"><title>ЛР5 Spring Security</title></head>
                        <body style="font:20px system-ui;margin:50px"><h1>ЛР5 — Spring WebFlux Security</h1>
                        <p>Вхід і доступ до сторінок за ролями з PostgreSQL.</p>
                        <p><a href="/login">Увійти</a> · <a href="/registration">Реєстрація</a></p>
                        <p><a href="/users">Сторінка User</a> · <a href="/admin">Сторінка Admin</a></p>
                        <p><a href="/logout">Вийти</a></p></body></html>
                        """);
    }

    public Mono<ServerResponse> getClients(ServerRequest request) {

        String start = request
                .queryParam("start")
                .orElse("0");


        Flux<Client> clients = Flux.just(
                        new Client(1L, "Vasya", "Pypkin", 18),
                        new Client(2L, "Iva", "Pypkina", 19),
                        new Client(3L, "Inna", "Pypkina", 20)
                )
                .skip(Long.valueOf(start))
                .take(2);

        return ServerResponse
                .ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(clients, Client.class);
    }


    public Mono<ServerResponse> users(ServerRequest request) {
        return request.principal().flatMap(principal -> ServerResponse.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(java.util.Map.of("page", "User Page", "username", principal.getName())));
    }

    public Mono<ServerResponse> admin(ServerRequest request) {
        return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON)
                .body(userRepository.findAll()
                        .map(user -> java.util.Map.of("id", user.getId(), "username", user.getUsername())),
                        java.util.Map.class);
    }
}
