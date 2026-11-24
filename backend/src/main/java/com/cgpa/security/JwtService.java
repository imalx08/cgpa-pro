package com.cgpa.security;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtService {
  private final SecretKey key;
  public JwtService(@Value("${jwt.secret}") String secret) {
    this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
  }
  public String create(long userId) {
    return Jwts.builder().subject(String.valueOf(userId)).issuedAt(new Date())
        .expiration(new Date(System.currentTimeMillis() + 7L * 24 * 3600 * 1000)).signWith(key).compact();
  }
  /** Returns the user id, or null if the token is invalid or expired. */
  public Long parse(String token) {
    try {
      return Long.valueOf(Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload().getSubject());
    } catch (Exception e) { return null; }
  }
}
