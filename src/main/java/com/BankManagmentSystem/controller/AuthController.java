package com.BankManagmentSystem.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.web.bind.annotation.*;

import com.BankManagmentSystem.configurations.JwtService;
import com.BankManagmentSystem.dtos.Auth.ChangePasswordRequest;
import com.BankManagmentSystem.dtos.Auth.LoginRequest;
import com.BankManagmentSystem.dtos.Auth.LoginResponseDTO;
import com.BankManagmentSystem.dtos.Auth.RegisterAdminRequest;
import com.BankManagmentSystem.dtos.Auth.RegisterCustomerRequest;
import com.BankManagmentSystem.dtos.Auth.RegisterManagerRequest;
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
                        @Valid @RequestBody RegisterAdminRequest requestDTO)
                        throws AdminAlreadyExists, EmailAlreadyExists,
                        MobileNumberAlreadyExists, IncorrectPasswordException {
                System.err.println(requestDTO);

                return ResponseEntity
                                .status(HttpStatus.CREATED)
                                .body(authService.registerAdmin(requestDTO));

        }

        /* ================= MANAGER REGISTER ================= */

        @PostMapping("/manager/register")
        public ResponseEntity<RegistrationResponseDTO> managerRegister(
                        @Valid @RequestBody RegisterManagerRequest managerRegister)
                        throws EmailAlreadyExists, MobileNumberAlreadyExists,
                        IncorrectPasswordException {

                return ResponseEntity
                                .status(HttpStatus.CREATED)
                                .body(authService.registerManager(managerRegister));
        }

        /* ================= CUSTOMER REGISTER ================= */

        @PostMapping("/customer/register")
        public ResponseEntity<RegistrationResponseDTO> customerRegister(
                        @Valid @RequestBody RegisterCustomerRequest dto)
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
                                ? user.getBranch().getId()
                                : null;

                LoginResponseDTO response = new LoginResponseDTO(
                                token,
                                user.getRole().toString(),
                                user.getEmail(),
                                user.getName(),
                                user.getId());

                return ResponseEntity.ok(response);
        }

        /* ================= LOGOUT ================= */

        @PostMapping("/logout")
        public ResponseEntity<?> logout() {

                return ResponseEntity.ok(
                                java.util.Map.of(
                                                "message", "Logout successful"));
        }

        @PutMapping("changePassword")
        public ResponseEntity<?> changePassword(@RequestBody ChangePasswordRequest request) {
                return ResponseEntity.ok(authService.changePassword(request));
        }
}