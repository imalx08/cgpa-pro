package com.cgpa.dto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import java.util.Map;

/** Request/response objects for /api/v1. Entities are never exposed directly. */
public class Api {
  public record SubjectIn(@NotBlank @Size(max = 120) String name, @Size(max = 30) String code,
                          @NotNull @DecimalMin("0.0") @DecimalMax("30.0") Double credits,
                          @NotBlank @Size(max = 10) String grade) {}
  public record SemesterIn(@NotBlank @Size(max = 100) String name,
                           @NotEmpty @Size(max = 30) @Valid List<SubjectIn> subjects) {}
  public record SubjectOut(Long id, String name, String code, double credits, String grade, double gp) {}
  public record SemesterOut(Long id, String name, List<SubjectOut> subjects) {}
  public record SubjectView(Long id, Long semesterId, String semesterName, String name, String code,
                            double credits, String grade, double gp) {}

  public record BacklogIn(@NotBlank @Size(max = 120) String subject, @Size(max = 30) String code,
                          @NotNull @DecimalMin("0.0") @DecimalMax("30.0") Double credits,
                          @Min(1) @Max(20) int attempts,
                          @NotBlank @Pattern(regexp = "pending|cleared") String status,
                          @DecimalMin("0.0") double failGp, @Size(max = 10) String clearedGrade,
                          @DecimalMin("0.0") double clearedGp, Long subjectId) {}
  public record BacklogOut(Long id, String subject, String code, double credits, int attempts, String status,
                           double failGp, String clearedGrade, double clearedGp, Long subjectId) {}

  public record ProfileIn(@Size(max = 100) String name, @Size(max = 100) String degree, @Size(max = 100) String branch,
                          @Size(max = 60) String scale, @DecimalMin("0.0") @DecimalMax("100.0") Double target,
                          @Pattern(regexp = "replace|both") String backlogRule,
                          @DecimalMin("0.0") @DecimalMax("1000.0") Double requiredCredits,
                          Boolean countFailedCredits, @DecimalMin("0.0") @DecimalMax("100.0") Double passPoints) {}
  public record ProfileOut(String email, String name, String degree, String branch, String scale, Double target,
                           String backlogRule, Double requiredCredits, Boolean countFailedCredits, Double passPoints,
                           Map<String, Double> grades) {}
  public record PasswordIn(@NotBlank String oldPassword, @NotBlank @Size(min = 6, max = 100) String newPassword) {}

  public record ScaleIn(@NotBlank @Size(max = 40) String name, @NotEmpty Map<String, Double> points) {}
  public record ScaleOut(Long id, String name, Map<String, Double> points, boolean builtIn) {}

  public record AuthIn(@NotBlank @Email @Size(max = 200) String email, @NotBlank @Size(min = 6, max = 100) String password) {}
  public record LoginIn(@NotBlank String email, @NotBlank String password) {}
  public record RefreshIn(@NotBlank String refreshToken) {}
  public record AuthOut(String accessToken, String refreshToken, String email) {}

  public record ClearIn(@NotBlank @Size(max = 10) String grade, Long semesterId) {}
  public record RecalcOut(int updated, int unchanged, List<String> skipped) {}

  public record SessionOut(String accessToken, String email) {}
  public record ForgotIn(@NotBlank @Email @Size(max = 200) String email) {}
  public record ResetIn(@NotBlank String token, @NotBlank @Size(min = 6, max = 100) String newPassword) {}
  public record ShareOut(boolean enabled, String token) {}
  public record PublicOut(String name, String degree, String branch, Dto.Summary summary) {}

  public record SubjectStat(String name, double avgGp, double credits, int attempts) {}
  public record GradeCount(String grade, int count) {}
  public record CreditProgress(double attempted, double earned, double required, double percent) {}
  public record Analytics(Dto.Summary summary, List<SubjectStat> subjects, List<GradeCount> grades,
                          CreditProgress credits, String headline) {}
}
