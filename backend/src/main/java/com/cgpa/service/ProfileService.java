package com.cgpa.service;
import com.cgpa.dto.Api.*;
import com.cgpa.dto.Dto.CreditRules;
import com.cgpa.exception.ApiException;
import com.cgpa.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProfileService {
  private static final Logger log = LoggerFactory.getLogger(ProfileService.class);
  private final UserRepo users; private final ScaleService scales;
  private final PasswordEncoder enc; private final RefreshTokenRepo refresh;
  public ProfileService(UserRepo users, ScaleService scales, PasswordEncoder enc, RefreshTokenRepo refresh) {
    this.users = users; this.scales = scales; this.enc = enc; this.refresh = refresh;
  }

  private User me(Long uid) { return users.findById(uid).orElseThrow(() -> ApiException.unauthorized("Unknown user")); }
  private ProfileOut out(User u) {
    return new ProfileOut(u.email, u.name, u.degree, u.branch, u.scale == null ? ScaleService.DEFAULT : u.scale, u.target,
        u.backlogRule == null ? "replace" : u.backlogRule, u.requiredCredits == null ? 160.0 : u.requiredCredits,
        u.countFailedCredits == null || u.countFailedCredits, u.passPoints == null ? 1.0 : u.passPoints,
        scales.resolve(u.id, u.scale));
  }

  @Transactional(readOnly = true)
  public ProfileOut get(Long uid) { return out(me(uid)); }

  @Transactional
  public ProfileOut update(Long uid, ProfileIn in) {
    var u = me(uid);
    if (in.scale() != null) { scales.resolve(uid, in.scale()); u.scale = in.scale(); }
    if (in.name() != null) u.name = in.name().trim();
    if (in.degree() != null) u.degree = in.degree().trim();
    if (in.branch() != null) u.branch = in.branch().trim();
    if (in.target() != null) u.target = in.target();
    if (in.backlogRule() != null) u.backlogRule = in.backlogRule();
    if (in.requiredCredits() != null) u.requiredCredits = in.requiredCredits();
    if (in.countFailedCredits() != null) u.countFailedCredits = in.countFailedCredits();
    if (in.passPoints() != null) u.passPoints = in.passPoints();
    users.save(u);
    log.info("profile.updated userId={}", uid);
    return out(u);
  }

  @Transactional
  public void changePassword(Long uid, PasswordIn in) {
    var u = me(uid);
    if (!enc.matches(in.oldPassword(), u.passwordHash)) throw ApiException.bad("Current password is wrong");
    u.passwordHash = enc.encode(in.newPassword());
    users.save(u);
    refresh.revokeAll(uid);   // every other session must log in again
    log.info("profile.password.changed userId={}", uid);
  }

  @Transactional(readOnly = true)
  public CreditRules rules(Long uid) {
    var u = me(uid);
    return new CreditRules(u.countFailedCredits == null || u.countFailedCredits, u.passPoints == null ? 1.0 : u.passPoints);
  }
}
