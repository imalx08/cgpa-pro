package com.cgpa.service;
import com.cgpa.dto.Api.*;
import com.cgpa.exception.ApiException;
import com.cgpa.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Grading systems: three built-in presets plus any number of custom scales per student. */
@Service
public class ScaleService {
  private static final Logger log = LoggerFactory.getLogger(ScaleService.class);
  public static final String DEFAULT = "Standard 10-point";
  private static final Map<String, Map<String, Double>> BUILT_IN = new LinkedHashMap<>();
  static {
    BUILT_IN.put(DEFAULT, scale("O", 10, "A+", 9, "A", 8, "B+", 7, "B", 6, "C", 5, "P", 4, "F", 0));
    BUILT_IN.put("JNTUH", scale("O", 10, "A+", 9, "A", 8, "B", 7, "C", 6, "D", 5, "F", 0));
    BUILT_IN.put("4.0 scale", scale("A", 4, "B", 3, "C", 2, "D", 1, "F", 0));
  }
  private static Map<String, Double> scale(Object... kv) {
    var m = new LinkedHashMap<String, Double>();
    for (int i = 0; i < kv.length; i += 2) m.put((String) kv[i], ((Number) kv[i + 1]).doubleValue());
    return m;
  }

  private final GradeScaleRepo repo; private final UserRepo users;
  public ScaleService(GradeScaleRepo repo, UserRepo users) { this.repo = repo; this.users = users; }

  /** Grade label to grade points for the named scale (custom scales win over presets). */
  public Map<String, Double> resolve(Long uid, String name) {
    String n = name == null || name.isBlank() ? DEFAULT : name;
    var custom = repo.findByUserIdAndName(uid, n);
    if (custom.isPresent()) return parse(custom.get().points);
    var builtIn = BUILT_IN.get(n);
    if (builtIn == null) throw ApiException.bad("Unknown grading system: " + n);
    return builtIn;
  }

  @Transactional(readOnly = true)
  public List<ScaleOut> list(Long uid) {
    List<ScaleOut> out = new ArrayList<>();
    BUILT_IN.forEach((n, p) -> out.add(new ScaleOut(null, n, p, true)));
    for (var s : repo.findByUserIdOrderByIdAsc(uid)) out.add(new ScaleOut(s.id, s.name, parse(s.points), false));
    return out;
  }

  @Transactional
  public ScaleOut create(Long uid, ScaleIn in) {
    String name = in.name().trim();
    if (name.isEmpty()) throw ApiException.bad("Name is required");
    if (BUILT_IN.containsKey(name) || repo.findByUserIdAndName(uid, name).isPresent())
      throw ApiException.conflict("A grading system named '" + name + "' already exists");
    if (in.points().size() < 2 || in.points().size() > 20) throw ApiException.bad("Use between 2 and 20 grades");
    var clean = new LinkedHashMap<String, Double>();
    in.points().forEach((g, p) -> {
      String label = g == null ? "" : g.trim();
      if (!label.matches("[A-Za-z0-9+\\-]{1,6}")) throw ApiException.bad("Invalid grade label: '" + g + "'");
      if (p == null || p.isNaN() || p.isInfinite() || p < 0 || p > 100) throw ApiException.bad("Points for " + label + " must be between 0 and 100");
      if (clean.put(label, p) != null) throw ApiException.bad("Duplicate grade label: " + label);
    });
    var s = new GradeScale(); s.userId = uid; s.name = name; s.points = format(clean);
    repo.save(s);
    log.info("scale.created userId={} name={}", uid, name);
    return new ScaleOut(s.id, s.name, clean, false);
  }

  @Transactional
  public void delete(Long uid, Long id) {
    var s = repo.findById(id).filter(x -> uid.equals(x.userId)).orElseThrow(() -> ApiException.notFound("Grading system not found"));
    users.findById(uid).ifPresent(u -> { if (s.name.equals(u.scale)) { u.scale = DEFAULT; users.save(u); } });
    repo.delete(s);
  }

  static String format(Map<String, Double> m) {
    var sb = new StringBuilder();
    m.forEach((k, v) -> { if (sb.length() > 0) sb.append(','); sb.append(k).append(':').append(v); });
    return sb.toString();
  }
  static Map<String, Double> parse(String s) {
    var m = new LinkedHashMap<String, Double>();
    for (String part : s.split(",")) { String[] kv = part.split(":"); m.put(kv[0], Double.valueOf(kv[1])); }
    return m;
  }
}
