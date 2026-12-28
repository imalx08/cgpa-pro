package com.cgpa.security;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.List;

@Component
public class JwtFilter extends OncePerRequestFilter {
  private final TokenService tokens;
  public JwtFilter(TokenService tokens) { this.tokens = tokens; }

  @Override
  protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
      throws ServletException, IOException {
    String h = req.getHeader("Authorization");
    try {
      if (h != null && h.startsWith("Bearer ")) {
        Long id = tokens.parseAccess(h.substring(7));
        if (id != null) {
          SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(id, null, List.of()));
          MDC.put("userId", String.valueOf(id));
        }
      }
      chain.doFilter(req, res);
    } finally {
      MDC.remove("userId");
    }
  }
}
