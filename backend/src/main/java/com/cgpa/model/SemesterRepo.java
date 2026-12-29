package com.cgpa.model;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;
public interface SemesterRepo extends JpaRepository<Semester, Long> {
  List<Semester> findByUserIdOrderByIdAsc(Long userId);
  Page<Semester> findByUserId(Long userId, Pageable pageable);
  @Query("select s from Semester s join s.subjects x where x.id = :subjectId and s.userId = :userId")
  Optional<Semester> findBySubjectIdAndUser(@Param("subjectId") Long subjectId, @Param("userId") Long userId);
}
