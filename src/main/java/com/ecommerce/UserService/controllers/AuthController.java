package com.ecommerce.UserService.controllers;


import com.ecommerce.UserService.dto.LoginRequestDTO;
import com.ecommerce.UserService.dto.RegisterRequestDTO;
import com.ecommerce.UserService.dto.AuthResponseDTO;
import com.ecommerce.UserService.dto.UserResponseDTO;
import com.ecommerce.UserService.services.AuthService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> register(@Valid @RequestBody RegisterRequestDTO dto) {
        UserResponseDTO response = authService.register(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginRequestDTO dto, HttpSession session) {
        AuthResponseDTO response = authService.login(dto,session );
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
