package com.cgpa.service;
import com.cgpa.model.RefreshTokenRepo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;

/** Expired refresh tokens can never be used again, so they are deleted once a day. */
@Component
public class TokenCleanup {
  private static final Logger log = LoggerFactory.getLogger(TokenCleanup.class);
  private final RefreshTokenRepo repo;
  public TokenCleanup(RefreshTokenRepo repo) { this.repo = repo; }

  @Scheduled(cron = "0 30 3 * * *")
  @Transactional
  public void purgeExpired() {
    int n = repo.deleteExpired(Instant.now().getEpochSecond());
    log.info("tokens.purged count={}", n);
  }
}
