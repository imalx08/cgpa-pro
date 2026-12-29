package com.cgpa.web;
import com.cgpa.dto.Api.*;
import com.cgpa.service.SemesterService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class SemesterController {
  private final SemesterService svc;
  public SemesterController(SemesterService svc) { this.svc = svc; }

  /** Optional paging: ?page=0&size=20&sort=name,asc. The total count is returned in the X-Total-Count header. */
  @GetMapping("/semesters")
  public ResponseEntity<List<SemesterOut>> list(Authentication a, @PageableDefault(size = 200, sort = "id") Pageable p) {
    Page<SemesterOut> page = svc.page(ApiSupport.uid(a), p);
    return ResponseEntity.ok().header("X-Total-Count", String.valueOf(page.getTotalElements())).body(page.getContent());
  }
  @GetMapping("/semesters/{id}") public SemesterOut get(@PathVariable Long id, Authentication a) { return svc.get(ApiSupport.uid(a), id); }
  @PostMapping("/semesters") @ResponseStatus(HttpStatus.CREATED)
  public SemesterOut create(@Valid @RequestBody SemesterIn in, Authentication a) { return svc.create(ApiSupport.uid(a), in); }
  @PutMapping("/semesters/{id}")
  public SemesterOut update(@PathVariable Long id, @Valid @RequestBody SemesterIn in, Authentication a) { return svc.update(ApiSupport.uid(a), id, in); }
  @DeleteMapping("/semesters/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id, Authentication a) { svc.delete(ApiSupport.uid(a), id); }

  @PostMapping("/semesters/recalculate")
  public RecalcOut recalculate(Authentication a) { return svc.recalculate(ApiSupport.uid(a)); }

  @GetMapping("/subjects")
  public ResponseEntity<List<SubjectView>> subjects(Authentication a, @PageableDefault(size = 50, sort = "name") Pageable p) {
    Page<SubjectView> page = svc.subjects(ApiSupport.uid(a), p);
    return ResponseEntity.ok().header("X-Total-Count", String.valueOf(page.getTotalElements())).body(page.getContent());
  }
}
