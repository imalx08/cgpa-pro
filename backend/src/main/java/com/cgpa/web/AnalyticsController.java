package com.cgpa.web;
import com.cgpa.dto.Api.Analytics;
import com.cgpa.dto.Dto.Summary;
import com.cgpa.service.AnalyticsService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class AnalyticsController {
  private final AnalyticsService analytics;
  public AnalyticsController(AnalyticsService analytics) { this.analytics = analytics; }
  @GetMapping("/summary") public Summary summary(Authentication a) { return analytics.summary(ApiSupport.uid(a)); }
  @GetMapping("/analytics") public Analytics analytics(Authentication a) { return analytics.build(ApiSupport.uid(a)); }
}
