package com.cgpa.model;
import jakarta.persistence.*;
@Entity @Table(name = "app_user")
public class User {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
  @Column(unique = true, nullable = false) public String email;
  public String passwordHash;
  public String name, degree, branch;
  public String scale = "Standard 10-point";
  public Double target = 8.5;
  public String backlogRule = "replace";
  public Double requiredCredits = 160.0;
  public Boolean countFailedCredits = true;
  public Double passPoints = 1.0;
  public String shareToken;
}
