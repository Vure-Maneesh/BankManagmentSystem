package com.BankManagmentSystem.service;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.BankManagmentSystem.dtos.account.AccountApprovalResponseDTO;
import com.BankManagmentSystem.dtos.account.AccountResponseDTO;
import com.BankManagmentSystem.dtos.dashboard.managerDashboard.ManagerDashboardResponseDTO;
import com.BankManagmentSystem.exceptions.AccountException;
import com.BankManagmentSystem.exceptions.NotAllowedException;
import com.BankManagmentSystem.exceptions.UserNotFoundException;
import com.BankManagmentSystem.interfaces.EmailService;
import com.BankManagmentSystem.interfaces.ManagerService;
import com.BankManagmentSystem.model.Account;
import com.BankManagmentSystem.model.User;
import com.BankManagmentSystem.model.enums.AccountStatus;
import com.BankManagmentSystem.repository.AccountRepository;
import com.BankManagmentSystem.repository.UserRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ManagerServiceImpl implements ManagerService {

    private final AccountRepository accountRepository;
    private final ManagerDashboardServiceImpl managerDashboardService;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final ModelMapper mapper;

    // ✅ DASHBOARD (FIXED)
    @Override
    public ManagerDashboardResponseDTO getFullDashboard() {
        User manager = getLoggedInUser();
        return managerDashboardService.getFullDashboard(manager);
    }

    /* ================= APPROVE ACCOUNT ================= */

    @Override
    @Transactional
    public AccountApprovalResponseDTO approveAccount(Long accountId) {

        User manager = getLoggedInUser();

        if (manager.getBranch() == null) {
            throw new NotAllowedException("Manager is not assigned to any branch");
        }

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountException("Account not found"));

        if (account.getStatus() != AccountStatus.PENDING) {
            throw new AccountException("Only PENDING accounts can be approved");
        }

        if (!manager.getBranch().getId().equals(account.getBranch().getId())) {
            throw new NotAllowedException("You can approve only accounts from your branch");
        }

        String accountNumber = generateAccountNumber();

        account.setAccountNumber(accountNumber);
        account.setStatus(AccountStatus.ACTIVE);

        accountRepository.save(account);

        emailService.sendAccountCreatedEmail(
                account.getCustomer().getEmail(),
                accountNumber);

        AccountApprovalResponseDTO response = new AccountApprovalResponseDTO();
        response.setMessage("Account approved successfully");
        response.setAccountNumber(Long.parseLong(accountNumber));
        response.setCustomerEmail(account.getCustomer().getEmail());

        return response;
    }

    /* ================= REJECT ACCOUNT ================= */

    @Override
    @Transactional
    public void rejectAccount(Long accountId) {

        User manager = getLoggedInUser();

        if (manager.getBranch() == null) {
            throw new NotAllowedException("Manager not assigned to any branch");
        }

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountException("Account not found"));

        if (account.getStatus() != AccountStatus.PENDING) {
            throw new AccountException("Only PENDING accounts can be rejected");
        }

        if (!manager.getBranch().getId().equals(account.getBranch().getId())) {
            throw new NotAllowedException("You can reject only accounts from your branch");
        }

        account.setStatus(AccountStatus.REJECTED);
        accountRepository.save(account);
    }

    /* ================= PENDING ACCOUNTS (FIXED) ================= */

    @Override
    public List<AccountResponseDTO> getallPendingAccounts() {

        User manager = getLoggedInUser();

        return accountRepository
                .findByBranch_IdAndStatus(
                        manager.getBranch().getId(),
                        AccountStatus.PENDING)
                .stream()
                .map(account -> mapper.map(account, AccountResponseDTO.class))
                .toList();
    }

    /* ================= ALL ACCOUNTS ================= */

    @Override
    public List<AccountResponseDTO> getAllAccountsByBranch() {

        User manager = getLoggedInUser();

        return accountRepository
                .findByBranch_Id(manager.getBranch().getId())
                .stream()
                .map(account -> mapper.map(account, AccountResponseDTO.class))
                .collect(Collectors.toList());
    }

    /* ================= HELPER ================= */

    private User getLoggedInUser() {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
    }

    private String generateAccountNumber() {

        for (int i = 0; i < 5; i++) {

            long number = 10000000000L +
                    (long) (Math.random() * 90000000000L);

            String accountNumber = String.valueOf(number);

            if (!accountRepository.existsByAccountNumber(accountNumber)) {
                return accountNumber;
            }
        }

        throw new AccountException("Unable to generate unique account number");
    }
}