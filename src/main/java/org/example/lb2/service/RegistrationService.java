package org.example.lb2.service;

import java.nio.charset.StandardCharsets;
import lombok.RequiredArgsConstructor;
import org.example.lb2.entity.User;
import org.example.lb2.entity.RolesHasUsers;
import org.example.lb2.repository.*;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.reactive.TransactionalOperator;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Service
@RequiredArgsConstructor
public class RegistrationService {
    private final UserRepository users;
    private final RoleRepository roles;
    private final RolesHasUsersRepository links;
    private final PasswordEncoder encoder;
    private final TransactionalOperator transactions;

    public Mono<User> register(String username, String password) {
        if (username == null || !username.matches("[A-Za-z0-9_.-]{3,100}")
                || password == null || password.length() < 4
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            return Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Username: 3-100 letters, digits, _, . or -. Password: 4-72 UTF-8 bytes."));
        }
        return Mono.fromCallable(() -> encoder.encode(password))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(hash -> roles.findByName("ROLE_User")
                        .switchIfEmpty(Mono.error(new IllegalStateException("ROLE_User is missing")))
                        .flatMap(role -> users.save(new User(null, username, hash))
                                .flatMap(user -> links.save(new RolesHasUsers(null, role.getId(), user.getId()))
                                        .thenReturn(user))))
                .as(transactions::transactional)
                .onErrorMap(DuplicateKeyException.class, error ->
                        new ResponseStatusException(HttpStatus.CONFLICT, "Username is already registered"));
    }
}
