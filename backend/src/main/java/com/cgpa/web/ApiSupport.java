package com.cgpa.web;
import org.springframework.security.core.Authentication;
final class ApiSupport {
  private ApiSupport() {}
  static Long uid(Authentication a) { return (Long) a.getPrincipal(); }
}
