package com.cgpa.service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/** Sends plain-text mail over SMTP when spring.mail.host is set; otherwise logs the message (development). */
@Service
public class MailService {
  private static final Logger log = LoggerFactory.getLogger(MailService.class);
  private final ObjectProvider<JavaMailSender> sender; private final String from;
  public MailService(ObjectProvider<JavaMailSender> sender, @Value("${app.mail-from:no-reply@cgpa-pro.local}") String from) {
    this.sender = sender; this.from = from;
  }

  public void send(String to, String subject, String body) {
    JavaMailSender s = sender.getIfAvailable();
    if (s == null) { log.warn("mail.not_configured to={} subject={} body={}", to, subject, body); return; }
    try {
      var m = new SimpleMailMessage();
      m.setFrom(from); m.setTo(to); m.setSubject(subject); m.setText(body);
      s.send(m);
      log.info("mail.sent to={}", to);
    } catch (Exception e) {
      log.error("mail.failed to={}", to, e);   // never tell the caller, so the endpoint cannot reveal which emails exist
    }
  }
}
