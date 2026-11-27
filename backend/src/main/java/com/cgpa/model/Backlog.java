package com.cgpa.model;
import jakarta.persistence.*;
@Entity
public class Backlog {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
  public Long userId;
  public String subject, code, clearedGrade;
  public String status = "pending";
  public double credits, failGp, clearedGp;
  public int attempts = 1;
}
