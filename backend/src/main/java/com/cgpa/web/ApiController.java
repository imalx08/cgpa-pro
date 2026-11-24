package com.cgpa.web;
import com.cgpa.dto.Dto.*;
import com.cgpa.model.*;
import com.cgpa.service.CalcService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@RestController
@RequestMapping("/api")
public class ApiController {
  private final CalcService calc; private final SemesterRepo repo;
  public ApiController(CalcService calc, SemesterRepo repo) { this.calc = calc; this.repo = repo; }
  private static Long uid(Authentication a) { return (Long) a.getPrincipal(); }

  @PostMapping("/analyze") public Res analyze(@RequestBody Req r) { return calc.analyze(r); }

  @GetMapping("/semesters") public List<Semester> list(Authentication a) { return repo.findByUserIdOrderByIdAsc(uid(a)); }
  @GetMapping("/summary") public Summary summary(Authentication a) { return calc.summarize(list(a)); }

  @PostMapping("/semesters") public Semester create(@RequestBody Semester s, Authentication a) {
    s.id = null; s.userId = uid(a); s.subjects.forEach(x -> x.id = null);
    return repo.save(s);
  }
  @PutMapping("/semesters/{id}") public Semester update(@PathVariable Long id, @RequestBody Semester in, Authentication a) {
    var s = repo.findById(id).filter(x -> uid(a).equals(x.userId))
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Semester not found"));
    s.name = in.name; s.subjects.clear();
    in.subjects.forEach(x -> x.id = null); s.subjects.addAll(in.subjects);
    return repo.save(s);
  }
  @DeleteMapping("/semesters/{id}") public void delete(@PathVariable Long id, Authentication a) {
    repo.findById(id).filter(x -> uid(a).equals(x.userId)).ifPresent(repo::delete);
  }
}
