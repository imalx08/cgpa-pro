package com.cgpa.model;
import jakarta.persistence.*;
@Entity @Table(name = "password_reset")
public class PasswordReset {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
  public Long userId;
  public String tokenHash;
  public long expiresAt;   // epoch seconds
  public boolean used;
}
