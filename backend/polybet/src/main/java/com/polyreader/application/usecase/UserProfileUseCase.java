package com.polyreader.application.usecase;

import com.polyreader.application.dto.request.UpdateProfileRequest;
import com.polyreader.application.dto.response.UserProfileResponse;
import com.polyreader.domain.entity.User;
import com.polyreader.domain.exception.ResourceNotFoundException;
import com.polyreader.domain.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Use case de gerenciamento do perfil do usuário autenticado.
 */
@Service
public class UserProfileUseCase {

    private final UserRepository userRepository;

    public UserProfileUseCase(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /** GET /me — retorna perfil do usuário autenticado. */
    public UserProfileResponse getProfile(String userId) {
        User user = findUser(userId);
        return toResponse(user);
    }

    /** PATCH /me — atualiza displayName (único campo editável agora). */
    @Transactional
    public UserProfileResponse updateProfile(String userId, UpdateProfileRequest request) {
        User user = findUser(userId);

        if (request.displayName() != null && !request.displayName().isBlank()) {
            user.updateDisplayName(request.displayName());
            userRepository.save(user);
        }

        return toResponse(user);
    }

    /** DELETE /me — soft delete da conta. */
    @Transactional
    public void deactivateAccount(String userId) {
        User user = findUser(userId);
        user.deactivate();
        userRepository.save(user);
    }

    private User findUser(String userId) {
        return userRepository.findById(UUID.fromString(userId))
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
    }

    private UserProfileResponse toResponse(User u) {
        return new UserProfileResponse(u.getId(), u.getEmail(),
                u.getDisplayName(), u.getRole(), u.getCreatedAt());
    }
}
