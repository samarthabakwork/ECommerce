package com.ecommerce.UserService.services;

import com.ecommerce.UserService.dto.UserResponseDTO;
import com.ecommerce.UserService.entities.Role;
import com.ecommerce.UserService.entities.User;
import com.ecommerce.UserService.exception.DuplicateResourceException;
import com.ecommerce.UserService.exception.ResourceNotFoundException;
import com.ecommerce.UserService.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;


@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final UserService UserService;

    @Transactional(readOnly = true)
    public Page<UserResponseDTO> listUsers(Boolean isActive, String role, Pageable pageable) {
        Role roleEnum = null;
        if (role != null) {
            roleEnum = Role.valueOf(role);
        }
        return userRepository.findAllWithFilters(isActive, roleEnum, pageable)
                .map(UserService::mapToUserResponse);
    }

    @Transactional
    public UserResponseDTO deactivateUser(Long userId) {
        User user = findUserById(userId);
        user.setIsActive(false);
        User saved = userRepository.save(user);
        return UserService.mapToUserResponse(saved);
    }

    @Transactional
    public UserResponseDTO activateUser(Long userId) {
        User user = findUserById(userId);
        user.setIsActive(true);
        user.setDeletedAt(null);
        User saved = userRepository.save(user);
        return UserService.mapToUserResponse(saved);
    }


    @Transactional
    public void deleteUser(Long userId) {
        User user = findUserById(userId);

        if (user.getRole() == Role.ROLE_ADMIN) {
            long activeAdminCount = userRepository.countActiveAdmins(Role.ROLE_ADMIN);
            if (activeAdminCount <= 1) {
                throw new DuplicateResourceException("Cannot delete the last active admin");
            }
        }

        user.setIsActive(false);
        user.setDeletedAt(LocalDateTime.now());
        userRepository.save(user);
    }

    private User findUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
    }


}