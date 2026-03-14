package com.BankManagmentSystem.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.BankManagmentSystem.interfaces.EmailService;
import com.BankManagmentSystem.model.Account;
import com.BankManagmentSystem.model.User;

@Service
public class EmailServiceImpl implements EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.from:noreply@bankmanagement.com}")
    private String fromEmail;

    /* ================= MANAGER REGISTRATION PENDING ================= */

    @Override
    public void sendPendingApprovalEmail(User manager) {

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(manager.getEmail());
        message.setSubject("Manager Registration Pending - Admin Approval Required");
        message.setText(buildPendingEmailBody(manager));

        mailSender.send(message);
    }

    /* ================= MANAGER APPROVED ================= */

    @Override
    public void sendApprovalEmail(User manager) {

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(manager.getEmail());
        message.setSubject("Manager Approval Confirmed - You Can Now Login");
        message.setText(buildApprovalEmailBody(manager));

        mailSender.send(message);
    }

    /* ================= ACCOUNT APPROVED ================= */

    @Override
    public void sendAccountApprovalEmail(Account account) {

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(account.getCustomer().getEmail());
        message.setSubject("Account Approval Confirmed - Welcome to Our Bank");
        message.setText(buildAccountApprovalEmailBody(account));

        mailSender.send(message);
    }

    /* ================= ACCOUNT CREATED ================= */

    @Override
    public void sendAccountCreatedEmail(String email, String accountNumber) {

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(email);
        message.setSubject("Your Bank Account Has Been Created");

        message.setText(
                "Dear Customer,\n\n"
                        + "Your bank account has been successfully created.\n\n"
                        + "Account Number: " + accountNumber + "\n\n"
                        + "You can now login to the banking portal and start using your account.\n\n"
                        + "Login URL: http://localhost:4200/login\n\n"
                        + "For any assistance please contact support.\n\n"
                        + "Best regards,\n"
                        + "Bank Management System\n"
                        + "support@bankmanagement.com");

        mailSender.send(message);
    }

    /* ================= EMAIL BODY BUILDERS ================= */

    private String buildPendingEmailBody(User manager) {

        return "Dear " + manager.getName() + ",\n\n"
                + "Thank you for registering as a Branch Manager in our Bank Management System.\n\n"
                + "Your registration is currently pending admin approval.\n\n"
                + "Status: PENDING\n\n"
                + "You will receive another email once the admin approves your registration.\n\n"
                + "Best regards,\n"
                + "Bank Management System\n"
                + "support@bankmanagement.com";
    }

    private String buildApprovalEmailBody(User manager) {

        return "Dear " + manager.getName() + ",\n\n"
                + "Congratulations! Your manager registration has been approved.\n\n"
                + "Status: APPROVED\n\n"
                + "You can now login to the system.\n\n"
                + "Login URL: http://localhost:4200/login\n"
                + "Email: " + manager.getEmail() + "\n\n"
                + "Please keep your credentials secure.\n\n"
                + "Best regards,\n"
                + "Bank Management System\n"
                + "support@bankmanagement.com";
    }

    private String buildAccountApprovalEmailBody(Account account) {

        return "Dear " + account.getCustomer().getName() + ",\n\n"
                + "Congratulations! Your bank account has been approved.\n\n"
                + "========== ACCOUNT DETAILS ==========\n"
                + "Account Holder: " + account.getCustomer().getName() + "\n"
                + "Account Number: " + account.getAccountNumber() + "\n"
                + "Account Type: " + account.getAccountType() + "\n"
                + "Balance: Rs. " + String.format("%.2f", account.getBalance()) + "\n"
                + "Status: " + account.getStatus() + "\n"
                + "=====================================\n\n"
                + "You can now perform transactions.\n\n"
                + "Best regards,\n"
                + "Bank Management System\n"
                + "support@bankmanagement.com";
    }
}