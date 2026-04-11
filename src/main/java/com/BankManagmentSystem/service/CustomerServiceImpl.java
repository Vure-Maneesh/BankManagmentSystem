package com.BankManagmentSystem.service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.BankManagmentSystem.dtos.BankAccountDTO;
import com.BankManagmentSystem.dtos.account.AccountRequestDTO;
import com.BankManagmentSystem.dtos.account.AccountResponseDTO;
import com.BankManagmentSystem.dtos.dashboard.customerDashboard.CustomerDashboardDTO;
import com.BankManagmentSystem.dtos.dashboard.customerDashboard.SpendingDTO;
import com.BankManagmentSystem.dtos.transaction.TransactionResponseDTO;
import com.BankManagmentSystem.dtos.transaction.TransferRequest;
import com.BankManagmentSystem.dtos.transaction.deposit.DepositRequestDTO;
import com.BankManagmentSystem.exceptions.AccountException;
import com.BankManagmentSystem.exceptions.BranchNotFound;
import com.BankManagmentSystem.exceptions.CustomerNotFound;
import com.BankManagmentSystem.exceptions.NotAllowedException;
import com.BankManagmentSystem.interfaces.CustomerService;
import com.BankManagmentSystem.model.*;
import com.BankManagmentSystem.model.enums.AccountStatus;
import com.BankManagmentSystem.model.enums.KycStatus;
import com.BankManagmentSystem.model.enums.PaymentStatus;
import com.BankManagmentSystem.model.enums.Role;
import com.BankManagmentSystem.model.enums.TransactionType;
import com.BankManagmentSystem.repository.*;

