package com.cgpa.web;
import com.cgpa.dto.Api.*;
import com.cgpa.service.BacklogService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/backlogs")
public class BacklogController {
  private final BacklogService svc;
  public BacklogController(BacklogService svc) { this.svc = svc; }
  @GetMapping public List<BacklogOut> list(Authentication a) { return svc.list(ApiSupport.uid(a)); }
  @PostMapping @ResponseStatus(HttpStatus.CREATED)
  public BacklogOut create(@Valid @RequestBody BacklogIn in, Authentication a) { return svc.create(ApiSupport.uid(a), in); }
  @PutMapping("/{id}")
  public BacklogOut update(@PathVariable Long id, @Valid @RequestBody BacklogIn in, Authentication a) { return svc.update(ApiSupport.uid(a), id, in); }
  @PostMapping("/{id}/clear")
  public BacklogOut clear(@PathVariable Long id, @Valid @RequestBody ClearIn in, Authentication a) { return svc.clear(ApiSupport.uid(a), id, in); }
  @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id, Authentication a) { svc.delete(ApiSupport.uid(a), id); }
}
