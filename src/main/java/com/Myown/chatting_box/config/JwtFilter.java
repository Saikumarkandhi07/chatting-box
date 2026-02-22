package com.Myown.chatting_box.config;

import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.Myown.chatting_box.entity.User;
import com.Myown.chatting_box.repository.UserRepository;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserRepository userRepository;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain
    ) throws ServletException, IOException {

        String path = request.getRequestURI();

        /* ================= SKIP RULES ================= */

        // ✅ Static files (profile images)
        if (path.startsWith("/uploads/")) {
            chain.doFilter(request, response);
            return;
        }

        // ✅ Auth APIs (login, register, OTP)
        if (path.startsWith("/api/auth/")) {
            chain.doFilter(request, response);
            return;
        }

        // ✅ CORS preflight
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            chain.doFilter(request, response);
            return;
        }

        /* ================= JWT HANDLING ================= */

        String authHeader = request.getHeader("Authorization");

        // ❌ No token → let Spring Security handle authorization
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            chain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);

        try {
            // ✅ Validate token (signature + expiry)
            if (!jwtUtil.validateToken(token)) {
                throw new RuntimeException("Invalid JWT token");
            }

            String email = jwtUtil.extractEmail(token);

            if (email != null &&
                SecurityContextHolder.getContext().getAuthentication() == null) {

                // 🔐 Ensure user exists and is NOT deleted
                User user = userRepository
                        .findByEmailAndDeletedFalse(email)
                        .orElseThrow(() ->
                            new RuntimeException("User deleted or not found"));

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                user,      // ✅ store full User
                                null,
                                List.of()
                        );

                SecurityContextHolder.getContext().setAuthentication(authentication);

                // 🔍 Debug (safe to remove later)
                System.out.println("JWT AUTH OK → " + email);
            }

        } catch (Exception e) {
            // ❌ Invalid / expired token
            System.out.println("JWT AUTH FAILED → " + e.getMessage());
            SecurityContextHolder.clearContext();
        }

        chain.doFilter(request, response);
    }
}
