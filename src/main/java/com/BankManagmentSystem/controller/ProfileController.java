package com.BankManagmentSystem.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.BankManagmentSystem.dtos.profile.ProfileResponseDTO;
import com.BankManagmentSystem.service.commonProfileService;

@RestController
@RequestMapping("/profile")
@CrossOrigin(origins = "http://localhost:4200/")
public class ProfileController {

    @Autowired
    private commonProfileService profileService;

    // ✅ GET PROFILE (based on logged-in user)
    @GetMapping
    public ResponseEntity<ProfileResponseDTO> getProfile() {
        return ResponseEntity.ok(profileService.getProfile());
    }

    // ✅ UPDATE PROFILE
    @PutMapping
    public ResponseEntity<ProfileResponseDTO> updateProfile(
            @RequestBody ProfileResponseDTO request) {

        return ResponseEntity.ok(profileService.updateProfile(request));
    }
}
