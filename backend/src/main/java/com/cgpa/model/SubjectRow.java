package com.cgpa.model;
import jakarta.persistence.*;
@Entity @Table(name = "subject_row")
public class SubjectRow {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
  public String name, code, grade;
  public double credits, gp;
}
