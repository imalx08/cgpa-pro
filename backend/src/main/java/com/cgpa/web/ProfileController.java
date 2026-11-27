package com.cgpa.web;
import com.cgpa.model.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {
  public record P(String email, String name, String degree, String branch, String scale, Double target, String backlogRule) {}
  public record Pw(String oldPassword, String newPassword) {}
  private final UserRepo users; private final PasswordEncoder enc;
  public ProfileController(UserRepo users, PasswordEncoder enc) { this.users = users; this.enc = enc; }

  private User me(Authentication a) {
    return users.findById((Long) a.getPrincipal()).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
  }
  private P dto(User u) { return new P(u.email, u.name, u.degree, u.branch, u.scale, u.target, u.backlogRule); }

  @GetMapping public P get(Authentication a) { return dto(me(a)); }

  @PutMapping public P put(@RequestBody P p, Authentication a) {
    var u = me(a);
    u.name = p.name(); u.degree = p.degree(); u.branch = p.branch();
    if (p.scale() != null) u.scale = p.scale();
    if (p.target() != null) u.target = p.target();
    if (p.backlogRule() != null) u.backlogRule = p.backlogRule();
    return dto(users.save(u));
  }

  @PutMapping("/password") public void password(@RequestBody Pw p, Authentication a) {
    var u = me(a);
    if (p.oldPassword() == null || !enc.matches(p.oldPassword(), u.passwordHash))
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Current password is wrong");
    if (p.newPassword() == null || p.newPassword().length() < 6)
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "New password needs 6+ characters");
    u.passwordHash = enc.encode(p.newPassword()); users.save(u);
  }
}
