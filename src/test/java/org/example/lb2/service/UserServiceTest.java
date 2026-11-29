package org.example.lb2.service;

import org.example.lb2.entity.Role;
import org.example.lb2.entity.User;
import org.example.lb2.repository.*;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import java.util.HashSet;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class UserServiceTest {
    private final UserRepository users = mock(UserRepository.class);
    private final RoleRepository roles = mock(RoleRepository.class);
    private final RolesHasUsersRepository links = mock(RolesHasUsersRepository.class);
    private final UserService service = new UserService(users, links, roles);

    @Test
    void loadsBothAuthoritiesFromTheDatabase() {
        when(users.findByUsername("1111")).thenReturn(Mono.just(new User(1L, "1111", "hash")));
        when(links.findRoleIdsByUserId(1L)).thenReturn(Flux.just(1L, 2L));
        when(roles.findById(1L)).thenReturn(Mono.just(new Role(1L, "ROLE_User", new HashSet<>())));
        when(roles.findById(2L)).thenReturn(Mono.just(new Role(2L, "ROLE_Admin", new HashSet<>())));
        StepVerifier.create(service.findByUsername("1111"))
                .assertNext(user -> assertEquals(Set.of("ROLE_User", "ROLE_Admin"),
                        user.getAuthorities().stream().map(a -> a.getAuthority()).collect(java.util.stream.Collectors.toSet())))
                .verifyComplete();
    }

    @Test
    void unknownUsernameDoesNotAcquireAuthorities() {
        when(users.findByUsername("missing")).thenReturn(Mono.empty());
        StepVerifier.create(service.findByUsername("missing")).verifyComplete();
        verifyNoInteractions(links, roles);
    }
}
