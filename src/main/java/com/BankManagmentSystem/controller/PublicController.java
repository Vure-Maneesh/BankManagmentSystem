package com.BankManagmentSystem.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.BankManagmentSystem.dtos.branch.BranchResponseDTO;
import com.BankManagmentSystem.exceptions.BankNotFoundException;
import com.BankManagmentSystem.interfaces.AdminService;

@RestController
@RequestMapping("/public")
public class PublicController {

    @Autowired
    AdminService adminService;

    @GetMapping("/branches")
    public ResponseEntity<List<BranchResponseDTO>> getAllBranches() throws BankNotFoundException {
        return ResponseEntity.ok(adminService.getAllBranches());
    }
}