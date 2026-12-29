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
  private final BacklogRepo repo; private final SemesterRepo semesters;
  private final UserRepo users; private final ScaleService scales;
  public BacklogService(BacklogRepo repo, SemesterRepo semesters, UserRepo users, ScaleService scales) {
    this.repo = repo; this.semesters = semesters; this.users = users; this.scales = scales;
  }

  private BacklogOut out(Backlog b) {
    return new BacklogOut(b.id, b.subject, b.code, b.credits, b.attempts, b.status, b.failGp, b.clearedGrade, b.clearedGp, b.subjectId);
  }
  private void copy(Backlog b, BacklogIn in) {
    b.subject = in.subject().trim(); b.code = in.code() == null ? "" : in.code().trim();
    b.credits = in.credits(); b.attempts = in.attempts(); b.status = in.status();
    b.failGp = in.failGp(); b.clearedGrade = in.clearedGrade(); b.clearedGp = in.clearedGp();
  }
  private Backlog owned(Long uid, Long id) {
    return repo.findById(id).filter(b -> uid.equals(b.userId)).orElseThrow(() -> ApiException.notFound("Backlog not found"));
  }
  private void link(Backlog b, Long uid, Long subjectId) {
    if (subjectId != null && semesters.findBySubjectIdAndUser(subjectId, uid).isEmpty())
      throw ApiException.bad("That subject does not exist in your semesters");
    b.subjectId = subjectId;
  }

  @Transactional(readOnly = true)
  public List<BacklogOut> list(Long uid) { return repo.findByUserIdOrderByIdAsc(uid).stream().map(this::out).toList(); }

  @Transactional
  public BacklogOut create(Long uid, BacklogIn in) {
    var b = new Backlog(); b.userId = uid; copy(b, in); link(b, uid, in.subjectId()); repo.save(b);
    log.info("backlog.created userId={} backlogId={}", uid, b.id);
    return out(b);
  }

  @Transactional
  public BacklogOut update(Long uid, Long id, BacklogIn in) {
    var b = owned(uid, id); copy(b, in);
    if (in.subjectId() != null && !in.subjectId().equals(b.subjectId)) link(b, uid, in.subjectId());
    repo.save(b);
    return out(b);
  }

  /**
   * Records a passing attempt. Rule "replace": the failed subject's grade is overwritten, so CGPA updates.
   * Rule "both": the retake is added as a new subject (default: latest semester) and both attempts count.
   */
  @Transactional
  public BacklogOut clear(Long uid, Long id, ClearIn in) {
    var b = owned(uid, id);
    if ("cleared".equals(b.status)) throw ApiException.bad("This backlog is already cleared");
    var user = users.findById(uid).orElseThrow(() -> ApiException.unauthorized("Unknown user"));
    Double gp = scales.resolve(uid, user.scale).get(in.grade());
    if (gp == null) throw ApiException.bad("Grade '" + in.grade() + "' is not in your grading system");

    if ("both".equals(user.backlogRule)) {
      Semester target = in.semesterId() != null
          ? semesters.findById(in.semesterId()).filter(s -> uid.equals(s.userId)).orElseThrow(() -> ApiException.notFound("Semester not found"))
          : semesters.findByUserIdOrderByIdAsc(uid).stream().reduce((first, second) -> second)
              .orElseThrow(() -> ApiException.bad("Add a semester first so the retake has somewhere to go"));
      String name = b.subject + " (attempt " + (b.attempts + 1) + ")";
      if (target.subjects.stream().anyMatch(x -> x.name.equalsIgnoreCase(name)))
        throw ApiException.conflict("That retake is already recorded in " + target.name);
      var r = new SubjectRow();
      r.name = name; r.code = b.code == null ? "" : b.code; r.credits = b.credits; r.grade = in.grade(); r.gp = gp;
      target.subjects.add(r);
      semesters.save(target);
    } else {
      if (b.subjectId == null) throw ApiException.bad("This backlog is not linked to a subject. Edit the grade in Semesters instead.");
      var sem = semesters.findBySubjectIdAndUser(b.subjectId, uid).orElseThrow(() -> ApiException.notFound("The linked subject no longer exists"));
      for (var x : sem.subjects) if (b.subjectId.equals(x.id)) { x.grade = in.grade(); x.gp = gp; }
      semesters.save(sem);
    }
    b.status = "cleared"; b.clearedGrade = in.grade(); b.clearedGp = gp; b.attempts = b.attempts + 1;
    repo.save(b);
    log.info("backlog.cleared userId={} backlogId={} rule={}", uid, id, user.backlogRule);
    return out(b);
  }

  @Transactional
  public void delete(Long uid, Long id) { repo.delete(owned(uid, id)); }
}
