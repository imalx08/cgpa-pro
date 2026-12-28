package com.cgpa.security;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.HexFormat;

/** Short-lived signed access tokens plus opaque refresh tokens (only their SHA-256 hash is stored). */
@Service
public class TokenService {
  private static final Logger log = LoggerFactory.getLogger(TokenService.class);
  private static final String ISSUER = "cgpa-pro";
  private final SecretKey key;
  private final long accessMinutes;

  public TokenService(@Value("${jwt.secret:}") String secret, @Value("${jwt.access-minutes:15}") long accessMinutes) {
    byte[] k = secret.getBytes(StandardCharsets.UTF_8);
    if (k.length < 32) {
      log.warn("jwt.secret.missing generating a random secret for this run; set JWT_SECRET (32+ characters)");
      k = new byte[48];
      new SecureRandom().nextBytes(k);
    }
    this.key = Keys.hmacShaKeyFor(k);
    this.accessMinutes = accessMinutes;
  }

  public String access(long userId) {
    Instant now = Instant.now();
    return Jwts.builder().issuer(ISSUER).subject(String.valueOf(userId)).claim("typ", "access")
        .issuedAt(Date.from(now)).expiration(Date.from(now.plusSeconds(accessMinutes * 60))).signWith(key).compact();
  }

  /** Returns the user id, or null when the signature, expiry, issuer or token type is wrong. */
  public Long parseAccess(String token) {
    try {
      var claims = Jwts.parser().verifyWith(key).requireIssuer(ISSUER).require("typ", "access")
          .build().parseSignedClaims(token).getPayload();
      return Long.valueOf(claims.getSubject());
    } catch (Exception e) { return null; }
  }

  public String newRefreshToken() {
    byte[] b = new byte[32];
    new SecureRandom().nextBytes(b);
    return Base64.getUrlEncoder().withoutPadding().encodeToString(b);
  }

  public static String hash(String raw) {
    try {
      return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8)));
    } catch (NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
  }
}
