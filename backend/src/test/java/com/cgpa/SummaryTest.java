package com.cgpa;
import com.cgpa.model.Semester;
import com.cgpa.model.SubjectRow;
import com.cgpa.service.CalcService;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;

class SummaryTest {
  private static Semester sem(String name, double... creditGp) {
    var s = new Semester(); s.name = name;
    for (int i = 0; i < creditGp.length; i += 2) {
      var r = new SubjectRow(); r.name = "S" + i; r.credits = creditGp[i]; r.gp = creditGp[i + 1]; s.subjects.add(r);
    }
    return s;
  }
  @Test void cgpaIsCreditWeightedAcrossSemesters() {
    var sum = new CalcService().summarize(List.of(sem("Sem 1", 4, 10, 4, 8), sem("Sem 2", 2, 6)));
    assertEquals(2, sum.semesters().size());
    assertEquals(9.0, sum.semesters().get(0).sgpa(), 1e-9);
    assertEquals(8.4, sum.cgpa(), 1e-9);   // (4*10 + 4*8 + 2*6) / 10 credits
    assertEquals("Sem 1", sum.best());
    assertEquals("Sem 2", sum.lowest());
  }
  @Test void emptyHistoryGivesZero() {
    var sum = new CalcService().summarize(List.of());
    assertEquals(0.0, sum.cgpa(), 1e-9);
    assertEquals(0, sum.semesters().size());
  }
}
