package com.cgpa.dto;
import java.util.List;
public class Dto {
  public record Subject(String name, String code, double credits, double gp) {}
  public record Req(double prevCgpa, double prevCredits, double targetCgpa, double remainingCredits,
                    double minGp, double maxGp, List<Subject> subjects) {}
  public record Res(double sgpa, double cgpa, double totalCredits, double requiredSgpa, boolean achievable,
                    double bestCase, double worstCase, double predictedFinal, double progress, double perfectCgpa) {}
  public record SemRow(Long id, String name, double sgpa, double credits, double cgpa) {}
  public record Summary(List<SemRow> semesters, double cgpa, double credits,
                        String best, double bestSgpa, String lowest, double lowestSgpa) {}
}
