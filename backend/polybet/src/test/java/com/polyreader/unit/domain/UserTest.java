package com.polyreader.unit.domain;

import com.polyreader.domain.entity.User;
import com.polyreader.domain.valueobject.UserRole;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.*;

/**
 * Testes unitários para a entidade de domínio {@link User}.
 *
 * <p>Zero dependências de Spring — testa apenas a lógica pura do domínio.
 * Esses testes são ultra-rápidos e devem representar &gt;90% da cobertura
 * da camada domain.
 */
@DisplayName("User Domain Entity Tests")
class UserTest {

    @Test
    @DisplayName("User.create() deve gerar UUID, role USER e active=true")
    void createUser_shouldSetDefaults() {
        User user = User.create("test@example.com", "hash123", "Test User");

        assertThat(user.getId()).isNotNull();
        assertThat(user.getEmail()).isEqualTo("test@example.com");
        assertThat(user.getPasswordHash()).isEqualTo("hash123");
        assertThat(user.getDisplayName()).isEqualTo("Test User");
        assertThat(user.getRole()).isEqualTo(UserRole.USER);
        assertThat(user.isActive()).isTrue();
        assertThat(user.getCreatedAt()).isNotNull();
        assertThat(user.getUpdatedAt()).isNotNull();
    }

    @Test
    @DisplayName("deactivate() deve setar active=false e atualizar updatedAt")
    void deactivateUser_shouldSetActiveFalse() throws InterruptedException {
        User user = User.create("test@example.com", "hash123", "Test User");
        Instant before = user.getUpdatedAt();

        Thread.sleep(10); // Garantir que updatedAt muda
        user.deactivate();

        assertThat(user.isActive()).isFalse();
        assertThat(user.getUpdatedAt()).isAfter(before);
    }

    @Test
    @DisplayName("updateDisplayName() deve atualizar o nome e updatedAt")
    void updateDisplayName_shouldChangeNameAndTimestamp() throws InterruptedException {
        User user = User.create("test@example.com", "hash123", "Old Name");
        Instant before = user.getUpdatedAt();

        Thread.sleep(10);
        user.updateDisplayName("New Name");

        assertThat(user.getDisplayName()).isEqualTo("New Name");
        assertThat(user.getUpdatedAt()).isAfter(before);
    }

    @Test
    @DisplayName("Dois User.create() com mesmo email devem ter UUIDs diferentes")
    void create_shouldGenerateUniqueIds() {
        User user1 = User.create("same@example.com", "hash1", "User 1");
        User user2 = User.create("same@example.com", "hash2", "User 2");

        assertThat(user1.getId()).isNotEqualTo(user2.getId());
    }
}
