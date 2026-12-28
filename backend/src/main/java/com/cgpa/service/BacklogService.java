package com.cgpa.service;
import com.cgpa.dto.Api.*;
import com.cgpa.exception.ApiException;
import com.cgpa.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class BacklogService {
  private static final Logger log = LoggerFactory.getLogger(BacklogService.class);
  private final BacklogRepo repo;
  public BacklogService(BacklogRepo repo) { this.repo = repo; }

  private BacklogOut out(Backlog b) {
    return new BacklogOut(b.id, b.subject, b.code, b.credits, b.attempts, b.status, b.failGp, b.clearedGrade, b.clearedGp);
  }
  private void copy(Backlog b, BacklogIn in) {
    b.subject = in.subject().trim(); b.code = in.code() == null ? "" : in.code().trim();
    b.credits = in.credits(); b.attempts = in.attempts(); b.status = in.status();
    b.failGp = in.failGp(); b.clearedGrade = in.clearedGrade(); b.clearedGp = in.clearedGp();
  }
  private Backlog owned(Long uid, Long id) {
    return repo.findById(id).filter(b -> uid.equals(b.userId)).orElseThrow(() -> ApiException.notFound("Backlog not found"));
  }

  @Transactional(readOnly = true)
  public List<BacklogOut> list(Long uid) { return repo.findByUserIdOrderByIdAsc(uid).stream().map(this::out).toList(); }

  @Transactional
  public BacklogOut create(Long uid, BacklogIn in) {
    var b = new Backlog(); b.userId = uid; copy(b, in); repo.save(b);
    log.info("backlog.created userId={} backlogId={}", uid, b.id);
    return out(b);
  }
  @Transactional
  public BacklogOut update(Long uid, Long id, BacklogIn in) {
    var b = owned(uid, id); copy(b, in); repo.save(b);
    return out(b);
  }
  @Transactional
  public void delete(Long uid, Long id) { repo.delete(owned(uid, id)); }
}
