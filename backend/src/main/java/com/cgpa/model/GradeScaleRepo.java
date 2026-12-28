package com.cgpa.model;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface GradeScaleRepo extends JpaRepository<GradeScale, Long> {
  List<GradeScale> findByUserIdOrderByIdAsc(Long userId);
  Optional<GradeScale> findByUserIdAndName(Long userId, String name);
}
