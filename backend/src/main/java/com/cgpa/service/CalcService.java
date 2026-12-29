package com.cgpa.service;
import com.cgpa.dto.Dto.*;
import org.springframework.stereotype.Service;
import com.cgpa.model.Semester;
import java.util.ArrayList;
import java.util.List;

@Service
public class CalcService {
  public double sgpa(List<Subject> s) {
    double c = 0, p = 0;
    for (var x : s) { c += x.credits(); p += x.credits() * x.gp(); }
    return c == 0 ? 0 : p / c;
  }
  /** Weighted average of old and new points; all credits counted (no repeat rules). */
  public double merge(double cg, double cr, double addPoints, double addCredits) {
    double t = cr + addCredits;
    return t == 0 ? 0 : (cg * cr + addPoints) / t;
  }
  public double requiredSgpa(double cg, double cr, double target, double remCr) {
    return remCr <= 0 ? 0 : (target * (cr + remCr) - cg * cr) / remCr;
  }
  public Res analyze(Req r) {
    var all = r.subjects() == null ? List.<Subject>of() : r.subjects();
    boolean countFailed = r.countFailed() == null || r.countFailed();
    double passGp = r.passGp() == null ? 1.0 : r.passGp();
    var subs = countFailed ? all : all.stream().filter(x -> x.gp() >= passGp).toList();
    double sg = sgpa(subs), cur = 0, pts = 0;
    for (var x : subs) { cur += x.credits(); pts += x.credits() * x.gp(); }
    double cg = merge(r.prevCgpa(), r.prevCredits(), pts, cur), done = r.prevCredits() + cur;
    double rem = r.remainingCredits();
    double req = requiredSgpa(cg, done, r.targetCgpa(), rem);
    double best = merge(cg, done, rem * r.maxGp(), rem), worst = merge(cg, done, rem * r.minGp(), rem);
    double pred = merge(cg, done, rem * sg, rem);
    double prog = r.targetCgpa() <= 0 ? 0 : Math.min(100, 100 * cg / r.targetCgpa());
    // CGPA if every current and remaining credit earned the top grade point
    double perfect = merge(r.prevCgpa(), r.prevCredits(), (cur + rem) * r.maxGp(), cur + rem);
    return new Res(sg, cg, done, req, req <= r.maxGp(), best, worst, pred, prog, perfect);
  }

  /** Per-semester SGPA, running CGPA (credit-weighted) and best/lowest semester. */
  public Summary summarize(List<Semester> list) { return summarize(list, CreditRules.DEFAULT); }

  public Summary summarize(List<Semester> list, CreditRules rules) {
    List<SemRow> rows = new ArrayList<>();
    double pts = 0, cr = 0; SemRow best = null, low = null;
    for (var s : list) {
      double c = 0, p = 0;
      for (var x : s.subjects) if (rules.countFailed() || x.gp >= rules.passGp()) { c += x.credits; p += x.credits * x.gp; }
      if (c == 0) continue;
      pts += p; cr += c;
      var row = new SemRow(s.id, s.name, p / c, c, pts / cr);
      rows.add(row);
      if (best == null || row.sgpa() > best.sgpa()) best = row;
      if (low == null || row.sgpa() < low.sgpa()) low = row;
    }
    return new Summary(rows, cr == 0 ? 0 : pts / cr, cr, best == null ? "" : best.name(), best == null ? 0 : best.sgpa(),
        low == null ? "" : low.name(), low == null ? 0 : low.sgpa());
  }
}
