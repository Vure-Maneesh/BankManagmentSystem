package com.BankManagmentSystem.service;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.BankManagmentSystem.dtos.Auth.AssignManagerDTO;
import com.BankManagmentSystem.dtos.Auth.RegistrationResponseDTO;
import com.BankManagmentSystem.dtos.bank.*;
import com.BankManagmentSystem.dtos.branch.*;
import com.BankManagmentSystem.dtos.manager.ManagerApprovalResponseDTO;
import com.BankManagmentSystem.dtos.manager.ManagerTransferRequestDTO;
import com.BankManagmentSystem.dtos.manager.ManagerTransferResponseDTO;
import com.BankManagmentSystem.exceptions.*;
import com.BankManagmentSystem.interfaces.AdminService;
import com.BankManagmentSystem.interfaces.EmailService;
import com.BankManagmentSystem.model.*;
import com.BankManagmentSystem.model.enums.KycStatus;
import com.BankManagmentSystem.model.enums.Role;
import com.BankManagmentSystem.repository.*;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class AdminServiceImpl implements AdminService {

    @Autowired
    private BankRepository bankRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private BranchRepository branchRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ModelMapper mapper;

    @Autowired
    private EmailService emailService;

    /* ================= CREATE BANK ================= */

    @Override
    public BankResponseDTO createBank(BankRequestDTO dto)
            throws BankAlreadyExists {

        if (bankRepository.findFirstByOrderByBankIdAsc().isPresent()) {
            throw new BankAlreadyExists("Bank already exists");
        }

        Bank bank = new Bank();
        bank.setBankName(dto.getName());
        bank.setHeadOffice(dto.getAddress());
        bank.setIfscCode(dto.getIfscCode());

        Bank savedBank = bankRepository.save(bank);

        return mapper.map(savedBank, BankResponseDTO.class);
    }

    /* ================= GET BANK ================= */

    @Override
    public List<BankResponseDTO> getBanks() {

        List<Bank> banks = bankRepository.findAll();

        return banks.stream().map(bank -> {

            BankResponseDTO dto = new BankResponseDTO();

            dto.setBankId(bank.getBankId());
            dto.setBankName(bank.getBankName());
            dto.setIfscCode(bank.getIfscCode());
            dto.setHeadOffice(bank.getHeadOffice());
            dto.setCreatedAt(bank.getCreatedAt().toString());

            return dto;

        }).toList();
    }

    /* ================= CREATE BRANCH ================= */

    @Override
    public BranchResponseDTO createBranch(BranchRequestDTO dto)
            throws BankNotFoundException, BranchAlreadyExists {

        Bank bank = bankRepository.findById(dto.getBankId())
                .orElseThrow(() -> new BankNotFoundException("Bank not found"));

        if (branchRepository.existsByNameAndBank(dto.getName(), bank)) {
            throw new BranchAlreadyExists("Branch already exists");
        }

        Branch branch = new Branch();
        branch.setName(dto.getName());
        branch.setCity(dto.getCity());
        branch.setAddress(dto.getAddress());
        branch.setBank(bank);

        Branch savedBranch = branchRepository.save(branch);

        BranchResponseDTO response = mapper.map(savedBranch, BranchResponseDTO.class);
        response.setBankName(bank.getBankName());

        return response;
    }

    /* ================= GET ALL BRANCHES ================= */

    @Override
    public List<BranchResponseDTO> getAllBranches()
            throws BankNotFoundException {

        Bank bank = bankRepository.findFirstByOrderByBankIdAsc()
                .orElseThrow(() -> new BankNotFoundException("Bank not found"));

        return branchRepository.findByBank(bank)
                .stream()
                .map(branch -> {

                    BranchResponseDTO dto = mapper.map(branch, BranchResponseDTO.class);

                    // 🔥 MUST ADD THIS LINE
                    Long count = accountRepository.countByBranch_Id(branch.getId());
                    dto.setTotalAccounts(count);

                    return dto;
                })
                .toList();
    }

    /* ================= APPROVE MANAGER ================= */

    @Override
    public ManagerApprovalResponseDTO approveManager(Long managerId)
            throws ManagerNotFound {

        User manager = userRepository.findById(managerId)
                .orElseThrow(() -> new ManagerNotFound("Manager not found"));

        if (manager.getRole() != Role.MANAGER) {
            throw new NotAllowedException("User is not a branch manager");
        }

        if (manager.getStatus() == KycStatus.APPROVED) {
            throw new NotAllowedException("Manager already approved");
        }

        // ✅ ONLY APPROVE (NO BRANCH)
        manager.setStatus(KycStatus.APPROVED);

        userRepository.save(manager);

        emailService.sendApprovalEmail(manager);

        return new ManagerApprovalResponseDTO(
                manager.getId(),
                manager.getName(),
                manager.getStatus(),
                "Manager approved. Awaiting branch assignment");
    }
    /* ================= TRANSFER MANAGER ================= */

    @Override
    public ManagerTransferResponseDTO transferManager(
            ManagerTransferRequestDTO requestDTO)
            throws ManagerNotFound, BranchNotFound {

        // ✅ VALIDATIONS
        if (requestDTO.getManagerId() == null) {
            throw new IllegalArgumentException("Manager ID must not be null");
        }

        if (requestDTO.getTargetBranchId() == null) {
            throw new IllegalArgumentException("Target Branch ID must not be null");
        }

        // ✅ GET MANAGER
        User manager = userRepository.findById(requestDTO.getManagerId())
                .orElseThrow(() -> new ManagerNotFound("Manager not found"));

        if (manager.getRole() != Role.MANAGER) {
            throw new NotAllowedException("User is not a manager");
        }

        Branch oldBranch = manager.getBranch();

        // ✅ GET TARGET BRANCH
        Branch targetBranch = branchRepository.findById(requestDTO.getTargetBranchId())
                .orElseThrow(() -> new BranchNotFound("Target branch not found"));

        // ✅ PREVENT SAME BRANCH TRANSFER (BEST PRACTICE)
        if (oldBranch != null && oldBranch.getId().equals(targetBranch.getId())) {
            throw new NotAllowedException("Manager is already in this branch");
        }

        // ✅ CHECK EXISTING MANAGER
        if (userRepository.existsByBranchAndRole(targetBranch, Role.MANAGER)) {
            throw new NotAllowedException("Target branch already has a manager");
        }

        // ✅ TRANSFER
        manager.setBranch(targetBranch);
        userRepository.save(manager);

        System.out.println("ManagerId: " + requestDTO.getManagerId());
        System.out.println("TargetBranchId: " + requestDTO.getTargetBranchId());

        return new ManagerTransferResponseDTO(
                manager.getId(),
                manager.getName(),
                oldBranch != null ? oldBranch.getId() : null,
                targetBranch.getId(),
                "Manager transferred successfully");
    }

    /* ================= GET ALL MANAGERS ================= */

    @Override
    public List<RegistrationResponseDTO> getAllManagers() {

        List<User> managers = userRepository.findByRole(Role.MANAGER);

        return managers.stream()
                .map(this::mapToDTO)
                .toList();
    }

    /* ===================List Of Pending Managers================ */

    public List<RegistrationResponseDTO> getAllPendingManagers() {

        List<User> managers = userRepository
                .findByRoleAndStatus(Role.MANAGER, KycStatus.PENDING);

        return managers.stream()
                .map(this::mapToDTO)
                .toList();
    }

    public RegistrationResponseDTO assignManagerToBranch(AssignManagerDTO dto)
            throws ManagerNotFound, BranchNotFound {

        User manager = userRepository.findById(dto.getManagerId())
                .orElseThrow(() -> new ManagerNotFound("Manager not found"));

        Branch branch = branchRepository.findById(dto.getBranchId())
                .orElseThrow(() -> new BranchNotFound("Branch not found"));

        // ✅ ROLE CHECK
        if (manager.getRole() != Role.MANAGER) {
            throw new NotAllowedException("User is not a manager");
        }

        // ✅ MUST BE APPROVED FIRST
        if (manager.getStatus() != KycStatus.APPROVED) {
            throw new NotAllowedException("Manager must be approved first");
        }

        // ✅ CHECK IF BRANCH ALREADY HAS MANAGER
        if (branch.getManager() != null) {
            throw new NotAllowedException("Branch already has a manager");
        }

        // ✅ REMOVE FROM OLD BRANCH (IMPORTANT FIX)
        if (manager.getBranch() != null) {
            Branch oldBranch = manager.getBranch();
            oldBranch.setManager(null);
        }

        // ✅ ASSIGN NEW
        manager.setBranch(branch);
        branch.setManager(manager);

        userRepository.save(manager);
        branchRepository.save(branch);

        return mapToDTO(manager);
    }

    /* ================= ENTITY → DTO MAPPING ================= */

    private RegistrationResponseDTO mapToDTO(User user) {

        RegistrationResponseDTO dto = new RegistrationResponseDTO();

        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        dto.setPhone(user.getPhone());

        dto.setExperience(user.getExperience());
        dto.setQualification(user.getQualification());
        dto.setAddress(user.getAddress());

        dto.setRole(user.getRole());
        dto.setStatus(user.getStatus());

        // 🔥 NEW FIELD (JOINED DATE)
        dto.setCreatedAt(
                user.getCreatedAt() != null
                        ? user.getCreatedAt()
                        : null);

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

}