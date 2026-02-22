package com.Myown.chatting_box.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.Myown.chatting_box.dto.LoginRequest;
import com.Myown.chatting_box.dto.RegisterRequest;
import com.Myown.chatting_box.dto.VerifyEmailRequest;
import com.Myown.chatting_box.service.AuthService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    // ================= REGISTER =================
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {
        authService.register(req);
        return ResponseEntity.ok(
            Map.of("message", "OTP sent to email")
        );
    }

    // ================= VERIFY EMAIL =================
    @PostMapping("/verify")
    public ResponseEntity<?> verify(@RequestBody VerifyEmailRequest req) {
        authService.verifyEmail(req);
        return ResponseEntity.ok(
            Map.of("message", "Email verified")
        );
    }

    // ================= LOGIN =================
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {

        String result =
            authService.login(req.getEmail(), req.getPassword());

        if ("OTP_REQUIRED".equals(result)) {
            return ResponseEntity.ok(
                Map.of(
                    "status", "OTP_REQUIRED",
                    "message", "OTP sent to email"
                )
            );
        }

        return ResponseEntity.ok(
            Map.of(
                "status", "SUCCESS",
                "token", result
            )
        );
    }

    // ================= VERIFY LOGIN OTP =================
    @PostMapping("/verify-login-otp")
    public ResponseEntity<?> verifyLoginOtp(
            @RequestBody VerifyEmailRequest req) {

        String token =
            authService.verifyLoginOtp(req.getEmail(), req.getCode());

        return ResponseEntity.ok(
            Map.of(
                "status", "SUCCESS",
                "token", token
            )
        );
    }

    // ================= FORGOT PASSWORD (✅ FIXED) =================
    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(
            @RequestBody Map<String, String> req) {

        String email = req.get("email");

        // ✅ CORRECT METHOD
        authService.forgotPassword(email);

        return ResponseEntity.ok(
            Map.of("message", "OTP sent successfully")
        );
    }
    
 // ================= VERIFY FORGOT PASSWORD OTP =================
    @PostMapping("/verify-reset-otp")
    public ResponseEntity<?> verifyResetOtp(
            @RequestBody Map<String, String> req) {

        String email = req.get("email");
        String otp = req.get("otp");

        authService.verifyForgotPasswordOtp(email, otp);

        return ResponseEntity.ok(
            Map.of("message", "OTP verified successfully")
        );
    }
    
 // ================= RESET PASSWORD =================
    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(
            @RequestBody Map<String, String> req) {

        String email = req.get("email");
        String otp = req.get("otp");
        String newPassword = req.get("newPassword");

        authService.resetPassword(email, otp, newPassword);

        return ResponseEntity.ok(
            Map.of("message", "Password reset successful")
        );
    }
}
