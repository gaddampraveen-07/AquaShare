package com.aquashare.controller;

import com.aquashare.dto.request.AuthRequests.*;
import com.aquashare.dto.request.LoginRequest;
import com.aquashare.dto.request.RegisterRequest;
import com.aquashare.dto.response.AuthResponse;
import com.aquashare.security.RateLimitService;
import com.aquashare.security.SecurityUtils;
import com.aquashare.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final String REFRESH_COOKIE_NAME = "aquashare_refresh_token";

    private final AuthService authService;
    private final RateLimitService rateLimitService;
    private final SecurityUtils securityUtils;
    private final boolean cookieSecure;
    private final long refreshExpirationMs;

    public AuthController(AuthService authService,
                          RateLimitService rateLimitService,
                          SecurityUtils securityUtils,
                          @Value("${aquashare.jwt.cookie-secure:false}") boolean cookieSecure,
                          @Value("${aquashare.jwt.refresh-expiration-ms:604800000}") long refreshExpirationMs) {
        this.authService = authService;
        this.rateLimitService = rateLimitService;
        this.securityUtils = securityUtils;
        this.cookieSecure = cookieSecure;
        this.refreshExpirationMs = refreshExpirationMs;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request,
                                                 HttpServletRequest httpReq) {
        rateLimitService.checkLimit("auth_register_" + httpReq.getRemoteAddr(), 15, 60);
        AuthService.AuthTokensResult result = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .header(HttpHeaders.SET_COOKIE, buildRefreshCookie(result.rawRefreshToken(), refreshExpirationMs).toString())
                .body(result.response());
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request,
                                              HttpServletRequest httpReq) {
        rateLimitService.checkLimit("auth_login_" + httpReq.getRemoteAddr(), 20, 60);
        AuthService.AuthTokensResult result = authService.login(request);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, buildRefreshCookie(result.rawRefreshToken(), refreshExpirationMs).toString())
                .body(result.response());
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(
            @CookieValue(name = REFRESH_COOKIE_NAME, required = false) String refreshToken) {
        AuthService.AuthTokensResult result = authService.refresh(refreshToken);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, buildRefreshCookie(result.rawRefreshToken(), refreshExpirationMs).toString())
                .body(result.response());
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(
            @CookieValue(name = REFRESH_COOKIE_NAME, required = false) String refreshToken) {
        Long userId = null;
        try {
            userId = securityUtils.getCurrentUserId();
        } catch (Exception ignored) {}
        authService.logout(refreshToken, userId);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, buildRefreshCookie("", 0).toString())
                .body(Map.of("message", "Logged out successfully"));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, String>> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request,
                                                              HttpServletRequest httpReq) {
        rateLimitService.checkLimit("auth_forgot_" + httpReq.getRemoteAddr(), 10, 60);
        String resetToken = authService.forgotPassword(request);
        return ResponseEntity.ok(Map.of(
                "message", "Password reset instructions generated",
                "resetTokenPreview", resetToken
        ));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, String>> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request);
        return ResponseEntity.ok(Map.of("message", "Password reset successfully"));
    }

    @GetMapping("/me")
    public ResponseEntity<AuthResponse.UserProfileResponse> me() {
        return ResponseEntity.ok(authService.getProfile(securityUtils.getCurrentUserId()));
    }

    @PutMapping("/profile")
    public ResponseEntity<AuthResponse.UserProfileResponse> updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(authService.updateProfile(securityUtils.getCurrentUserId(), request));
    }

    @PostMapping("/change-password")
    public ResponseEntity<Map<String, String>> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        authService.changePassword(securityUtils.getCurrentUserId(), request);
        return ResponseEntity.ok(Map.of("message", "Password updated successfully"));
    }

    private ResponseCookie buildRefreshCookie(String value, long maxAgeMs) {
        return ResponseCookie.from(REFRESH_COOKIE_NAME, value)
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/api/auth")
                .sameSite(cookieSecure ? "None" : "Lax")
                .maxAge(Duration.ofMillis(maxAgeMs))
                .build();
    }
}
