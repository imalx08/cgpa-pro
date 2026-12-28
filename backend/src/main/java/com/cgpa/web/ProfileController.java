package com.cgpa.web;
import com.cgpa.dto.Api.*;
import com.cgpa.service.ProfileService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/profile")
public class ProfileController {
  private final ProfileService svc;
  public ProfileController(ProfileService svc) { this.svc = svc; }
  @GetMapping public ProfileOut get(Authentication a) { return svc.get(ApiSupport.uid(a)); }
  @PutMapping public ProfileOut update(@Valid @RequestBody ProfileIn in, Authentication a) { return svc.update(ApiSupport.uid(a), in); }
  @PutMapping("/password") @ResponseStatus(HttpStatus.NO_CONTENT)
  public void password(@Valid @RequestBody PasswordIn in, Authentication a) { svc.changePassword(ApiSupport.uid(a), in); }
}
