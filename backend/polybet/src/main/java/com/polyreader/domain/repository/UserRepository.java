package com.polyreader.domain.repository;

import com.polyreader.domain.entity.User;

import java.util.Optional;
import java.util.UUID;

/**
 * Port de repositório para {@link User}.
 *
 * <p><b>Por que no domínio?</b> Esta interface define O QUE o domínio precisa
 * persistir — não COMO. A regra "preciso buscar usuário por email" é uma
 * necessidade do caso de uso de autenticação, portanto pertence ao domínio.
 *
 * <p>A implementação concreta {@code UserRepositoryAdapter} fica em
 * {@code infrastructure/persistence/adapter} e usa Spring Data JPA.
 * O domínio nunca sabe disso.
 */
public interface UserRepository {

    User save(User user);

    Optional<User> findById(UUID id);

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
}
