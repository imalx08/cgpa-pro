package com.cgpa.model;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface BacklogRepo extends JpaRepository<Backlog, Long> { List<Backlog> findByUserIdOrderByIdAsc(Long userId); }
