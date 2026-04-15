package com.ecommerce.UserService.controllers;

import com.ecommerce.UserService.dto.ChangePasswordRequestDTO;
import com.ecommerce.UserService.dto.UpdateProfileRequestDTO;
import com.ecommerce.UserService.dto.UserResponseDTO;
import com.ecommerce.UserService.services.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService UserService;

    @GetMapping("/viewprofile")
    public ResponseEntity<UserResponseDTO> getProfile(@AuthenticationPrincipal String email) {
        UserResponseDTO response = UserService.getProfile(email);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PutMapping("/updateprofile")
    public ResponseEntity<UserResponseDTO> updateProfile(
            @AuthenticationPrincipal String email,
            @Valid @RequestBody UpdateProfileRequestDTO dto) {
        UserResponseDTO response = UserService.updateProfile(email, dto);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PatchMapping("/changepassword")
    public ResponseEntity<Void> changePassword(
            @AuthenticationPrincipal String email,
            @Valid @RequestBody ChangePasswordRequestDTO dto) {
        UserService.changePassword(email, dto);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @DeleteMapping("/deleteaccount")
    public ResponseEntity<Void> deleteAccount(
            @AuthenticationPrincipal String email,
            HttpServletRequest request) {
        UserService.deleteAccount(email);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }


}
