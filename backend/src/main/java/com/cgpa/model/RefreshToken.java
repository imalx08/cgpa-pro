package com.cgpa.model;
import jakarta.persistence.*;
@Entity @Table(name = "refresh_token")
public class RefreshToken {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
  public Long userId;
  public String tokenHash;
  public long expiresAt;   // epoch seconds
  public boolean revoked;
}
