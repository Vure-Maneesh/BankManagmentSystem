package com.BankManagmentSystem.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.BankManagmentSystem.dtos.profile.ProfileResponseDTO;
import com.BankManagmentSystem.model.User;
import com.BankManagmentSystem.repository.AccountRepository;
import com.BankManagmentSystem.repository.BranchRepository;
import com.BankManagmentSystem.repository.TransactionRepository;
import com.BankManagmentSystem.repository.UserRepository;

import jakarta.transaction.Transactional;

@Service
public class commonProfileService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BranchRepository branchRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    // ✅ ADD THIS METHOD
    private User getCurrentUser() {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public ProfileResponseDTO getProfile() {
        User user = getCurrentUser();

        ProfileResponseDTO dto = new ProfileResponseDTO();

        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        dto.setPhone(user.getPhone());
        dto.setRole(user.getRole().name());
        dto.setStatus(user.getStatus().name());

        dto.setCreatedAt(
                user.getCreatedAt() != null
                        ? user.getCreatedAt().toString()
                        : null);

        dto.setAddress(user.getAddress());
        dto.setDateOfBirth(
                user.getDateOfBirth() != null
                        ? user.getDateOfBirth().toString()
                        : null);
        dto.setAadharNumber(user.getAadharNumber());
        dto.setPanNumber(user.getPanNumber());

        dto.setQualification(user.getQualification());
        dto.setExperience(user.getExperience());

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

    @Transactional
    public ProfileResponseDTO updateProfile(ProfileResponseDTO request) {

        User user = getCurrentUser();

        user.setName(request.getName());
        user.setPhone(request.getPhone());
        user.setAddress(request.getAddress());

        user.setQualification(request.getQualification());
        user.setExperience(request.getExperience());

        userRepository.save(user);

        return getProfile();
    }
}