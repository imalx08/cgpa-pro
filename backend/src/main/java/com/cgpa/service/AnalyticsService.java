package com.cgpa.service;
import com.cgpa.dto.Api.*;
import com.cgpa.dto.Dto.CreditRules;
import com.cgpa.model.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

/** Read-only academic analytics: trend, subject performance, credit progress, grade mix and a summary line. */
@Service
public class AnalyticsService {
  private final SemesterRepo repo; private final UserRepo users; private final CalcService calc;
  public AnalyticsService(SemesterRepo repo, UserRepo users, CalcService calc) { this.repo = repo; this.users = users; this.calc = calc; }

  @Transactional(readOnly = true)
  public Analytics build(Long uid) {
    var sems = repo.findByUserIdOrderByIdAsc(uid);
    var rules = rules(uid);
    var summary = calc.summarize(sems, rules);
    Map<String, double[]> agg = new LinkedHashMap<>();   // key -> {points, credits, attempts}
    Map<String, String> label = new HashMap<>();
    Map<String, Integer> grades = new LinkedHashMap<>();
    double attempted = 0, earned = 0;
    for (var s : sems) for (var x : s.subjects) {
      String k = x.name.toLowerCase();
      label.putIfAbsent(k, x.name);
      double[] a = agg.computeIfAbsent(k, z -> new double[3]);
      a[0] += x.credits * x.gp; a[1] += x.credits; a[2]++;
      grades.merge(x.grade, 1, Integer::sum);
      attempted += x.credits;
      if (x.gp >= rules.passGp()) earned += x.credits;
    }
    List<SubjectStat> stats = agg.entrySet().stream().filter(e -> e.getValue()[1] > 0)
        .map(e -> new SubjectStat(label.get(e.getKey()), e.getValue()[0] / e.getValue()[1], e.getValue()[1], (int) e.getValue()[2]))
        .sorted(Comparator.comparingDouble(SubjectStat::avgGp).reversed()).toList();
    double required = users.findById(uid).map(u -> u.requiredCredits == null ? 160.0 : u.requiredCredits).orElse(160.0);
    double percent = required <= 0 ? 0 : Math.min(100, earned / required * 100);
    var gradeList = grades.entrySet().stream().map(e -> new GradeCount(e.getKey(), e.getValue())).toList();
    return new Analytics(summary, stats, gradeList, new CreditProgress(attempted, earned, required, percent), headline(summary, stats));
  }

  private static String headline(com.cgpa.dto.Dto.Summary s, List<SubjectStat> stats) {
    var rows = s.semesters();
    if (rows.isEmpty() || stats.isEmpty()) return "Add a semester to see your academic summary.";
    String trend = "";
    if (rows.size() > 1) {
      double d = rows.get(rows.size() - 1).sgpa() - rows.get(rows.size() - 2).sgpa();
      trend = Math.abs(d) < 0.05 ? " Your last two semesters were about the same."
          : d > 0 ? String.format(Locale.ROOT, " Your latest SGPA rose by %.2f.", d)
                  : String.format(Locale.ROOT, " Your latest SGPA dropped by %.2f.", -d);
    }
    return String.format(Locale.ROOT, "CGPA %.2f over %d semesters and %.0f credits. Strongest subject: %s. Needs attention: %s.%s",
        s.cgpa(), rows.size(), s.credits(), stats.get(0).name(), stats.get(stats.size() - 1).name(), trend);
  }

  private CreditRules rules(Long uid) {
    return users.findById(uid)
        .map(u -> new CreditRules(u.countFailedCredits == null || u.countFailedCredits, u.passPoints == null ? 1.0 : u.passPoints))
        .orElse(CreditRules.DEFAULT);
  }

  @Transactional(readOnly = true)
  public com.cgpa.dto.Dto.Summary summary(Long uid) {
    return calc.summarize(repo.findByUserIdOrderByIdAsc(uid), rules(uid));
  }
}
