package com.cgpa.service;
import com.cgpa.dto.Api.*;
import com.cgpa.exception.ApiException;
import com.cgpa.model.*;
import com.cgpa.security.TokenService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class AuthService {
  private static final Logger log = LoggerFactory.getLogger(AuthService.class);
  private final UserRepo users; private final RefreshTokenRepo refresh;
  private final PasswordEncoder enc; private final TokenService tokens;
  public AuthService(UserRepo users, RefreshTokenRepo refresh, PasswordEncoder enc, TokenService tokens) {
    this.users = users; this.refresh = refresh; this.enc = enc; this.tokens = tokens;
  }

  private static String norm(String e) { return e == null ? "" : e.trim().toLowerCase(); }

  @Transactional
  public AuthOut register(AuthIn in) {
    String email = norm(in.email());
    if (users.findByEmail(email).isPresent()) throw ApiException.conflict("That email is already registered");
    var u = new User(); u.email = email; u.passwordHash = enc.encode(in.password());
    users.save(u);
    log.info("auth.registered userId={}", u.id);
    return issue(u);
  }

  @Transactional
  public AuthOut login(LoginIn in) {
    var u = users.findByEmail(norm(in.email())).filter(x -> enc.matches(in.password(), x.passwordHash)).orElse(null);
    if (u == null) { log.warn("auth.login.failed"); throw ApiException.unauthorized("Wrong email or password"); }
    log.info("auth.login userId={}", u.id);
    return issue(u);
  }

  /** Rotates the refresh token. Re-using an already used token revokes every session of that user. */
  @Transactional(noRollbackFor = ApiException.class)
  public AuthOut refresh(String raw) {
    var t = refresh.findByTokenHash(TokenService.hash(raw)).orElseThrow(() -> ApiException.unauthorized("Invalid refresh token"));
    if (t.revoked) {
      refresh.revokeAll(t.userId);
      log.warn("auth.refresh.reuse userId={}", t.userId);
      throw ApiException.unauthorized("Refresh token already used");
    }
    if (t.expiresAt < Instant.now().getEpochSecond()) throw ApiException.unauthorized("Refresh token expired");
    t.revoked = true; refresh.save(t);
    var u = users.findById(t.userId).orElseThrow(() -> ApiException.unauthorized("Unknown user"));
    return issue(u);
  }

  @Transactional
  public void logout(String raw) {
    refresh.findByTokenHash(TokenService.hash(raw)).ifPresent(t -> { t.revoked = true; refresh.save(t); });
  }

  private AuthOut issue(User u) {
    String raw = tokens.newRefreshToken();
    var t = new RefreshToken();
    t.userId = u.id; t.tokenHash = TokenService.hash(raw);
    t.expiresAt = Instant.now().plus(14, ChronoUnit.DAYS).getEpochSecond();
    refresh.save(t);
    return new AuthOut(tokens.access(u.id), raw, u.email);
  }
}
