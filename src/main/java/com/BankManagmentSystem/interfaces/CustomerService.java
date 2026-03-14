package com.BankManagmentSystem.interfaces;

import com.BankManagmentSystem.dtos.account.AccountRequestDTO;
import com.BankManagmentSystem.dtos.account.AccountResponseDTO;
import com.BankManagmentSystem.dtos.branch.CustomerAccountSummaryDTO;

public interface CustomerService {

    AccountResponseDTO openAccount(AccountRequestDTO accountRequestDTO);

    CustomerAccountSummaryDTO getMyAccount();

}
