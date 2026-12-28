package com.cgpa.web;
import com.cgpa.dto.Api.*;
import com.cgpa.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
  private final AuthService svc;
  public AuthController(AuthService svc) { this.svc = svc; }
  @PostMapping("/register") public AuthOut register(@Valid @RequestBody AuthIn in) { return svc.register(in); }
  @PostMapping("/login") public AuthOut login(@Valid @RequestBody LoginIn in) { return svc.login(in); }
  @PostMapping("/refresh") public AuthOut refresh(@Valid @RequestBody RefreshIn in) { return svc.refresh(in.refreshToken()); }
  @PostMapping("/logout") @ResponseStatus(HttpStatus.NO_CONTENT)
  public void logout(@Valid @RequestBody RefreshIn in) { svc.logout(in.refreshToken()); }
}
