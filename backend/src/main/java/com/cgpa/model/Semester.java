package com.cgpa.model;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
@Entity
public class Semester {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
  public Long userId;
  public String name;
  @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
  @JoinColumn(name = "semester_id")
  public List<SubjectRow> subjects = new ArrayList<>();
}
