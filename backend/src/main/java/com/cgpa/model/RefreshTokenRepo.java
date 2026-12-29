package com.cgpa.model;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
public interface RefreshTokenRepo extends JpaRepository<RefreshToken, Long> {
  Optional<RefreshToken> findByTokenHash(String tokenHash);
  @Modifying @Query("update RefreshToken t set t.revoked = true where t.userId = :uid")
  void revokeAll(@Param("uid") Long uid);
  @Modifying @Query("delete from RefreshToken t where t.expiresAt < :now")
  int deleteExpired(@Param("now") long now);
}
