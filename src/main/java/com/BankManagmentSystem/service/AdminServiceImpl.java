package com.BankManagmentSystem.service;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
import com.BankManagmentSystem.repository.*;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class AdminServiceImpl implements AdminService {

    @Autowired
    private BankRepository bankRepository;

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

        if (bankRepository.findTopByOrderByBankIdAsc().isPresent()) {
            throw new BankAlreadyExists("Bank already exists");
        }

        Bank bank = new Bank();
        bank.setName(dto.getBankName());
        bank.setHeadOffice(dto.getHeadOffice());
        bank.setIfscCode(dto.getIfscCode());

        Bank savedBank = bankRepository.save(bank);

        return mapper.map(savedBank, BankResponseDTO.class);
    }

    /* ================= GET BANK ================= */

    @Override
    public BankResponseDTO getBank() {

        Bank bank = bankRepository.findTopByOrderByBankIdAsc()
                .orElseThrow(() -> new BankNotFoundException("Bank not configured yet"));

        return mapper.map(bank, BankResponseDTO.class);
    }

    /* ================= CREATE BRANCH ================= */

    @Override
    public BranchResponseDTO createBranch(BranchRequestDTO dto)
            throws BankNotFoundException, BranchAlreadyExists {

        Bank bank = bankRepository.findTopByOrderByBankIdAsc()
                .orElseThrow(() -> new BankNotFoundException("Bank not created yet"));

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
        response.setBankName(bank.getName());

        return response;
    }

    /* ================= GET ALL BRANCHES ================= */

    @Override
    public List<BranchResponseDTO> getAllBranches()
            throws BankNotFoundException {

        Bank bank = bankRepository.findTopByOrderByBankIdAsc()
                .orElseThrow(() -> new BankNotFoundException("Bank not found"));

        return branchRepository.findByBank(bank)
                .stream()
                .map(branch -> mapper.map(branch, BranchResponseDTO.class))
                .toList();
    }

    /* ================= APPROVE MANAGER ================= */

    @Override
    public ManagerApprovalResponseDTO approveManager(Long managerId)
            throws ManagerNotFound {

        User manager = userRepository.findById(managerId)
                .orElseThrow(() -> new ManagerNotFound("Manager not found"));

        if (manager.getRole() != Role.BRANCH_MANAGER) {
            throw new NotAllowedException("User is not a branch manager");
        }

        if (manager.getStatus() == KycStatus.APPROVED) {
            throw new NotAllowedException("Manager already approved");
        }

        manager.setStatus(KycStatus.APPROVED);

        userRepository.save(manager);

        emailService.sendApprovalEmail(manager);

        return new ManagerApprovalResponseDTO(
                manager.getUserId(),
                manager.getName(),
                manager.getStatus(),
                "Manager approved successfully");
    }

    /* ================= TRANSFER MANAGER ================= */

    @Override
    public ManagerTransferResponseDTO transferManager(
            ManagerTransferRequestDTO requestDTO)
            throws ManagerNotFound, BranchNotFound {

        User manager = userRepository.findById(requestDTO.getManagerId())
                .orElseThrow(() -> new ManagerNotFound("Manager not found"));

        if (manager.getRole() != Role.BRANCH_MANAGER) {
            throw new NotAllowedException("User is not a manager");
        }

        Branch oldBranch = manager.getBranch();

        Branch targetBranch = branchRepository.findById(requestDTO.getTargetBranchId())
                .orElseThrow(() -> new BranchNotFound("Target branch not found"));

        if (userRepository.existsByBranchAndRole(targetBranch, Role.BRANCH_MANAGER)) {
            throw new NotAllowedException("Target branch already has a manager");
        }

        manager.setBranch(targetBranch);

        userRepository.save(manager);

        return new ManagerTransferResponseDTO(
                manager.getUserId(),
                manager.getName(),
                oldBranch != null ? oldBranch.getBranchId() : null,
                targetBranch.getBranchId(),
                "Manager transferred successfully");
    }

    /* ================= GET ALL MANAGERS ================= */

    @Override
    public List<RegistrationResponseDTO> getAllManagers() {

        List<User> managers = userRepository.findByRole(Role.BRANCH_MANAGER);

        return managers.stream()
                .map(this::mapToDTO)
                .toList();
    }

    /* ================= ENTITY → DTO MAPPING ================= */

    private RegistrationResponseDTO mapToDTO(User user) {

        RegistrationResponseDTO dto = new RegistrationResponseDTO();

        dto.setUserId(user.getUserId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        dto.setMobile(user.getMobile());
        dto.setRole(user.getRole());
        dto.setStatus(user.getStatus());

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