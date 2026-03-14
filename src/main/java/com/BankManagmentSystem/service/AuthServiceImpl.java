package com.BankManagmentSystem.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.BankManagmentSystem.dtos.Auth.ManagerRegister;
import com.BankManagmentSystem.dtos.Auth.RegisterRequestDTO;
import com.BankManagmentSystem.dtos.Auth.RegistrationResponseDTO;
import com.BankManagmentSystem.exceptions.AdminAlreadyExists;
import com.BankManagmentSystem.exceptions.EmailAlreadyExists;
import com.BankManagmentSystem.exceptions.IncorrectPasswordException;
import com.BankManagmentSystem.exceptions.MobileNumberAlreadyExists;
import com.BankManagmentSystem.exceptions.UserNotFoundException;
import com.BankManagmentSystem.interfaces.AuthService;
import com.BankManagmentSystem.interfaces.EmailService;
import com.BankManagmentSystem.model.Branch;
import com.BankManagmentSystem.model.KycStatus;
import com.BankManagmentSystem.model.Role;
import com.BankManagmentSystem.model.User;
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

    // ================= VALIDATIONS =================

    private void validateEmailAndMobile(String email, String mobile)
            throws EmailAlreadyExists, MobileNumberAlreadyExists {

        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExists("Email already registered");
        }

        if (userRepository.existsByMobile(mobile)) {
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
    public RegistrationResponseDTO registerCustomer(RegisterRequestDTO dto)
            throws EmailAlreadyExists, MobileNumberAlreadyExists,
            IncorrectPasswordException {

        validatePasswordMatch(dto.getPassword(), dto.getConfirmPassword());
        validateEmailAndMobile(dto.getEmail(), dto.getMobile());

        User customer = new User();

        customer.setName(dto.getName());
        customer.setDob(dto.getDob());
        customer.setEmail(dto.getEmail());
        customer.setMobile(dto.getMobile());
        customer.setPassword(passwordEncoder.encode(dto.getPassword()));
        customer.setRole(Role.CUSTOMER);
        customer.setStatus(KycStatus.APPROVED);

        userRepository.save(customer);

        return mapToDTO(customer, "Customer registered successfully");
    }

    // ================= ADMIN REGISTRATION =================

    @Override
    public RegistrationResponseDTO registerAdmin(RegisterRequestDTO dto)
            throws AdminAlreadyExists, EmailAlreadyExists,
            MobileNumberAlreadyExists, IncorrectPasswordException {

        validatePasswordMatch(dto.getPassword(), dto.getConfirmPassword());

        if (userRepository.existsByRole(Role.ADMIN)) {
            throw new AdminAlreadyExists("Admin already exists");
        }

        validateEmailAndMobile(dto.getEmail(), dto.getMobile());

        User admin = new User();

        admin.setName(dto.getName());
        admin.setDob(dto.getDob());
        admin.setEmail(dto.getEmail());
        admin.setMobile(dto.getMobile());
        admin.setPassword(passwordEncoder.encode(dto.getPassword()));
        admin.setRole(Role.ADMIN);
        admin.setStatus(KycStatus.APPROVED);

        userRepository.save(admin);

        return mapToDTO(admin, "Admin registered successfully");
    }

    // ================= MANAGER REGISTRATION =================

    @Override
    public RegistrationResponseDTO registerManager(ManagerRegister dto)
            throws EmailAlreadyExists, MobileNumberAlreadyExists,
            IncorrectPasswordException {

        validatePasswordMatch(dto.getPassword(), dto.getConfirmPassword());
        validateEmailAndMobile(dto.getEmail(), dto.getMobile());

        Branch branch = branchRepository.findById(dto.getBranchId())
                .orElseThrow(() -> new RuntimeException("Branch not found"));

        // Ensure branch does not already have a manager
        if (branch.getManager() != null) {
            throw new RuntimeException("Branch already has a manager");
        }

        User manager = new User();

        manager.setName(dto.getName());
        manager.setDob(dto.getDob());
        manager.setEmail(dto.getEmail());
        manager.setMobile(dto.getMobile());
        manager.setPassword(passwordEncoder.encode(dto.getPassword()));
        manager.setRole(Role.BRANCH_MANAGER);
        manager.setStatus(KycStatus.PENDING);
        manager.setBranch(branch);

        userRepository.save(manager);

        // Assign manager to branch
        branch.setManager(manager);
        branchRepository.save(branch);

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

        dto.setUserId(user.getUserId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        dto.setMobile(user.getMobile());
        dto.setRole(user.getRole());
        dto.setStatus(user.getStatus());
        dto.setMessage(message);

        if (user.getBranch() != null) {

            dto.setBranchId(user.getBranch().getBranchId());
            dto.setBranchName(user.getBranch().getName());

            if (user.getBranch().getBank() != null) {
                dto.setBankId(user.getBranch().getBank().getBankId());
                dto.setBankName(user.getBranch().getBank().getName());
            }
        }

        return dto;
    }
}