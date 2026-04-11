package com.BankManagmentSystem.interfaces;

import java.util.List;
import java.util.Map;

import com.BankManagmentSystem.dtos.Auth.AssignManagerDTO;
import com.BankManagmentSystem.dtos.Auth.ChangePasswordRequest;
import com.BankManagmentSystem.dtos.Auth.RegisterAdminRequest;
import com.BankManagmentSystem.dtos.Auth.RegisterCustomerRequest;
import com.BankManagmentSystem.dtos.Auth.RegisterManagerRequest;

import com.BankManagmentSystem.dtos.Auth.RegistrationResponseDTO;
import com.BankManagmentSystem.exceptions.AdminAlreadyExists;
import com.BankManagmentSystem.exceptions.EmailAlreadyExists;
import com.BankManagmentSystem.exceptions.IncorrectPasswordException;
import com.BankManagmentSystem.exceptions.MobileNumberAlreadyExists;

public interface AuthService {

        RegistrationResponseDTO registerAdmin(RegisterAdminRequest dto)
                        throws AdminAlreadyExists, EmailAlreadyExists,
                        MobileNumberAlreadyExists, IncorrectPasswordException;

        RegistrationResponseDTO registerManager(
                        RegisterManagerRequest dto)
                        throws EmailAlreadyExists, MobileNumberAlreadyExists,
                        IncorrectPasswordException;

        RegistrationResponseDTO registerCustomer(RegisterCustomerRequest dto)
                        throws EmailAlreadyExists, MobileNumberAlreadyExists,
                        IncorrectPasswordException;

        RegistrationResponseDTO getByEmail(String email);

        List<RegistrationResponseDTO> getAllUsers();

        Map<String, String> changePassword(ChangePasswordRequest request);

}
