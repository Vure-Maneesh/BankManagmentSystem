package com.BankManagmentSystem.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.BankManagmentSystem.dtos.ApiResponse;
import com.BankManagmentSystem.dtos.BankAccountDTO;
import com.BankManagmentSystem.dtos.account.AccountRequestDTO;
import com.BankManagmentSystem.dtos.dashboard.customerDashboard.CustomerDashboardDTO;
import com.BankManagmentSystem.dtos.transaction.TransactionResponseDTO;
import com.BankManagmentSystem.dtos.transaction.TransferRequest;
import com.BankManagmentSystem.dtos.transaction.deposit.DepositRequestDTO;
import com.BankManagmentSystem.dtos.user.CustomerResponseDTO;
import com.BankManagmentSystem.interfaces.CustomerService;

@RestController
@CrossOrigin(origins = "http://localhost:4200/")
@RequestMapping("/customer")
public class CustomerController {

    @Autowired
    public CustomerService customerService;

    @GetMapping("/dashboard")
    public ResponseEntity<CustomerDashboardDTO> getDashboard() {
        return ResponseEntity.ok(customerService.getDashboard());
    }

    @PostMapping("/accounts/request")
    public ResponseEntity<?> openAccount(@RequestBody AccountRequestDTO accountRequest) {
        return new ResponseEntity<>(customerService.openAccount(accountRequest), HttpStatus.CREATED);
    }

    @GetMapping("/accounts/my-accounts")
    public ResponseEntity<List<BankAccountDTO>> getMyAccounts() {
        return ResponseEntity.ok(customerService.getMyAccounts());
    }

    @PostMapping("/deposit")
    public ResponseEntity<?> deposit(@RequestBody DepositRequestDTO request) {
        return ResponseEntity.ok(customerService.deposit(request));
    }

    @PostMapping("/withdraw")
    public ResponseEntity<?> withdraw(@RequestBody DepositRequestDTO request) {
        return ResponseEntity.ok(customerService.Withdraw(request));
    }

    @GetMapping("/transactions")
    public ResponseEntity<List<TransactionResponseDTO>> getTransactions(
            @RequestParam String accountNumber) {

        return ResponseEntity.ok(
                customerService.getTransactions(accountNumber));
    }

    @PostMapping("/transfer")
    public ResponseEntity<?> transferAmount(@RequestBody TransferRequest request) {
        return ResponseEntity.ok(customerService.transferAmount(request));
    }
    // @GetMapping("/statement")
    // public ResponseEntity<List<TransactionResponseDTO>> getStatement(
    // @RequestParam String from,
    // @RequestParam String to,
    // Principal principal) {

    // return ResponseEntity.ok(
    // transactionService.getStatement(principal.getName(), from, to));
    // }

}