import org.springframework.security.core.Authentication;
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
        private TransactionRepository transactionRepository;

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

        /* ================= GET ALL CUSTOMER ACCOUNTS ================= */

        @Override
        public List<BankAccountDTO> getMyAccounts() {

                Authentication auth = SecurityContextHolder.getContext().getAuthentication();
                String email = auth.getName();

                User customer = userRepository.findByEmail(email)
                                .orElseThrow(() -> new CustomerNotFound("Customer not found"));

                // ✅ FIX: use ENTITY (Account), NOT DTO
                List<Account> accounts = accountRepository.findByCustomer(customer);

                // ✅ Convert ENTITY → DTO
                return accounts.stream()
                                .map(this::mapToDTO)
                                .collect(Collectors.toList());
        }

        /* ================= MAPPING METHOD ================= */

        private BankAccountDTO mapToDTO(Account account) {
                return BankAccountDTO.builder()
                                .id(account.getId())
                                .accountNumber(account.getAccountNumber())
                                .accountType(account.getAccountType().name())
                                .balance(account.getBalance())
                                .status(account.getStatus().name())
                                .customerId(account.getCustomer().getId())
                                .branchId(account.getBranch().getId())
                                .branchName(account.getBranch().getName())
                                .build();
        }

        @Override
        @Transactional
        public TransactionResponseDTO deposit(DepositRequestDTO request) {

                // ✅ Get logged-in user
                String email = SecurityContextHolder
                                .getContext()
                                .getAuthentication()
                                .getName();

                User user = userRepository.findByEmail(email)
                                .orElseThrow(() -> new CustomerNotFound("Customer not found"));

                // ✅ Find account
                Account account = accountRepository.findByAccountNumber(request.getAccountNumber())
                                .orElseThrow(() -> new AccountException("Account not found"));

                // ✅ Security check
                if (!account.getCustomer().getId().equals(user.getId())) {
                        throw new NotAllowedException("You can only deposit into your own account");
                }

                // ✅ Account status check
                if (account.getStatus() != AccountStatus.ACTIVE) {
                        throw new AccountException("Account is not ACTIVE");
                }

                // ✅ Validate amount
                if (request.getAmount() <= 0) {
                        throw new AccountException("Amount must be greater than zero");
                }

                // ✅ Update balance
                double updatedBalance = account.getBalance() + request.getAmount();
                account.setBalance(updatedBalance);

                accountRepository.save(account);

                // ✅ Save transaction
                Transaction txn = new Transaction();
                txn.setTransactionId(generateTransactionId());
                txn.setAccount(account);
                txn.setAmount(request.getAmount());
                txn.setType(TransactionType.DEPOSIT);
                txn.setDescription(request.getDescription());
                txn.setBalance(updatedBalance);

                // 🔥 FIX HERE
                txn.setStatus(PaymentStatus.SUCCESS);

                transactionRepository.save(txn);

                // ✅ Return response
                return TransactionResponseDTO.builder()
                                .accountNumber(account.getAccountNumber())
                                .amount(request.getAmount())
                                .type("DEPOSIT")
                                .status("SUCCESS")
                                .description("Amount deposited successfully")
                                .build();
        }

        @Transactional
        public TransactionResponseDTO Withdraw(DepositRequestDTO request) {

                // ✅ Get logged-in user
                String email = SecurityContextHolder
                                .getContext()
                                .getAuthentication()
                                .getName();

                User user = userRepository.findByEmail(email)
                                .orElseThrow(() -> new CustomerNotFound("Customer not found"));

                // ✅ Find account
                Account account = accountRepository.findByAccountNumber(request.getAccountNumber())
                                .orElseThrow(() -> new AccountException("Account not found"));

                // ✅ Security check
                if (!account.getCustomer().getId().equals(user.getId())) {
                        throw new NotAllowedException("You can only deposit into your own account");
                }

                // ✅ Account status check
                if (account.getStatus() != AccountStatus.ACTIVE) {
                        throw new AccountException("Account is not ACTIVE");
                }

                // ✅ Validate amount
                if (request.getAmount() <= 0) {
                        throw new AccountException("Amount must be greater than zero");
                }

                // ✅ Update balance
                double updatedBalance = account.getBalance() - request.getAmount();
                account.setBalance(updatedBalance);

                accountRepository.save(account);

                // ✅ Save transaction
                Transaction txn = new Transaction();
                txn.setTransactionId(generateTransactionId());
                txn.setAccount(account);
                txn.setAmount(request.getAmount());
                txn.setType(TransactionType.WITHDRAW);
                txn.setDescription(request.getDescription());
                txn.setBalance(updatedBalance);

                // 🔥 FIX HERE
                txn.setStatus(PaymentStatus.SUCCESS);

                transactionRepository.save(txn);

                // ✅ Return response
                return TransactionResponseDTO.builder()
                                .accountNumber(account.getAccountNumber())
                                .amount(request.getAmount())
                                .type("WITHDRAW")
                                .status("SUCCESS")
                                .description("Amount Withdrawn successfully")
                                .build();
        }

        @Override
        public CustomerDashboardDTO getDashboard() {

                String email = SecurityContextHolder
                                .getContext()
                                .getAuthentication()
                                .getName();

                User user = userRepository.findByEmail(email)
                                .orElseThrow(() -> new CustomerNotFound("Customer not found"));

                // ✅ Get all accounts
                List<Account> accounts = accountRepository.findByCustomer(user);

                if (accounts.isEmpty()) {
                        throw new RuntimeException("No accounts found");
                }

                // ✅ Convert accounts → DTO
                List<BankAccountDTO> accountDTOs = accounts.stream()
                                .map(acc -> BankAccountDTO.builder()
                                                .id(acc.getId())
                                                .accountNumber(acc.getAccountNumber())
                                                .accountType(acc.getAccountType().name())
                                                .balance(acc.getBalance())
                                                .status(acc.getStatus().name())

                                                // ✅ FIX HERE
                                                .customerId(acc.getCustomer() != null ? acc.getCustomer().getId()
                                                                : null)
                                                .branchId(acc.getBranch() != null ? acc.getBranch().getId() : null)
                                                .branchName(acc.getBranch() != null ? acc.getBranch().getName() : null)

                                                .build())
                                .toList();

                // ✅ Get all transactions (for ALL accounts)
                List<Transaction> allTransactions = accounts.stream()
                                .flatMap(acc -> transactionRepository.findByAccount(acc).stream())
                                .toList();

                // ✅ Latest 5 transactions
                List<Transaction> latestTxns = allTransactions.stream()
                                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                                .limit(5)
                                .toList();

                // ✅ Totals
                double totalDeposits = allTransactions.stream()
                                .filter(t -> t.getType() == TransactionType.DEPOSIT)
                                .mapToDouble(Transaction::getAmount)
                                .sum();

                double totalWithdrawals = allTransactions.stream()
                                .filter(t -> t.getType() == TransactionType.WITHDRAW)
                                .mapToDouble(Transaction::getAmount)
                                .sum();

                // ✅ Convert transactions → DTO
                List<TransactionResponseDTO> txnDTOs = latestTxns.stream()
                                .map(t -> TransactionResponseDTO.builder()
                                                .id(t.getId()) // ✅ important for frontend
                                                .transactionId(t.getTransactionId())
                                                .accountNumber(t.getAccount().getAccountNumber())
                                                .amount(t.getAmount())
                                                .type(t.getType().name())
                                                .status(t.getStatus().name())
                                                .description(t.getDescription()) // ✅ FIXED
                                                .balance(t.getBalance()) // ✅ needed for UI
                                                .createdAt(t.getCreatedAt().toString()) // ✅ needed for date
                                                .build())
                                .collect(Collectors.toList()); // ✅ safer

                // ✅ Analytics (use first account or merge later)
                List<Object[]> results = transactionRepository.getMonthlyAnalytics(accounts.get(0).getId());

                List<SpendingDTO> analytics = results.stream().map(obj -> {
                        String month = obj[0].toString();
                        Double spent = obj[1] != null ? ((Number) obj[1]).doubleValue() : 0.0;
                        Double received = obj[2] != null ? ((Number) obj[2]).doubleValue() : 0.0;

                        return new SpendingDTO(month, spent, received);
                }).toList();

                // ✅ Final response
                return CustomerDashboardDTO.builder()
                                .accounts(accountDTOs) // 🔥 MULTIPLE ACCOUNTS
                                .totalDeposits(totalDeposits)
                                .totalWithdrawals(totalWithdrawals)
                                .recentTransactions(txnDTOs)
                                .spendingAnalytics(analytics)
                                .build();
        }

        private String generateTransactionId() {
                return "TXN-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase();
        }

        @Override
        public List<TransactionResponseDTO> getTransactions(String accountNumber) {

                String email = SecurityContextHolder
                                .getContext()
                                .getAuthentication()
                                .getName();

                User user = userRepository.findByEmail(email)
                                .orElseThrow(() -> new CustomerNotFound("Customer not found"));

                Account account = accountRepository.findByAccountNumber(accountNumber)
                                .orElseThrow(() -> new AccountException("Account not found"));

                // 🔐 SECURITY
                if (!account.getCustomer().getId().equals(user.getId())) {
                        throw new NotAllowedException("Access denied");
                }

                List<Transaction> transactions = transactionRepository.findByAccountOrderByCreatedAtDesc(account);

                return transactions.stream()
                                .map(txn -> TransactionResponseDTO.builder()
                                                .id(txn.getId())
                                                .transactionId(txn.getTransactionId())
                                                .accountNumber(account.getAccountNumber())
                                                .amount(txn.getAmount())
                                                .type(txn.getType().name())
                                                .status(txn.getStatus().name())
                                                .description(txn.getDescription()) // ✅ FIXED
                                                .balance(txn.getBalance())
                                                .createdAt(txn.getCreatedAt().toString())
                                                .build() // 🔥 VERY IMPORTANT
                                )
                                .collect(Collectors.toList()); // safer than .toList()
        }

        @Override
        public TransactionResponseDTO transferAmount(TransferRequest request) {

                // 🔥 1. GET FROM ACCOUNT
                Account fromAccount = accountRepository
                                .findByAccountNumber(request.getFromAccountNumber())
                                .orElseThrow(() -> new RuntimeException("Sender account not found"));

                // 🔥 2. GET TO ACCOUNT
                Account toAccount = accountRepository
                                .findByAccountNumber(request.getToAccountNumber())
                                .orElseThrow(() -> new RuntimeException("Receiver account not found"));

                // 🔥 3. VALIDATION
                if (request.getAmount() <= 0) {
                        throw new RuntimeException("Amount must be greater than zero");
                }

                if (fromAccount.getBalance() < request.getAmount()) {
                        throw new RuntimeException("Insufficient balance");
                }

                // 🔥 4. DEBIT FROM SENDER
                fromAccount.setBalance(fromAccount.getBalance() - request.getAmount());

                // 🔥 5. CREDIT TO RECEIVER
                toAccount.setBalance(toAccount.getBalance() + request.getAmount());

                accountRepository.save(fromAccount);
                accountRepository.save(toAccount);

                // 🔥 6. CREATE TRANSACTION (DEBIT)
                Transaction debitTxn = new Transaction();
                debitTxn.setAccount(fromAccount);
                debitTxn.setAmount(request.getAmount());
                debitTxn.setType(TransactionType.TRANSFER);
                debitTxn.setDescription("Transfer to " + toAccount.getAccountNumber());
                debitTxn.setBalance(fromAccount.getBalance());
                debitTxn.setStatus(PaymentStatus.SUCCESS);
                debitTxn.setTransactionId("TXN" + System.currentTimeMillis());

                transactionRepository.save(debitTxn);

                // 🔥 7. CREATE TRANSACTION (CREDIT)
                Transaction creditTxn = new Transaction();
                creditTxn.setAccount(toAccount);
                creditTxn.setAmount(request.getAmount());
                creditTxn.setType(TransactionType.TRANSFER);
                creditTxn.setDescription("Received from " + fromAccount.getAccountNumber());
                creditTxn.setBalance(toAccount.getBalance());
                creditTxn.setStatus(PaymentStatus.SUCCESS);
                creditTxn.setTransactionId("TXN" + (System.currentTimeMillis() + 1));

                transactionRepository.save(creditTxn);

                // 🔥 8. RESPONSE
                return TransactionResponseDTO.builder()
                                .accountNumber(fromAccount.getAccountNumber())
                                .amount(request.getAmount())
                                .type("TRANSFER")
                                .status("SUCCESS")
                                .description("Transfer successful")
                                .build();
        }
}