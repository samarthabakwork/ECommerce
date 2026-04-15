package com.ecommerce.UserService.services;


import com.ecommerce.UserService.dto.ChangePasswordRequestDTO;
import com.ecommerce.UserService.dto.UpdateProfileRequestDTO;
import com.ecommerce.UserService.dto.UserResponseDTO;
import com.ecommerce.UserService.entities.Role;
import com.ecommerce.UserService.entities.User;
import com.ecommerce.UserService.exception.DuplicateResourceException;
import com.ecommerce.UserService.exception.InvalidCredentialsException;
import com.ecommerce.UserService.exception.InvalidOperationException;
import com.ecommerce.UserService.exception.ResourceNotFoundException;
import com.ecommerce.UserService.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;


@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public UserResponseDTO getProfile(String email) {
        User user = findActiveUserByEmail(email);
        return mapToUserResponse(user);
    }

    @Transactional
    public UserResponseDTO updateProfile(String email, UpdateProfileRequestDTO dto) {
        User user = findActiveUserByEmail(email);

        if (!user.getEmail().equals(dto.getEmail()) && userRepository.existsByEmail(dto.getEmail())) {
            throw new DuplicateResourceException("Email already in use: " + dto.getEmail());
        }

        user.setName(dto.getName());
        user.setEmail(dto.getEmail());

        User saved = userRepository.save(user);
        return mapToUserResponse(saved);
    }

    @Transactional
    public void changePassword(String email, ChangePasswordRequestDTO dto) {
        User user = findActiveUserByEmail(email);

        if (!passwordEncoder.matches(dto.getCurrentPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Current password is incorrect");
        }

        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        userRepository.save(user);
    }

    @Transactional
    public void deleteAccount(String email) {
        User user = findActiveUserByEmail(email);

        if (user.getRole() == Role.ROLE_ADMIN) {
            long activeAdminCount = userRepository.countActiveAdmins(Role.ROLE_ADMIN);
            if (activeAdminCount <= 1) {
                throw new InvalidOperationException("Cannot delete the last active admin account");
            }
        }

        user.setIsActive(false);
        user.setDeletedAt(LocalDateTime.now());
        userRepository.save(user);

    }


    private User findActiveUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .filter(u -> u.getIsActive() && u.getDeletedAt() == null)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }

    UserResponseDTO mapToUserResponse(User user) {
        return UserResponseDTO.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .isActive(user.getIsActive())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
