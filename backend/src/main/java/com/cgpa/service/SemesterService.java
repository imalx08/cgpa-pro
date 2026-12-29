package com.cgpa.service;
import com.cgpa.dto.Api.*;
import com.cgpa.exception.ApiException;
import com.cgpa.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class SemesterService {
  private static final Logger log = LoggerFactory.getLogger(SemesterService.class);
  private final SemesterRepo repo; private final UserRepo users; private final ScaleService scales;
  public SemesterService(SemesterRepo repo, UserRepo users, ScaleService scales) {
    this.repo = repo; this.users = users; this.scales = scales;
  }

  private SemesterOut out(Semester s) {
    return new SemesterOut(s.id, s.name,
        s.subjects.stream().map(x -> new SubjectOut(x.id, x.name, x.code, x.credits, x.grade, x.gp)).toList());
  }
  private Semester owned(Long uid, Long id) {
    return repo.findById(id).filter(s -> uid.equals(s.userId)).orElseThrow(() -> ApiException.notFound("Semester not found"));
  }

  /** Grade points are always computed here from the student's grading system, never trusted from the client. */
  private void fill(Semester s, Long uid, SemesterIn in) {
    var user = users.findById(uid).orElseThrow(() -> ApiException.unauthorized("Unknown user"));
    var scale = scales.resolve(uid, user.scale);
    Set<String> names = new HashSet<>(), codes = new HashSet<>();
    s.name = in.name().trim();
    s.subjects.clear();
    for (var x : in.subjects()) {
      Double gp = scale.get(x.grade());
      if (gp == null) throw ApiException.bad("Grade '" + x.grade() + "' is not in your grading system (" + user.scale + ")");
      if (!names.add(x.name().trim().toLowerCase())) throw ApiException.bad("Duplicate subject: " + x.name().trim());
      String code = x.code() == null ? "" : x.code().trim();
      if (!code.isEmpty() && !codes.add(code.toLowerCase())) throw ApiException.bad("Duplicate subject code: " + code);
      var r = new SubjectRow();
      r.name = x.name().trim(); r.code = code; r.credits = x.credits(); r.grade = x.grade(); r.gp = gp;
      s.subjects.add(r);
    }
  }

  @Transactional(readOnly = true)
  public Page<SemesterOut> page(Long uid, Pageable p) { return repo.findByUserId(uid, p).map(this::out); }

  @Transactional(readOnly = true)
  public SemesterOut get(Long uid, Long id) { return out(owned(uid, id)); }

  @Transactional
  public SemesterOut create(Long uid, SemesterIn in) {
    var s = new Semester(); s.userId = uid;
    fill(s, uid, in);
    repo.save(s);
    log.info("semester.created userId={} semesterId={} subjects={}", uid, s.id, s.subjects.size());
    return out(s);
  }

  @Transactional
  public SemesterOut update(Long uid, Long id, SemesterIn in) {
    var s = owned(uid, id);
    fill(s, uid, in);
    repo.save(s);
    log.info("semester.updated userId={} semesterId={}", uid, id);
    return out(s);
  }

  @Transactional
  public void delete(Long uid, Long id) {
    repo.delete(owned(uid, id));
    log.info("semester.deleted userId={} semesterId={}", uid, id);
  }

  /** Flat, paged list of every subject across semesters (sort: name, code, credits, grade, gp, semester). */
  @Transactional(readOnly = true)
  public Page<SubjectView> subjects(Long uid, Pageable p) {
    List<SubjectView> all = new ArrayList<>();
    for (var s : repo.findByUserIdOrderByIdAsc(uid))
      for (var x : s.subjects) all.add(new SubjectView(x.id, s.id, s.name, x.name, x.code, x.credits, x.grade, x.gp));
    Comparator<SubjectView> cmp = null;
    for (var o : p.getSort()) {
      Comparator<SubjectView> c = switch (o.getProperty()) {
        case "name" -> Comparator.comparing((SubjectView v) -> v.name().toLowerCase());
        case "code" -> Comparator.comparing((SubjectView v) -> v.code() == null ? "" : v.code().toLowerCase());
        case "credits" -> Comparator.comparingDouble(SubjectView::credits);
        case "grade" -> Comparator.comparing(SubjectView::grade);
        case "gp" -> Comparator.comparingDouble(SubjectView::gp);
        case "semester" -> Comparator.comparing((SubjectView v) -> v.semesterName().toLowerCase());
        default -> throw ApiException.bad("Cannot sort subjects by '" + o.getProperty() + "'");
      };
      if (o.isDescending()) c = c.reversed();
      cmp = cmp == null ? c : cmp.thenComparing(c);
    }
    if (cmp != null) all.sort(cmp);
    int from = (int) Math.min(p.getOffset(), all.size());
    int to = Math.min(from + p.getPageSize(), all.size());
    return new PageImpl<>(all.subList(from, to), p, all.size());
  }

  /** Re-reads every grade label against the current grading system and refreshes the stored grade points. */
  @Transactional
  public RecalcOut recalculate(Long uid) {
    var user = users.findById(uid).orElseThrow(() -> ApiException.unauthorized("Unknown user"));
    var scale = scales.resolve(uid, user.scale);
    int updated = 0, unchanged = 0;
    List<String> skipped = new ArrayList<>();
    for (var s : repo.findByUserIdOrderByIdAsc(uid)) {
      for (var x : s.subjects) {
        Double gp = scale.get(x.grade);
        if (gp == null) skipped.add(s.name + ": " + x.name + " (" + x.grade + ")");
        else if (Double.compare(gp, x.gp) != 0) { x.gp = gp; updated++; }
        else unchanged++;
      }
      repo.save(s);
    }
    log.info("semester.recalculated userId={} updated={} skipped={}", uid, updated, skipped.size());
    return new RecalcOut(updated, unchanged, skipped);
  }
}
