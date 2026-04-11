package com.BankManagmentSystem.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.BankManagmentSystem.dtos.dashboard.adminDashboard.ChartDataDto;
import com.BankManagmentSystem.model.Account;
import com.BankManagmentSystem.model.Bank;
import com.BankManagmentSystem.model.Transaction;

import org.springframework.data.repository.query.Param;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    // ✅ Basic queries
    List<Transaction> findByAccount(Account account);

    List<Transaction> findByAccountOrderByCreatedAtDesc(Account account);

    List<Transaction> findTop10ByAccountOrderByCreatedAtDesc(Account account);

    List<Transaction> findTop5ByAccountOrderByCreatedAtDesc(Account account);

    long countByAccount(Account account);

    // ✅ FIXED Monthly Analytics Query
    @Query(value = """
            SELECT
                DATE_FORMAT(created_at, '%b') AS month,
                SUM(CASE WHEN type = 'WITHDRAW' THEN amount ELSE 0 END) AS spent,
                SUM(CASE WHEN type = 'DEPOSIT' THEN amount ELSE 0 END) AS received
            FROM `transactions`
            WHERE account_id = :accountId
            GROUP BY DATE_FORMAT(created_at, '%Y-%m'), DATE_FORMAT(created_at, '%b')
            ORDER BY DATE_FORMAT(created_at, '%Y-%m')
            """, nativeQuery = true)
    List<Object[]> getMonthlyAnalytics(@Param("accountId") Long accountId);

    @Query("""
                SELECT COUNT(t)
                FROM Transaction t
                WHERE t.account.branch.bank = :bank
            """)
    long countByBank(Bank bank);

    @Query("""
                SELECT COUNT(t)
                FROM Transaction t
                WHERE t.account.branch.id = :branchId
            """)
    long countByBranchId(Long branchId);

    @Query("""
                SELECT new com.BankManagmentSystem.dtos.dashboard.adminDashboard.ChartDataDto(
                    t.account.branch.name,
                    COUNT(t)
                )
                FROM Transaction t
                GROUP BY t.account.branch.name
            """)
    List<ChartDataDto> getTransactionsPerBranch();

}