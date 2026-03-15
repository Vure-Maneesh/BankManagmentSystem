package com.BankManagmentSystem.service;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.BankManagmentSystem.dtos.account.AccountRequestDTO;
import com.BankManagmentSystem.dtos.account.AccountResponseDTO;
import com.BankManagmentSystem.dtos.branch.CustomerAccountSummaryDTO;
import com.BankManagmentSystem.exceptions.AccountException;
import com.BankManagmentSystem.exceptions.BranchNotFound;
import com.BankManagmentSystem.exceptions.CustomerNotFound;
import com.BankManagmentSystem.exceptions.NotAllowedException;
import com.BankManagmentSystem.interfaces.CustomerService;
import com.BankManagmentSystem.model.*;
import com.BankManagmentSystem.repository.*;

import jakarta.transaction.Transactional;

@Service
public class CustomerServiceImpl implements CustomerService {

    @Autowired
    private BranchRepository branchRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ModelMapper mapper;

    /* ================= OPEN ACCOUNT ================= */
    @Override
    @Transactional
    public AccountResponseDTO openAccount(AccountRequestDTO dto) {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new CustomerNotFound("Customer not found"));

        if (user.getRole() != Role.CUSTOMER) {
            throw new NotAllowedException("Only customers can request accounts");
        }

        if (user.getStatus() != KycStatus.APPROVED) {
            throw new NotAllowedException("Complete KYC before requesting an account");
        }

        if (accountRepository.existsByCustomerAndAccountTypeAndStatus(
                user, dto.getAccountType(), AccountStatus.ACTIVE)) {

            throw new AccountException(
                    "You already have an ACTIVE " + dto.getAccountType() + " account");
        }

        if (accountRepository.existsByCustomerAndAccountTypeAndStatus(
                user, dto.getAccountType(), AccountStatus.PENDING)) {

            throw new AccountException(
                    "You already have a PENDING request for this account type");
        }

        Branch branch = branchRepository.findById(dto.getBranchId())
                .orElseThrow(() -> new BranchNotFound("Branch not found"));

        if (user.getBranch() == null) {
            user.setBranch(branch);
            userRepository.save(user);
        } else if (!user.getBranch().getId().equals(dto.getBranchId())) {
            throw new NotAllowedException("You cannot change your branch once it is assigned");
        }

        Account account = new Account();

        account.setCustomer(user);
        account.setBranch(branch);
        account.setAccountType(dto.getAccountType());
        account.setBalance(dto.getInitialDeposit() != null ? dto.getInitialDeposit() : 0.0);
        account.setStatus(AccountStatus.PENDING);

        Account savedAccount = accountRepository.save(account);

        AccountResponseDTO response = mapper.map(savedAccount, AccountResponseDTO.class);

        response.setCustomerId(user.getId());
        response.setBranchId(branch.getId());
        response.setBranchName(branch.getName());

        return response;
    }
    /* ================= GET CUSTOMER ACCOUNT ================= */

    @Override
    public CustomerAccountSummaryDTO getMyAccount() {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new CustomerNotFound("Customer not found"));

        Account account = accountRepository
                .findTopByCustomerOrderByIdDesc(user)
                .orElse(null);

        if (account == null) {
            return null;
        }

        CustomerAccountSummaryDTO response = new CustomerAccountSummaryDTO();

        response.setName(user.getName());
        response.setEmail(user.getEmail());

        if (user.getBranch() != null) {
            response.setBranchName(user.getBranch().getName());
        }

        response.setAccountNumber(account.getAccountNumber());
        response.setAccountType(account.getAccountType());
        response.setBalance(account.getBalance());
        response.setStatus(account.getStatus());

        return response;
    }
}