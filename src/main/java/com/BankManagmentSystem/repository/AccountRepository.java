package com.BankManagmentSystem.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.BankManagmentSystem.dtos.BankAccountDTO;
import com.BankManagmentSystem.dtos.dashboard.adminDashboard.ChartDataDto;
import com.BankManagmentSystem.dtos.dashboard.managerDashboard.AccountTypeChartDTO;
import com.BankManagmentSystem.dtos.dashboard.managerDashboard.MonthlyChartDTO;
import com.BankManagmentSystem.model.Account;
import com.BankManagmentSystem.model.Bank;
import com.BankManagmentSystem.model.Branch;
import com.BankManagmentSystem.model.Transaction;
import com.BankManagmentSystem.model.User;
import com.BankManagmentSystem.model.enums.AccountStatus;
import com.BankManagmentSystem.model.enums.AccountType;

public interface AccountRepository extends JpaRepository<Account, Long> {

    // ================= BASIC =================

    Optional<Account> findByAccountNumber(String accountNumber);

    boolean existsByAccountNumber(String accountNumber);

    Optional<Account> findTopByOrderByIdDesc();

    Optional<Account> findTopByCustomerOrderByIdDesc(User customer);

    // ================= CUSTOMER =================

    List<Account> findByCustomer(User customer);

    List<Account> findByCustomer_Email(String email);

    List<Account> findByCustomerAndStatus(User customer, AccountStatus status);

    boolean existsByCustomerAndAccountType(User customer, AccountType accountType);

    boolean existsByCustomerAndAccountTypeAndStatus(
            User customer,
            AccountType accountType,
            AccountStatus status);

    // ================= BRANCH =================

    List<Account> findByBranch(Branch branch);

    List<Account> findByBranch_Id(Long branchId);

    List<Account> findByBranch_IdAndStatus(Long branchId, AccountStatus status);

    long countByBranch_Id(Long branchId);

    long countByBranch_IdAndStatus(Long branchId, AccountStatus status);

    // ================= MANAGER APPROVAL =================

    List<Account> findByStatus(AccountStatus status);

    List<Account> findByBranchAndStatus(Branch branch, AccountStatus status);

    // ================= DASHBOARD =================

    long countByCustomer(User customer);

    long countByStatus(AccountStatus status);

    @Query("""
            SELECT new com.BankManagmentSystem.dtos.dashboard.adminDashboard.ChartDataDto(
                b.name,
                COUNT(a)
            )
            FROM Account a
            JOIN a.branch b
            GROUP BY b.name
            """)
    List<ChartDataDto> getAccountsPerBranch();

    @Query("""
                SELECT new com.BankManagmentSystem.dtos.dashboard.managerDashboard.MonthlyChartDTO(
                    CAST(FUNCTION('DATE_FORMAT', a.createdAt, '%b') AS string),
                    COUNT(a)
                )
                FROM Account a
                WHERE a.branch.id = :branchId
                GROUP BY FUNCTION('DATE_FORMAT', a.createdAt, '%b')
            """)
    List<MonthlyChartDTO> getAccountsPerMonth(@Param("branchId") Long branchId);

    @Query("""
                SELECT new com.BankManagmentSystem.dtos.dashboard.managerDashboard.AccountTypeChartDTO(
                    a.accountType,
                    COUNT(a)
                )
                FROM Account a
                WHERE a.branch.id = :branchId
                GROUP BY a.accountType
            """)
    List<AccountTypeChartDTO> getAccountTypeDistribution(Long branchId);

    List<Account> findByBranch_Bank(Bank bank);

}