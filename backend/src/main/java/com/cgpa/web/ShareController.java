package com.cgpa.web;
import com.cgpa.dto.Api.*;
import com.cgpa.service.ShareService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class ShareController {
  private final ShareService svc;
  public ShareController(ShareService svc) { this.svc = svc; }
  @GetMapping("/share") public ShareOut status(Authentication a) { return svc.status(ApiSupport.uid(a)); }
  @PostMapping("/share") public ShareOut enable(Authentication a) { return svc.enable(ApiSupport.uid(a)); }
  @DeleteMapping("/share") @ResponseStatus(HttpStatus.NO_CONTENT)
  public void disable(Authentication a) { svc.disable(ApiSupport.uid(a)); }
  /** Public, no login. */
  @GetMapping("/public/{token}") public PublicOut publicView(@PathVariable String token) { return svc.publicView(token); }
}
