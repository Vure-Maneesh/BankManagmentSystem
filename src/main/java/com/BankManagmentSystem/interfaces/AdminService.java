package com.BankManagmentSystem.interfaces;

import java.util.List;

import com.BankManagmentSystem.dtos.Auth.AssignManagerDTO;
import com.BankManagmentSystem.dtos.Auth.RegistrationResponseDTO;
import com.BankManagmentSystem.dtos.bank.BankRequestDTO;
import com.BankManagmentSystem.dtos.bank.BankResponseDTO;
import com.BankManagmentSystem.dtos.branch.BranchRequestDTO;
import com.BankManagmentSystem.dtos.branch.BranchResponseDTO;
import com.BankManagmentSystem.dtos.manager.ManagerApprovalResponseDTO;
import com.BankManagmentSystem.dtos.manager.ManagerTransferRequestDTO;
import com.BankManagmentSystem.dtos.manager.ManagerTransferResponseDTO;
import com.BankManagmentSystem.exceptions.*;

public interface AdminService {

        BankResponseDTO createBank(BankRequestDTO dto) throws BankAlreadyExists;

        public List<BankResponseDTO> getBanks();

        BranchResponseDTO createBranch(BranchRequestDTO dto)
                        throws BankNotFoundException, BranchAlreadyExists;

        public List<RegistrationResponseDTO> getAllPendingManagers();

        ManagerApprovalResponseDTO approveManager(Long managerId)
                        throws ManagerNotFound;

        List<BranchResponseDTO> getAllBranches()
                        throws BankNotFoundException;

        ManagerTransferResponseDTO transferManager(
                        ManagerTransferRequestDTO request)
                        throws ManagerNotFound, BranchNotFound;

        List<RegistrationResponseDTO> getAllManagers(); // ✅ DTO

        public RegistrationResponseDTO assignManagerToBranch(AssignManagerDTO dto);
}
