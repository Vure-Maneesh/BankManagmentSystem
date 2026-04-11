package com.BankManagmentSystem.interfaces;

import java.util.List;

import com.BankManagmentSystem.dtos.BankAccountDTO;
import com.BankManagmentSystem.dtos.account.AccountRequestDTO;
import com.BankManagmentSystem.dtos.account.AccountResponseDTO;
import com.BankManagmentSystem.dtos.dashboard.customerDashboard.CustomerDashboardDTO;
import com.BankManagmentSystem.dtos.transaction.TransactionResponseDTO;
import com.BankManagmentSystem.dtos.transaction.TransferRequest;
import com.BankManagmentSystem.dtos.transaction.deposit.DepositRequestDTO;
import com.BankManagmentSystem.dtos.user.CustomerResponseDTO;

public interface CustomerService {

    AccountResponseDTO openAccount(AccountRequestDTO accountRequestDTO);

    List<BankAccountDTO> getMyAccounts();

    TransactionResponseDTO deposit(DepositRequestDTO request);

    public TransactionResponseDTO Withdraw(DepositRequestDTO request);

    CustomerDashboardDTO getDashboard();

    public TransactionResponseDTO transferAmount(TransferRequest transferRequest);

    List<TransactionResponseDTO> getTransactions(String accountNumber);

}
