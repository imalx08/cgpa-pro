package com.cgpa.web;
import com.cgpa.dto.Api.*;
import com.cgpa.service.ScaleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/scales")
public class ScaleController {
  private final ScaleService svc;
  public ScaleController(ScaleService svc) { this.svc = svc; }
  @GetMapping public List<ScaleOut> list(Authentication a) { return svc.list(ApiSupport.uid(a)); }
  @PostMapping @ResponseStatus(HttpStatus.CREATED)
  public ScaleOut create(@Valid @RequestBody ScaleIn in, Authentication a) { return svc.create(ApiSupport.uid(a), in); }
  @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id, Authentication a) { svc.delete(ApiSupport.uid(a), id); }
}
