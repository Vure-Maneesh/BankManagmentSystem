package com.BankManagmentSystem.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.BankManagmentSystem.dtos.bank.BankRequestDTO;
import com.BankManagmentSystem.dtos.bank.BankResponseDTO;
import com.BankManagmentSystem.dtos.branch.BranchRequestDTO;
import com.BankManagmentSystem.dtos.branch.BranchResponseDTO;
import com.BankManagmentSystem.dtos.manager.ManagerTransferRequestDTO;
import com.BankManagmentSystem.dtos.manager.ManagerTransferResponseDTO;
import com.BankManagmentSystem.exceptions.BankNotFoundException;
import com.BankManagmentSystem.exceptions.BankAlreadyExists;
import com.BankManagmentSystem.exceptions.BranchNotFound;
import com.BankManagmentSystem.exceptions.BranchAlreadyExists;
import com.BankManagmentSystem.exceptions.ManagerNotFound;
import com.BankManagmentSystem.interfaces.AdminService;
import com.BankManagmentSystem.interfaces.AuthService;
import com.BankManagmentSystem.service.AdminDashboardServiceImpl;
import com.BankManagmentSystem.dtos.Auth.RegistrationResponseDTO;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/admin")
@CrossOrigin(origins = "http://localhost:4200")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final AdminDashboardServiceImpl adminDashboardService;

    @Autowired
    AuthService authService;

    @GetMapping("/dashboard")
    public ResponseEntity<?> getDashboard() {
        return ResponseEntity.ok(adminDashboardService.getFullDashboard());
    }

    @GetMapping("/managers")
    public ResponseEntity<List<RegistrationResponseDTO>> getAllManagers() {
        return ResponseEntity.ok(adminService.getAllManagers());
    }

    @PutMapping("/managers/{managerId}/approve")
    public ResponseEntity<?> approveManager(@PathVariable Long managerId)
            throws ManagerNotFound {

        return ResponseEntity.ok(adminService.approveManager(managerId));
    }

    @GetMapping("managers/pending")
    public ResponseEntity<?> getallPendingManagers() {
        return new ResponseEntity<>(adminService.getAllPendingManagers(), HttpStatus.OK);
    }

    // @PutMapping("/managers/{managerId}/reject")
    // public ResponseEntity<?> rejectManager(@PathVariable Long managerId)
    // throws ManagerNotFound {

    // return ResponseEntity.ok(adminService.rejectManager(managerId));
    // }

    @PostMapping("/add/bank")
    public ResponseEntity<BankResponseDTO> createBank(@RequestBody BankRequestDTO dto)
            throws BankAlreadyExists {

        return new ResponseEntity<>(adminService.createBank(dto), HttpStatus.CREATED);
    }

    @GetMapping("/banks")
    public ResponseEntity<List<BankResponseDTO>> getBanks() {
        return ResponseEntity.ok(adminService.getBanks());
    }

    @PostMapping("/add/branch")
    public ResponseEntity<BranchResponseDTO> createBranch(@RequestBody BranchRequestDTO dto)
            throws BankNotFoundException, BranchAlreadyExists {
        System.out.println(dto);

        return new ResponseEntity<>(adminService.createBranch(dto), HttpStatus.CREATED);
    }

    // @GetMapping("/getAll/branches")
    // public ResponseEntity<List<BranchResponseDTO>> getAllBranches() throws
    // BankNotFoundException {
    // return ResponseEntity.ok(adminService.getAllBranches());
    // }

    // @GetMapping("/branches/{branchId}/accounts/count")
    // public ResponseEntity<Long> getTotalAccountsInBranch(@PathVariable Long
    // branchId)
    // throws BranchNotFound {

    // return ResponseEntity.ok(adminService.getTotalAccountsInBranch(branchId));
    // }

    @PutMapping("/managers/{managerId}/transfer")
    public ResponseEntity<ManagerTransferResponseDTO> transferManager(
            @RequestBody ManagerTransferRequestDTO request)
            throws ManagerNotFound, BranchNotFound {

        return new ResponseEntity<>(adminService.transferManager(request), HttpStatus.ACCEPTED);
    }

    @GetMapping("/users")
    public ResponseEntity<List<RegistrationResponseDTO>> getUsers() {
        return ResponseEntity.ok(authService.getAllUsers());
    }
}
