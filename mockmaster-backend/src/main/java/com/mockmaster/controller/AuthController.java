package com.mockmaster.controller;

import java.util.Map;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.mockmaster.dto.RequestOtpDto;
import com.mockmaster.dto.VerifyOtpDto;
import com.mockmaster.service.OtpService;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final OtpService otpService;

    @PostMapping("/request-otp")
    public ResponseEntity<?> requestOtp(@RequestBody RequestOtpDto dto) {
        if (dto.getIdentifier() == null || dto.getIdentifier().trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "identifier required"));
        }
        otpService.requestOtp(dto.getIdentifier().trim(), dto.getRole());
        return ResponseEntity.accepted().body(Map.of("message", "OTP sent"));
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@RequestBody VerifyOtpDto dto) {
        boolean ok = otpService.verifyOtp(dto.getIdentifier(), dto.getOtp());
        if (!ok) return ResponseEntity.status(401).body(Map.of("error", "Invalid or expired OTP"));

        // Optionally: find or create user and return user object.
        // For now return minimal success body with identifier and role
        return ResponseEntity.ok(Map.of(
            "identifier", dto.getIdentifier(),
            "role", dto.getRole()
        ));
    }
}
