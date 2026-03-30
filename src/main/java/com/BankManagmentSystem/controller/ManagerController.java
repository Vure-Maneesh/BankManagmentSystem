package com.BankManagmentSystem.controller;

import javax.security.auth.login.AccountNotFoundException;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.BankManagmentSystem.dtos.dashboard.managerDashboard.ManagerDashboardResponseDTO;
import com.BankManagmentSystem.exceptions.AccountException;
import com.BankManagmentSystem.exceptions.ManagerNotFound;
import com.BankManagmentSystem.interfaces.ManagerService;

@RestController
@CrossOrigin(origins = "http://localhost:4200/")
@RequestMapping("/manager")
public class ManagerController {

    private final ManagerService managerService;

    public ManagerController(ManagerService managerService) {
        this.managerService = managerService;
    }

    // ✅ DASHBOARD (SIMPLIFIED)
    @GetMapping("/dashboard")
    public ResponseEntity<ManagerDashboardResponseDTO> getDashboard() {
        return ResponseEntity.ok(managerService.getFullDashboard());
    }

    @GetMapping("/accounts/pending")
    public ResponseEntity<?> getPendingAccounts() {
        return ResponseEntity.ok(managerService.getallPendingAccounts());
    }

    @GetMapping("/accounts")
    public ResponseEntity<?> getBranchAccounts() {
        return ResponseEntity.ok(managerService.getAllAccountsByBranch());
    }

    @PutMapping("/accounts/{accountId}/approve")
    public ResponseEntity<String> approveAccount(@PathVariable Long accountId)
            throws ManagerNotFound, AccountException, AccountNotFoundException {

        managerService.approveAccount(accountId);
        return ResponseEntity.ok("Account approved successfully");
    }

    @PutMapping("/accounts/{accountId}/reject")
    public ResponseEntity<String> rejectAccount(@PathVariable Long accountId) {

        managerService.rejectAccount(accountId);
        return ResponseEntity.ok("Account rejected successfully");
    }
}