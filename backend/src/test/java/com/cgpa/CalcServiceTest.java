package com.cgpa;
import com.cgpa.dto.Dto.*;
import com.cgpa.service.CalcService;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;

class CalcServiceTest {
  @Test void matchesWorkedExample() {
    var subs = List.of(new Subject("Java","",4,9), new Subject("DSA","",4,8), new Subject("DBMS","",3,9),
                       new Subject("Maths","",4,8), new Subject("English","",2,10));
    var res = new CalcService().analyze(new Req(7.8, 80, 8.5, 60, 4, 10, subs));
    assertEquals(8.65, res.sgpa(), 0.01);
    assertEquals(7.95, res.cgpa(), 0.01);
    assertEquals(97, res.totalCredits(), 0.001);
  }

  @Test void allOGivesTen() {
    var subs = List.of(new Subject("A","",4,10), new Subject("B","",3,10));
    var res = new CalcService().analyze(new Req(0, 0, 10, 0, 4, 10, subs));
    assertEquals(10.0, res.sgpa(), 1e-9);
    assertEquals(10.0, res.cgpa(), 1e-9);
  }

  @Test void failedSubjectsCanBeLeftOutOfTheCalculation() {
    var subs = List.of(new Subject("A", "", 4, 10), new Subject("B", "", 4, 0));
    var counted = new CalcService().analyze(new Req(0, 0, 10, 0, 4, 10, subs));
    var passedOnly = new CalcService().analyze(new Req(0, 0, 10, 0, 4, 10, subs, false, 1.0));
    assertEquals(5.0, counted.sgpa(), 1e-9);
    assertEquals(10.0, passedOnly.sgpa(), 1e-9);
  }
}
