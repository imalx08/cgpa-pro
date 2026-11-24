package com.cgpa.web;
import com.cgpa.model.*;
import com.cgpa.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
  public record Cred(String email, String password) {}
  public record Tok(String token, String email) {}
  private final UserRepo users; private final PasswordEncoder enc; private final JwtService jwt;
  public AuthController(UserRepo users, PasswordEncoder enc, JwtService jwt) { this.users = users; this.enc = enc; this.jwt = jwt; }

  private static String norm(String e) { return e == null ? "" : e.trim().toLowerCase(); }

  @PostMapping("/register")
  public Tok register(@RequestBody Cred c) {
    String e = norm(c.email());
    if (!e.contains("@") || c.password() == null || c.password().length() < 6)
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter a valid email and a password of 6+ characters");
    if (users.findByEmail(e).isPresent())
      throw new ResponseStatusException(HttpStatus.CONFLICT, "That email is already registered");
    var u = new User(); u.email = e; u.passwordHash = enc.encode(c.password());
    users.save(u);
    return new Tok(jwt.create(u.id), e);
  }

  @PostMapping("/login")
  public Tok login(@RequestBody Cred c) {
    String e = norm(c.email());
    var u = users.findByEmail(e).filter(x -> enc.matches(c.password() == null ? "" : c.password(), x.passwordHash))
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Wrong email or password"));
    return new Tok(jwt.create(u.id), e);
  }
}
