package com.cgpa.web;
import com.cgpa.dto.Dto.*;
import com.cgpa.service.CalcService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class CalcController {
  private final CalcService calc;
  public CalcController(CalcService calc) { this.calc = calc; }
  @PostMapping("/analyze") public Res analyze(@RequestBody Req r) { return calc.analyze(r); }
}
