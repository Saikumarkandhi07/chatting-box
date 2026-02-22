package com.Myown.chatting_box.service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.Myown.chatting_box.config.JwtUtil;
import com.Myown.chatting_box.dto.RegisterRequest;
import com.Myown.chatting_box.dto.VerifyEmailRequest;
import com.Myown.chatting_box.entity.User;
import com.Myown.chatting_box.exception.BadRequestException;
import com.Myown.chatting_box.repository.UserRepository;
import com.Myown.chatting_box.security.OtpAttemptService;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class AuthService {

    private final UserRepository userRepo;

    private final EmailService emailService;

    private final BCryptPasswordEncoder encoder;

    private final JwtUtil jwtUtil;

    private final OtpAttemptService otpAttemptService;
    
    private static final SecureRandom secureRandom = new SecureRandom();

    /* ================= REGISTER ================= */
    public void register(RegisterRequest req) {

        if (!req.getPassword().equals(req.getConfirmPassword())) {
        	throw new BadRequestException("Password mismatch");
        }

        if (userRepo.existsByEmail(req.getEmail())) {
        	System.out.println("Email already exists!");
        	throw new BadRequestException("Email already registered");
        }

        String otp = generateOtp();

        User user = new User();
        user.setUsername(req.getUsername());
        user.setEmail(req.getEmail());
        user.setMobile(req.getMobile());
        user.setPassword(encoder.encode(req.getPassword()));
        user.setVerified(false);
        user.setDeleted(false);
        user.setVerificationCode(otp);
        user.setOtpExpiry(LocalDateTime.now().plusMinutes(10));

        userRepo.save(user);
        emailService.sendVerificationMail(req.getEmail(), otp);
    }

    /* ================= VERIFY EMAIL OTP ================= */
    public void verifyEmail(VerifyEmailRequest req) {

        User user = userRepo.findByEmailAndDeletedFalse(req.getEmail())
            .orElseThrow(() -> new BadRequestException("Account does not exist"));

        otpAttemptService.checkBlocked(user.getEmail());

        if (user.getOtpExpiry().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("OTP expired");
        }

        if (!req.getCode().trim().equals(user.getVerificationCode().trim())) {
            otpAttemptService.recordFailure(user.getEmail());
            throw new BadRequestException("Invalid OTP");
        }

        otpAttemptService.reset(user.getEmail());

        user.setVerified(true);
        user.setVerificationCode(null);
        user.setOtpExpiry(null);
        userRepo.save(user);
    }

    /* ================= LOGIN ================= */
    public String login(String email, String password) {

        User user = userRepo.findByEmailAndDeletedFalse(email)
            .orElseThrow(() -> new BadRequestException("Invalid email or password"));

        if (!user.isVerified()) {
            throw new BadRequestException("Email not verified");
        }

        if (!encoder.matches(password, user.getPassword())) {
            throw new BadRequestException("Invalid email or password");
        }

        if (user.isTwoFactorEnabled()) {
            String otp = generateOtp();
            user.setVerificationCode(otp);
            user.setOtpExpiry(LocalDateTime.now().plusMinutes(5));
            userRepo.save(user);

            emailService.sendLoginOtpMail(user.getEmail(), otp);
            return "OTP_REQUIRED";
        }

        return jwtUtil.generateToken(user.getEmail());
    }

    /* ================= VERIFY LOGIN OTP ================= */
    public String verifyLoginOtp(String email, String otp) {

        User user = userRepo.findByEmailAndDeletedFalse(email)
            .orElseThrow(() -> new BadRequestException("User not found"));

        otpAttemptService.checkBlocked(email);

        if (user.getOtpExpiry().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("OTP expired");
        }

        if (!otp.trim().equals(user.getVerificationCode().trim())) {
            otpAttemptService.recordFailure(email);
            throw new BadRequestException("Invalid OTP");
        }

        otpAttemptService.reset(email);

        user.setVerificationCode(null);
        user.setOtpExpiry(null);
        userRepo.save(user);

        return jwtUtil.generateToken(user.getEmail());
    }

    /* ================= FORGOT PASSWORD ================= */
    public void forgotPassword(String email) {

        User user = userRepo.findByEmailAndDeletedFalse(email)
            .orElseThrow(() -> new BadRequestException("Account does not exist"));

        otpAttemptService.checkBlocked(email);

        String otp = generateOtp();
        user.setVerificationCode(otp);
        user.setOtpExpiry(LocalDateTime.now().plusMinutes(10));
        userRepo.save(user);

        emailService.sendForgotPasswordOtp(email, otp);
    }

    /* ================= VERIFY FORGOT PASSWORD OTP ================= */
    public void verifyForgotPasswordOtp(String email, String otp) {

        User user = userRepo.findByEmailAndDeletedFalse(email)
            .orElseThrow(() -> new BadRequestException("Account does not exist"));

        otpAttemptService.checkBlocked(email);

        if (user.getOtpExpiry().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("OTP expired");
        }

        if (!otp.trim().equals(user.getVerificationCode().trim())) {
            otpAttemptService.recordFailure(email);
            throw new BadRequestException("Invalid OTP");
        }

        otpAttemptService.reset(email);
    }

    /* ================= RESET PASSWORD ================= */
    public void resetPassword(String email, String otp, String newPassword) {

        User user = userRepo.findByEmailAndDeletedFalse(email)
            .orElseThrow(() -> new BadRequestException("Account does not exist"));

        otpAttemptService.checkBlocked(email);

        if (user.getOtpExpiry().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("OTP expired");
        }

        if (!otp.trim().equals(user.getVerificationCode().trim())) {
            otpAttemptService.recordFailure(email);
            throw new BadRequestException("Invalid OTP");
        }

        otpAttemptService.reset(email);

        user.setPassword(encoder.encode(newPassword));
        user.setVerificationCode(null);
        user.setOtpExpiry(null);
        userRepo.save(user);
    }

    /* ================= OTP GENERATOR ================= */
    private String generateOtp() {
        return String.valueOf(secureRandom.nextInt(900000) + 100000);
    }
}
