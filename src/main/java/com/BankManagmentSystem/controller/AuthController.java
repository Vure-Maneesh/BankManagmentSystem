package com.BankManagmentSystem.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.web.bind.annotation.*;

import com.BankManagmentSystem.configurations.JwtService;
import com.BankManagmentSystem.dtos.Auth.LoginRequest;
import com.BankManagmentSystem.dtos.Auth.LoginResponseDTO;
import com.BankManagmentSystem.dtos.Auth.ManagerRegister;
import com.BankManagmentSystem.dtos.Auth.RegisterRequestDTO;
import com.BankManagmentSystem.dtos.Auth.RegistrationResponseDTO;
import com.BankManagmentSystem.exceptions.*;
import com.BankManagmentSystem.interfaces.AuthService;
import com.BankManagmentSystem.model.User;
import com.BankManagmentSystem.repository.UserRepository;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@CrossOrigin(origins = "http://localhost:4200/")
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

        private final AuthService authService;
        private final AuthenticationManager authenticationManager;
        private final JwtService jwtService;
        private final UserRepository userRepository;

        /* ================= ADMIN REGISTER ================= */

        @PostMapping("/admin/register")
        public ResponseEntity<RegistrationResponseDTO> adminRegister(
                        @Valid @RequestBody RegisterRequestDTO requestDTO)
                        throws AdminAlreadyExists, EmailAlreadyExists,
                        MobileNumberAlreadyExists, IncorrectPasswordException {

                return ResponseEntity
                                .status(HttpStatus.CREATED)
                                .body(authService.registerAdmin(requestDTO));
        }

        /* ================= MANAGER REGISTER ================= */

        @PostMapping("/manager/register")
        public ResponseEntity<RegistrationResponseDTO> managerRegister(
                        @Valid @RequestBody ManagerRegister managerRegister)
                        throws EmailAlreadyExists, MobileNumberAlreadyExists,
                        IncorrectPasswordException {

                return ResponseEntity
                                .status(HttpStatus.CREATED)
                                .body(authService.registerManager(managerRegister));
        }

        /* ================= CUSTOMER REGISTER ================= */

        @PostMapping("/customer/register")
        public ResponseEntity<RegistrationResponseDTO> customerRegister(
                        @Valid @RequestBody RegisterRequestDTO dto)
                        throws EmailAlreadyExists, MobileNumberAlreadyExists,
                        IncorrectPasswordException {

                return ResponseEntity
                                .status(HttpStatus.CREATED)
                                .body(authService.registerCustomer(dto));
        }

        /* ================= LOGIN ================= */

        @PostMapping("/login")
        public ResponseEntity<LoginResponseDTO> login(
                        @Valid @RequestBody LoginRequest request)
                        throws InvalidCredentialsException {

                try {

                        authenticationManager.authenticate(
                                        new UsernamePasswordAuthenticationToken(
                                                        request.getEmail(),
                                                        request.getPassword()));

                } catch (BadCredentialsException e) {

                        throw new InvalidCredentialsException(
                                        "Invalid email or password. Please try again.");
                }

                User user = userRepository.findByEmail(request.getEmail())
                                .orElseThrow(() -> new InvalidCredentialsException(
                                                "Invalid email or password. Please try again."));

                String token = jwtService.generateToken(user);

                Long branchId = user.getBranch() != null
                                ? user.getBranch().getBranchId()
                                : null;

                LoginResponseDTO response = new LoginResponseDTO(
                                token,
                                user.getUserId(),
                                user.getRole(),
                                user.getName(),
                                branchId);

                return ResponseEntity.ok(response);
        }

        /* ================= LOGOUT ================= */

        @PostMapping("/logout")
        public ResponseEntity<?> logout() {

                return ResponseEntity.ok(
                                java.util.Map.of(
                                                "message", "Logout successful"));
        }
}