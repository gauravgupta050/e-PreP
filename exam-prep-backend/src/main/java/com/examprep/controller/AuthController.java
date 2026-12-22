package com.examprep.controller;

import com.examprep.config.AppProperties;
import com.examprep.dto.Dtos.*;
import com.examprep.security.UserPrincipal;
import com.examprep.service.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    private final AppProperties props;

    public AuthController(AuthService authService, AppProperties props) {
        this.authService = authService;
        this.props = props;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest req) {
        AuthService.AuthResult r = authService.register(req);
        return ResponseEntity.status(HttpStatus.CREATED)
                .header(HttpHeaders.SET_COOKIE, cookie(r.rawRefreshToken(), props.getJwt().getRefreshTokenExpirationMs() / 1000L))
                .body(r.response());
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest req) {
        AuthService.AuthResult r = authService.login(req);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie(r.rawRefreshToken(), props.getJwt().getRefreshTokenExpirationMs() / 1000L))
                .body(r.response());
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(HttpServletRequest req) {
        AuthService.AuthResult r = authService.refresh(extract(req));
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie(r.rawRefreshToken(), props.getJwt().getRefreshTokenExpirationMs() / 1000L))
                .body(r.response());
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(HttpServletRequest req) {
        authService.logout(extract(req));
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie("", 0))
                .body(Map.of("message", "Signed out."));
    }

    @GetMapping("/me")
    public ResponseEntity<UserInfo> me(@AuthenticationPrincipal UserPrincipal p) {
        return ResponseEntity.ok(authService.toUserInfo(p));
    }

    private String cookie(String val, long maxAge) {
        return ResponseCookie.from(props.getCookie().getName(), val)
                .httpOnly(true).secure(props.getCookie().isSecure())
                .sameSite(props.getCookie().getSameSite()).path("/api/auth").maxAge(maxAge)
                .build().toString();
    }

    private String extract(HttpServletRequest req) {
        if (req.getCookies() == null) return null;
        return Arrays.stream(req.getCookies())
                .filter(c -> props.getCookie().getName().equals(c.getName()))
                .map(Cookie::getValue).findFirst().orElse(null);
    }
}
