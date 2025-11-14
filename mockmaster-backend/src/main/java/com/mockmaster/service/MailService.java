package com.mockmaster.service;

import org.springframework.stereotype.Service;

/**
 * Dev MailService stub — prints OTP to console.
 * Replace with real JavaMailSender implementation when you configure SMTP/SendGrid.
 */
@Service
public class MailService { 

    public void sendOtpEmail(String to, String otp) {
        // Dev: print OTP so you can test without SMTP
        System.out.println("[DEV-MAIL] OTP for " + to + " => " + otp);
    }
}
