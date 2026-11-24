package com.cgpa.model;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface SemesterRepo extends JpaRepository<Semester, Long> { List<Semester> findByUserIdOrderByIdAsc(Long userId); }
