package com.BankManagmentSystem.dtos.user;

import java.util.List;
import com.BankManagmentSystem.dtos.account.AccountResponseDTO;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class CustomerResponseDTO extends UserResponseDTO {

    private String address;

    private String dateOfBirth;

    private String aadharNumber;

    private String panNumber;

    private List<AccountResponseDTO> accounts;
}