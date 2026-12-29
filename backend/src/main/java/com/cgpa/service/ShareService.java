package com.cgpa.service;
import com.cgpa.dto.Api.*;
import com.cgpa.exception.ApiException;
import com.cgpa.model.*;
import com.cgpa.security.TokenService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Read-only public view of a student's progress, behind an unguessable link the student can rotate or switch off. */
@Service
public class ShareService {
  private static final Logger log = LoggerFactory.getLogger(ShareService.class);
  private final UserRepo users; private final AnalyticsService analytics; private final TokenService tokens;
  public ShareService(UserRepo users, AnalyticsService analytics, TokenService tokens) {
    this.users = users; this.analytics = analytics; this.tokens = tokens;
  }
  private User me(Long uid) { return users.findById(uid).orElseThrow(() -> ApiException.unauthorized("Unknown user")); }

  @Transactional(readOnly = true)
  public ShareOut status(Long uid) { var u = me(uid); return new ShareOut(u.shareToken != null, u.shareToken); }

  @Transactional
  public ShareOut enable(Long uid) {
    var u = me(uid);
    u.shareToken = tokens.newRefreshToken();   // a new token every time, which also retires the old link
    users.save(u);
    log.info("share.enabled userId={}", uid);
    return new ShareOut(true, u.shareToken);
  }

  @Transactional
  public void disable(Long uid) {
    var u = me(uid); u.shareToken = null; users.save(u);
    log.info("share.disabled userId={}", uid);
  }

  /** Name, degree, branch and semester results only. No email, subjects or grades. */
  @Transactional(readOnly = true)
  public PublicOut publicView(String token) {
    var u = users.findByShareToken(token).orElseThrow(() -> ApiException.notFound("This link is not active"));
    return new PublicOut(u.name == null || u.name.isBlank() ? "A student" : u.name, u.degree, u.branch, analytics.summary(u.id));
  }
}
