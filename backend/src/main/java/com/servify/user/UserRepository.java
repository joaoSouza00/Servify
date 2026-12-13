package com.servify.user;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, UUID> {

    boolean existsByEmail(String email);

    /** Contas excluídas (anonimizadas, RN22) não podem entrar. */
    Optional<User> findByEmailAndDeletedAtIsNull(String email);
}
