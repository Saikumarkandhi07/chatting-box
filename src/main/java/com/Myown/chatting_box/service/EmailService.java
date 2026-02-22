package com.Myown.chatting_box.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    // ================= SIGNUP EMAIL VERIFICATION =================
    public void sendVerificationMail(String to, String code) {

        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setTo(to);
        mail.setSubject("Chat App Email Verification");
        mail.setText(
            "Your verification OTP is: " + code +
            "\nThis OTP is valid for 10 minutes."
        );

        mailSender.send(mail);
    }

    // ================= LOGIN TWO-STEP OTP =================
    public void sendLoginOtpMail(String to, String code) {

        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setTo(to);
        mail.setSubject("Chat App Login Verification");
        mail.setText(
            "Your login OTP is: " + code +
            "\nThis OTP is valid for 5 minutes.\n\n" +
            "If you did not try to log in, please change your password immediately."
        );

        mailSender.send(mail);
    }
    
    /* ================= FORGOT PASSWORD OTP (🔥 FIX) ================= */
    public void sendForgotPasswordOtp(String to, String otp) {
        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setTo(to);
        mail.setSubject("Reset Password OTP");
        mail.setText(
            "Your password reset OTP is: " + otp + "\n\n" +
            "This OTP is valid for 10 minutes.\n\n" +
            "If you did not request this, please ignore this email."
        );

        mailSender.send(mail);
    }
}

