package org.example.lb2.repository;

import org.example.lb2.entity.RolesHasUsers;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

public interface RolesHasUsersRepository extends ReactiveCrudRepository<RolesHasUsers, Long> {
    @Query("SELECT role_id FROM roles_has_users WHERE user_id = :userId ORDER BY role_id")
    Flux<Long> findRoleIdsByUserId(Long userId);
}
