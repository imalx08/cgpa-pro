package com.cgpa.web;
import com.cgpa.dto.Api.*;
import com.cgpa.exception.ApiException;
import com.cgpa.service.AuthService;
import com.cgpa.service.PasswordResetService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.Duration;

/** The refresh token travels only in an HttpOnly cookie; the access token is returned in the body and kept in memory by the page. */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
  private static final String COOKIE = "refresh_token";
  private final AuthService svc; private final PasswordResetService resets;
  private final boolean secure; private final String sameSite;

  public AuthController(AuthService svc, PasswordResetService resets,
                        @Value("${app.cookie-secure:false}") boolean secure, @Value("${app.cookie-samesite:Strict}") String sameSite) {
    this.svc = svc; this.resets = resets; this.secure = secure; this.sameSite = sameSite;
  }

  private ResponseCookie.ResponseCookieBuilder cookie(String value) {
    return ResponseCookie.from(COOKIE, value).httpOnly(true).secure(secure).sameSite(sameSite).path("/api/v1/auth");
  }
  private ResponseEntity<SessionOut> session(AuthOut a) {
    return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie(a.refreshToken()).maxAge(Duration.ofDays(14)).build().toString())
        .body(new SessionOut(a.accessToken(), a.email()));
  }

  @PostMapping("/register") public ResponseEntity<SessionOut> register(@Valid @RequestBody AuthIn in) { return session(svc.register(in)); }
  @PostMapping("/login") public ResponseEntity<SessionOut> login(@Valid @RequestBody LoginIn in) { return session(svc.login(in)); }

  @PostMapping("/refresh")
  public ResponseEntity<SessionOut> refresh(@CookieValue(name = COOKIE, required = false) String raw) {
    if (raw == null || raw.isBlank()) throw ApiException.unauthorized("No session");
    return session(svc.refresh(raw));
  }

  @PostMapping("/logout")
  public ResponseEntity<Void> logout(@CookieValue(name = COOKIE, required = false) String raw) {
    if (raw != null && !raw.isBlank()) svc.logout(raw);
    return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE, cookie("").maxAge(0).build().toString()).build();
  }

  @PostMapping("/forgot") @ResponseStatus(HttpStatus.NO_CONTENT)
  public void forgot(@Valid @RequestBody ForgotIn in) { resets.request(in.email()); }

  @PostMapping("/reset") @ResponseStatus(HttpStatus.NO_CONTENT)
  public void reset(@Valid @RequestBody ResetIn in) { resets.reset(in.token(), in.newPassword()); }
}
