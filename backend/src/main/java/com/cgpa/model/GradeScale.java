package com.cgpa.model;
import jakarta.persistence.*;
@Entity @Table(name = "grade_scale")
public class GradeScale {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
  public Long userId;
  public String name;
  public String points;   // "O:10.0,A+:9.0"
}
