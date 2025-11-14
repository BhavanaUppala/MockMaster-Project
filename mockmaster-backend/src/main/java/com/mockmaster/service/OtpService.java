package com.mockmaster.service;

import java.time.LocalDateTime;
import java.util.Random;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.bcrypt.BCrypt;
import lombok.RequiredArgsConstructor;

import com.mockmaster.model.OtpRequest;
import com.mockmaster.repository.OtpRequestRepository;

@Service
@RequiredArgsConstructor
public class OtpService {

    private final OtpRequestRepository otpRepo;
    private final MailService mailService; // implement or stub
    // private final SmsService smsService; // optional

    public void requestOtp(String identifier, String role) {
        // generate 6-digit numeric OTP
        String otp = generateNumericOtp(6);
        String hash = BCrypt.hashpw(otp, BCrypt.gensalt());

        OtpRequest row = new OtpRequest();
        row.setIdentifier(identifier);
        row.setRole(role);
        row.setOtpHash(hash);
        row.setExpiresAt(LocalDateTime.now().plusMinutes(7));
        row.setAttempts(0);
        row.setUsed(false);
        otpRepo.save(row);

        // send via email or SMS
        if (identifier.contains("@")) {
            mailService.sendOtpEmail(identifier, otp);
        } else {
            // smsService.sendOtpSms(identifier, otp);
            // fallback to email if not configured
            mailService.sendOtpEmail(identifier + "@example.com", otp);
        }
    }

    public boolean verifyOtp(String identifier, String otp) {
        var opt = otpRepo.findFirstByIdentifierAndUsedFalseOrderByCreatedAtDesc(identifier);
        if (opt.isEmpty()) return false;
        var row = opt.get();
        if (row.getExpiresAt().isBefore(LocalDateTime.now())) return false;
        if (row.getAttempts() >= 5) return false;

        boolean ok = BCrypt.checkpw(otp, row.getOtpHash());
        if (ok) {
            row.setUsed(true);
            otpRepo.save(row);
            return true;
        } else {
            row.setAttempts(row.getAttempts() + 1);
            otpRepo.save(row);
            return false;
        }
    }

    private String generateNumericOtp(int digits) {
        Random rnd = new Random();
        int min = (int)Math.pow(10, digits - 1);
        int max = (int)Math.pow(10, digits) - 1;
        int num = rnd.nextInt(max - min + 1) + min;
        return String.valueOf(num);
    }
}
