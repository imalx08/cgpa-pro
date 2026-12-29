package com.cgpa.security;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Sliding-window limiter, per client IP per minute: sign-in, register, refresh, reset and password change
 * use the configured limit; the public share page allows six times as many.
 */
@Component
public class RateLimitFilter extends OncePerRequestFilter {
  private final int limit;
  private final Map<String, Deque<Long>> hits = new ConcurrentHashMap<>();
  public RateLimitFilter(@Value("${app.rate-limit:10}") int limit) { this.limit = limit; }

  private static boolean isPublic(HttpServletRequest r) {
    return "GET".equals(r.getMethod()) && r.getRequestURI().startsWith("/api/v1/public/");
  }

  @Override
  protected boolean shouldNotFilter(HttpServletRequest r) {
    String p = r.getRequestURI();
    boolean auth = "POST".equals(r.getMethod()) && p.startsWith("/api/v1/auth/");
    boolean pw = "PUT".equals(r.getMethod()) && p.equals("/api/v1/profile/password");
    return !(auth || pw || isPublic(r));
  }

  @Override
  protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
      throws ServletException, IOException {
    long now = System.currentTimeMillis();
    if (hits.size() > 5000) hits.values().removeIf(d -> { synchronized (d) { return d.isEmpty() || now - d.peekLast() > 60_000; } });
    boolean pub = isPublic(req);
    int max = pub ? limit * 6 : limit;
    Deque<Long> q = hits.computeIfAbsent((pub ? "p:" : "a:") + req.getRemoteAddr(), k -> new ArrayDeque<>());
    boolean blocked;
    synchronized (q) {
      while (!q.isEmpty() && now - q.peekFirst() > 60_000) q.pollFirst();
      blocked = q.size() >= max;
      if (!blocked) q.addLast(now);
    }
    if (blocked) {
      res.setStatus(429);
      res.setContentType("application/json");
      res.setHeader("Retry-After", "60");
      res.getWriter().write("{\"status\":429,\"error\":\"Too Many Requests\",\"message\":\"Too many attempts. Try again in a minute.\"}");
      return;
    }
    chain.doFilter(req, res);
  }
}
