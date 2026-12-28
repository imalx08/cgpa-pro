package com.cgpa.web;
import com.cgpa.dto.Api.Analytics;
import com.cgpa.dto.Dto.Summary;
import com.cgpa.model.SemesterRepo;
import com.cgpa.service.AnalyticsService;
import com.cgpa.service.CalcService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class AnalyticsController {
  private final AnalyticsService analytics; private final CalcService calc; private final SemesterRepo repo;
  public AnalyticsController(AnalyticsService analytics, CalcService calc, SemesterRepo repo) {
    this.analytics = analytics; this.calc = calc; this.repo = repo;
  }
  @GetMapping("/summary") public Summary summary(Authentication a) {
    return calc.summarize(repo.findByUserIdOrderByIdAsc(ApiSupport.uid(a)));
  }
  @GetMapping("/analytics") public Analytics analytics(Authentication a) { return analytics.build(ApiSupport.uid(a)); }
}
