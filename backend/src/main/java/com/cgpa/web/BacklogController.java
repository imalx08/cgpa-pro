package com.cgpa.web;
import com.cgpa.model.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@RestController
@RequestMapping("/api/backlogs")
public class BacklogController {
  private final BacklogRepo repo;
  public BacklogController(BacklogRepo repo) { this.repo = repo; }
  private static Long uid(Authentication a) { return (Long) a.getPrincipal(); }

  @GetMapping public List<Backlog> list(Authentication a) { return repo.findByUserIdOrderByIdAsc(uid(a)); }

  @PostMapping public Backlog create(@RequestBody Backlog b, Authentication a) {
    b.id = null; b.userId = uid(a); return repo.save(b);
  }
  @PutMapping("/{id}") public Backlog update(@PathVariable Long id, @RequestBody Backlog in, Authentication a) {
    var b = repo.findById(id).filter(x -> uid(a).equals(x.userId))
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Backlog not found"));
    b.subject = in.subject; b.code = in.code; b.credits = in.credits; b.attempts = in.attempts;
    b.status = in.status; b.failGp = in.failGp; b.clearedGrade = in.clearedGrade; b.clearedGp = in.clearedGp;
    return repo.save(b);
  }
  @DeleteMapping("/{id}") public void delete(@PathVariable Long id, Authentication a) {
    repo.findById(id).filter(x -> uid(a).equals(x.userId)).ifPresent(repo::delete);
  }
}
