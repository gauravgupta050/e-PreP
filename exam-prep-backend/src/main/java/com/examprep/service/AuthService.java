package com.examprep.service;

import com.examprep.config.AppProperties;
import com.examprep.dto.Dtos.*;
import com.examprep.exception.ApiException;
import com.examprep.model.RefreshToken;
import com.examprep.model.Role;
import com.examprep.model.User;
import com.examprep.repository.RefreshTokenRepository;
import com.examprep.repository.UserRepository;
import com.examprep.security.JwtService;
import com.examprep.security.UserPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final SubscriptionService subscriptionService;
    private final AppProperties props;

    public AuthService(UserRepository userRepository, RefreshTokenRepository refreshTokenRepository,
                       PasswordEncoder passwordEncoder, JwtService jwtService,
                       SubscriptionService subscriptionService, AppProperties props) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.subscriptionService = subscriptionService;
        this.props = props;
    }

    public record AuthResult(AuthResponse response, String rawRefreshToken) {}

    @Transactional
    public AuthResult register(RegisterRequest req) {
        String email = req.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "Email is already registered.");
        }
        User u = new User();
        u.setFullName(req.fullName().trim());
        u.setEmail(email);
        u.setPasswordHash(passwordEncoder.encode(req.password()));
        u.setRole(Role.USER);
        u.setEnabled(true);
        return issue(userRepository.save(u));
    }

    @Transactional
    public AuthResult login(LoginRequest req) {
        User u = userRepository.findByEmail(req.email().trim().toLowerCase())
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));
        if (u.isAccountLocked()) throw new ApiException(HttpStatus.LOCKED, "Account temporarily locked. Try again later.");
        if (!passwordEncoder.matches(req.password(), u.getPasswordHash())) {
            int n = u.getFailedLoginAttempts() + 1;
            u.setFailedLoginAttempts(n);
            if (n >= props.getSecurity().getMaxFailedLoginAttempts()) {
                u.setLockedUntil(Instant.now().plus(props.getSecurity().getLockDurationMinutes(), ChronoUnit.MINUTES));
                u.setFailedLoginAttempts(0);
            }
            userRepository.save(u);
            throw new BadCredentialsException("Invalid credentials");
        }
        u.setFailedLoginAttempts(0);
        u.setLockedUntil(null);
        userRepository.save(u);
        return issue(u);
    }

    @Transactional
    public AuthResult refresh(String raw) {
        if (raw == null || raw.isBlank()) throw new ApiException(HttpStatus.UNAUTHORIZED, "Session expired.");
        RefreshToken rt = refreshTokenRepository.findByTokenHash(jwtService.sha256Hex(raw))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid session."));
        if (rt.isRevoked() || rt.isExpired()) {
            refreshTokenRepository.revokeAllForUser(rt.getUser());
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Session expired. Please sign in again.");
        }
        rt.setRevoked(true);
        refreshTokenRepository.save(rt);
        return issue(rt.getUser());
    }

    @Transactional
    public void logout(String raw) {
        if (raw == null || raw.isBlank()) return;
        refreshTokenRepository.findByTokenHash(jwtService.sha256Hex(raw)).ifPresent(rt -> {
            rt.setRevoked(true);
            refreshTokenRepository.save(rt);
        });
    }

    public UserInfo toUserInfo(UserPrincipal p) {
        return new UserInfo(p.getId(), p.getFullName(), p.getUsername(), p.getRole(),
                subscriptionService.getSubscribedCourseCodes(p.getId(), p.getRole()));
    }

    private AuthResult issue(User u) {
        UserPrincipal p = new UserPrincipal(u);
        String access = jwtService.generateAccessToken(p);
        String rawRefresh = jwtService.generateOpaqueRefreshToken();
        RefreshToken rt = new RefreshToken();
        rt.setUser(u);
        rt.setTokenHash(jwtService.sha256Hex(rawRefresh));
        rt.setExpiresAt(Instant.now().plusMillis(props.getJwt().getRefreshTokenExpirationMs()));
        refreshTokenRepository.save(rt);
        return new AuthResult(new AuthResponse(access, "Bearer", jwtService.getAccessExpSeconds(), toUserInfo(p)), rawRefresh);
    }
}
