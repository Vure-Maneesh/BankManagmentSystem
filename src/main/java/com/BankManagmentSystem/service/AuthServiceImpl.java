package com.BankManagmentSystem.service;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import com.BankManagmentSystem.dtos.Auth.ChangePasswordRequest;
import com.BankManagmentSystem.dtos.Auth.RegisterAdminRequest;
import com.BankManagmentSystem.dtos.Auth.RegisterCustomerRequest;
import com.BankManagmentSystem.dtos.Auth.RegisterManagerRequest;
import com.BankManagmentSystem.dtos.Auth.RegistrationResponseDTO;
import com.BankManagmentSystem.exceptions.AdminAlreadyExists;
import com.BankManagmentSystem.exceptions.CustomerNotFound;
import com.BankManagmentSystem.exceptions.EmailAlreadyExists;
import com.BankManagmentSystem.exceptions.IncorrectPasswordException;
import com.BankManagmentSystem.exceptions.MobileNumberAlreadyExists;
import com.BankManagmentSystem.exceptions.UserNotFoundException;
import com.BankManagmentSystem.interfaces.AuthService;
import com.BankManagmentSystem.interfaces.EmailService;
import com.BankManagmentSystem.model.Branch;
import com.BankManagmentSystem.model.User;
import com.BankManagmentSystem.model.enums.KycStatus;
import com.BankManagmentSystem.model.enums.Role;
import com.BankManagmentSystem.repository.BranchRepository;
import com.BankManagmentSystem.repository.UserRepository;

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BranchRepository branchRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EmailService emailService;

    private User getCurrentUser() {

        Authentication authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        String email = authentication.getName(); // 🔥 username = email

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // ================= VALIDATIONS =================

    private void validateEmailAndMobile(String email, String mobile)
            throws EmailAlreadyExists, MobileNumberAlreadyExists {

        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExists("Email already registered");
        }

        if (userRepository.existsByPhone(mobile)) {
            throw new MobileNumberAlreadyExists("Mobile number already registered");
        }
    }

    private void validatePasswordMatch(String password, String confirmPassword)
            throws IncorrectPasswordException {

        if (!password.equals(confirmPassword)) {
            throw new IncorrectPasswordException("Passwords do not match");
        }
    }

    // ================= CUSTOMER REGISTRATION =================

    @Override
    public RegistrationResponseDTO registerCustomer(RegisterCustomerRequest dto)
            throws EmailAlreadyExists, MobileNumberAlreadyExists,
            IncorrectPasswordException {

        validateEmailAndMobile(dto.getEmail(), dto.getPhone());

        User customer = new User();

        customer.setName(dto.getName());

        customer.setEmail(dto.getEmail());
        customer.setPhone(dto.getPhone());
        customer.setPassword(passwordEncoder.encode(dto.getPassword()));
        customer.setAadharNumber(dto.getAadharNumber());
        customer.setAddress(dto.getAddress());
        customer.setDateOfBirth(dto.getDateOfBirth());
        customer.setPanNumber(dto.getPanNumber());
        customer.setRole(Role.CUSTOMER);
        customer.setStatus(KycStatus.APPROVED);

        userRepository.save(customer);

        return mapToDTO(customer, "Customer registered successfully");
    }

    // ================= ADMIN REGISTRATION =================

    @Override
    public RegistrationResponseDTO registerAdmin(RegisterAdminRequest dto)
            throws AdminAlreadyExists, EmailAlreadyExists,
            MobileNumberAlreadyExists, IncorrectPasswordException {

        if (userRepository.existsByRole(Role.ADMIN)) {
            throw new AdminAlreadyExists("Admin already exists");
        }

        validateEmailAndMobile(dto.getEmail(), dto.getPhone());

        User admin = new User();

        admin.setName(dto.getName());

        admin.setEmail(dto.getEmail());
        admin.setPhone(dto.getPhone());
        admin.setPassword(passwordEncoder.encode(dto.getPassword()));
        admin.setRole(Role.ADMIN);
        admin.setStatus(KycStatus.APPROVED);

        userRepository.save(admin);

        return mapToDTO(admin, "Admin registered successfully");
    }

    // ================= MANAGER REGISTRATION =================

    @Override
    public RegistrationResponseDTO registerManager(RegisterManagerRequest dto)
            throws EmailAlreadyExists, MobileNumberAlreadyExists, IncorrectPasswordException {

        validateEmailAndMobile(dto.getEmail(), dto.getPhone());

        User manager = new User();

        manager.setName(dto.getName());
        manager.setEmail(dto.getEmail());
        manager.setPhone(dto.getPhone());
        manager.setPassword(passwordEncoder.encode(dto.getPassword()));

        manager.setRole(Role.MANAGER);
        manager.setStatus(KycStatus.PENDING);

        // ✅ NO BRANCH ASSIGNMENT HERE

        manager.setExperience(dto.getExperience());
        manager.setQualification(dto.getQualification());

        manager.setAadharNumber(dto.getAadharNumber());
        manager.setPanNumber(dto.getPanNumber());
        manager.setAddress(dto.getAddress());
        manager.setDateOfBirth(dto.getDateOfBirth());

        userRepository.save(manager);

        emailService.sendPendingApprovalEmail(manager);

        return mapToDTO(manager,
                "Manager registered successfully. Awaiting admin approval");
    }

    // ================= FETCH USER BY EMAIL =================

    @Override
    public RegistrationResponseDTO getByEmail(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        return mapToDTO(user, null);
    }

    // ================= FETCH ALL USERS =================

    @Override
    public List<RegistrationResponseDTO> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(user -> mapToDTO(user, null))
                .toList();
    }

    // ================= DTO MAPPING =================

    private RegistrationResponseDTO mapToDTO(User user, String message) {

        RegistrationResponseDTO dto = new RegistrationResponseDTO();

        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        dto.setPhone(user.getPhone());
        dto.setAadharNumber(user.getAadharNumber());
        dto.setPanNumber(user.getPanNumber());
        dto.setDateOfBirth(user.getDateOfBirth());

        // 🔥 FIX: Ensure values are properly mapped
        dto.setExperience(user.getExperience() != null ? user.getExperience() : 0);
        dto.setQualification(
                user.getQualification() != null ? user.getQualification() : "N/A");

        dto.setRole(user.getRole());
        dto.setStatus(user.getStatus());

        if (user.getBranch() != null) {

            dto.setBranchId(user.getBranch().getId());
            dto.setBranchName(user.getBranch().getName());

            if (user.getBranch().getBank() != null) {
                dto.setBankId(user.getBranch().getBank().getBankId());
                dto.setBankName(user.getBranch().getBank().getBankName());
            }
        }

        return dto;
    }

    @Override
    public Map<String, String> changePassword(ChangePasswordRequest request) {

        Authentication authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("User not authenticated");
        }

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String email = userDetails.getUsername();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));

        if (request.getCurrentPassword() == null || request.getNewPassword() == null) {
            throw new RuntimeException("Password fields cannot be null");
        }

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new RuntimeException("Current password is incorrect");
        }

        if (passwordEncoder.matches(request.getNewPassword(), user.getPassword())) {
            throw new RuntimeException("New password cannot be same as old password");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        return Map.of("message", "Password changed successfully"); // ✅ FIX
    }
}