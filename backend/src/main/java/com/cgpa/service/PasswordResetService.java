package com.cgpa.service;
import com.cgpa.exception.ApiException;
import com.cgpa.model.*;
import com.cgpa.security.TokenService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class PasswordResetService {
  private static final Logger log = LoggerFactory.getLogger(PasswordResetService.class);
  private static final String INVALID = "This reset link is invalid or has expired";
  private final UserRepo users; private final PasswordResetRepo resets; private final RefreshTokenRepo refresh;
  private final PasswordEncoder enc; private final TokenService tokens; private final MailService mail; private final String appUrl;

  public PasswordResetService(UserRepo users, PasswordResetRepo resets, RefreshTokenRepo refresh, PasswordEncoder enc,
                              TokenService tokens, MailService mail, @Value("${app.url:http://localhost:5173}") String appUrl) {
    this.users = users; this.resets = resets; this.refresh = refresh; this.enc = enc;
    this.tokens = tokens; this.mail = mail; this.appUrl = appUrl.replaceAll("/+$", "");
  }

  /** Always returns normally, so the caller cannot tell whether the email is registered. */
  @Transactional
  public void request(String email) {
    var u = users.findByEmail(email.trim().toLowerCase()).orElse(null);
    if (u == null) { log.info("auth.reset.unknown_email"); return; }
    resets.invalidateAll(u.id);
    String raw = tokens.newRefreshToken();   // 32 random bytes, URL-safe
    var r = new PasswordReset();
    r.userId = u.id; r.tokenHash = TokenService.hash(raw);
    r.expiresAt = Instant.now().plus(30, ChronoUnit.MINUTES).getEpochSecond();
    resets.save(r);
    mail.send(u.email, "Reset your CGPA Pro password",
        "Open this link to choose a new password (valid for 30 minutes):\n\n" + appUrl + "/#/reset/" + raw
            + "\n\nIf you did not ask for this, you can ignore this email.");
    log.info("auth.reset.requested userId={}", u.id);
  }

  @Transactional
  public void reset(String raw, String newPassword) {
    var r = resets.findByTokenHash(TokenService.hash(raw)).orElseThrow(() -> ApiException.bad(INVALID));
    if (r.used || r.expiresAt < Instant.now().getEpochSecond()) throw ApiException.bad(INVALID);
    var u = users.findById(r.userId).orElseThrow(() -> ApiException.bad(INVALID));
    u.passwordHash = enc.encode(newPassword);
    users.save(u);
    r.used = true; resets.save(r);
    refresh.revokeAll(u.id);   // every existing session must sign in again
    log.info("auth.reset.completed userId={}", u.id);
  }
}
