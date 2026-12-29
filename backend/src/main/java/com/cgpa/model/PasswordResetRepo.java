package com.cgpa.model;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
public interface PasswordResetRepo extends JpaRepository<PasswordReset, Long> {
  Optional<PasswordReset> findByTokenHash(String tokenHash);
  @Modifying @Query("update PasswordReset r set r.used = true where r.userId = :uid")
  void invalidateAll(@Param("uid") Long uid);
  @Modifying @Query("delete from PasswordReset r where r.expiresAt < :now")
  int deleteExpired(@Param("now") long now);
}
