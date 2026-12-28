package com.cgpa.exception;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.mapping.PropertyReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
  private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  public record ErrorBody(int status, String error, String message, Map<String, String> fields) {}

  private ResponseEntity<ErrorBody> body(HttpStatus s, String message, Map<String, String> fields) {
    return ResponseEntity.status(s).body(new ErrorBody(s.value(), s.getReasonPhrase(), message, fields));
  }

  @ExceptionHandler(ApiException.class)
  ResponseEntity<ErrorBody> api(ApiException e) { return body(e.status, e.getMessage(), Map.of()); }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  ResponseEntity<ErrorBody> invalid(MethodArgumentNotValidException e) {
    Map<String, String> fields = new LinkedHashMap<>();
    for (FieldError fe : e.getBindingResult().getFieldErrors()) fields.putIfAbsent(fe.getField(), fe.getDefaultMessage());
    String first = fields.entrySet().stream().findFirst().map(x -> x.getKey() + " " + x.getValue()).orElse("Invalid request");
    return body(HttpStatus.BAD_REQUEST, first, fields);
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  ResponseEntity<ErrorBody> unreadable(HttpMessageNotReadableException e) {
    return body(HttpStatus.BAD_REQUEST, "Malformed request body", Map.of());
  }

  @ExceptionHandler(PropertyReferenceException.class)
  ResponseEntity<ErrorBody> badSort(PropertyReferenceException e) {
    return body(HttpStatus.BAD_REQUEST, "Cannot sort by '" + e.getPropertyName() + "'", Map.of());
  }

  @ExceptionHandler(Exception.class)
  ResponseEntity<ErrorBody> other(Exception e) {
    if (e instanceof ErrorResponse er) {
      HttpStatus s = HttpStatus.valueOf(er.getStatusCode().value());
      return body(s, s.getReasonPhrase(), Map.of());
    }
    log.error("unhandled.error", e);
    return body(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong", Map.of());
  }
}
