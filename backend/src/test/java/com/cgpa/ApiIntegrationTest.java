package com.cgpa;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import java.util.UUID;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiIntegrationTest {
  @Autowired MockMvc mvc;
  private final ObjectMapper om = new ObjectMapper();

  private static final String VALID = "{\"name\":\"Sem 1\",\"subjects\":["
      + "{\"name\":\"Java\",\"code\":\"CS1\",\"credits\":4,\"grade\":\"A+\"},"
      + "{\"name\":\"DSA\",\"code\":\"CS2\",\"credits\":3,\"grade\":\"A\"}]}";

  private static String semester(String subjects) { return "{\"name\":\"Sem X\",\"subjects\":[" + subjects + "]}"; }
  private static String subject(String name, String code, String credits, String grade) {
    return "{\"name\":\"" + name + "\",\"code\":\"" + code + "\",\"credits\":" + credits + ",\"grade\":\"" + grade + "\"}";
  }

  private JsonNode register() throws Exception {
    String email = "u" + UUID.randomUUID() + "@test.com";
    String res = mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON)
        .content("{\"email\":\"" + email + "\",\"password\":\"secret123\"}"))
        .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    return om.readTree(res);
  }
  private String token() throws Exception { return register().get("accessToken").asText(); }
  private ResultActions send(String url, String tok, String body) throws Exception {
    return mvc.perform(post(url).header("Authorization", "Bearer " + tok).contentType(MediaType.APPLICATION_JSON).content(body));
  }
  private long createSemester(String tok, String body) throws Exception {
    String res = send("/api/v1/semesters", tok, body).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
    return om.readTree(res).get("id").asLong();
  }

  @Test void gradePointsAreComputedOnTheServer() throws Exception {
    String tok = token();
    long id = createSemester(tok, VALID);
    mvc.perform(get("/api/v1/semesters/" + id).header("Authorization", "Bearer " + tok))
        .andExpect(status().isOk()).andExpect(jsonPath("$.subjects[0].gp").value(9.0));
  }

  @Test void rejectsRequestsWithoutToken() throws Exception {
    mvc.perform(get("/api/v1/semesters")).andExpect(status().isUnauthorized());
  }

  @Test void rejectsTamperedToken() throws Exception {
    mvc.perform(get("/api/v1/semesters").header("Authorization", "Bearer " + token() + "x")).andExpect(status().isUnauthorized());
  }

  @Test void studentCannotReadAnotherStudentsSemester() throws Exception {
    long id = createSemester(token(), VALID);
    String other = token();
    mvc.perform(get("/api/v1/semesters/" + id).header("Authorization", "Bearer " + other)).andExpect(status().isNotFound());
    mvc.perform(get("/api/v1/semesters").header("Authorization", "Bearer " + other))
        .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
  }

  @Test void studentCannotEditOrDeleteAnotherStudentsSemester() throws Exception {
    String owner = token(), other = token();
    long id = createSemester(owner, VALID);
    mvc.perform(put("/api/v1/semesters/" + id).header("Authorization", "Bearer " + other)
        .contentType(MediaType.APPLICATION_JSON).content(VALID)).andExpect(status().isNotFound());
    mvc.perform(delete("/api/v1/semesters/" + id).header("Authorization", "Bearer " + other)).andExpect(status().isNotFound());
    mvc.perform(get("/api/v1/semesters/" + id).header("Authorization", "Bearer " + owner)).andExpect(status().isOk());
  }

  @Test void rejectsGradeOutsideTheGradingSystem() throws Exception {
    send("/api/v1/semesters", token(), semester(subject("Java", "C1", "4", "Z")))
        .andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").exists());
  }

  @Test void rejectsNegativeCredits() throws Exception {
    send("/api/v1/semesters", token(), semester(subject("Java", "C1", "-1", "A"))).andExpect(status().isBadRequest());
  }

  @Test void rejectsDuplicateSubjects() throws Exception {
    send("/api/v1/semesters", token(), semester(subject("Java", "C1", "4", "A") + "," + subject("java", "C2", "3", "B")))
        .andExpect(status().isBadRequest());
    send("/api/v1/semesters", token(), semester(subject("Java", "C1", "4", "A") + "," + subject("DSA", "C1", "3", "B")))
        .andExpect(status().isBadRequest());
  }

  @Test void refreshTokenIsRotatedAndCannotBeReused() throws Exception {
    String first = register().get("refreshToken").asText();
    String res = mvc.perform(post("/api/v1/auth/refresh").contentType(MediaType.APPLICATION_JSON)
        .content("{\"refreshToken\":\"" + first + "\"}")).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    org.junit.jupiter.api.Assertions.assertNotEquals(first, om.readTree(res).get("refreshToken").asText());
    mvc.perform(post("/api/v1/auth/refresh").contentType(MediaType.APPLICATION_JSON)
        .content("{\"refreshToken\":\"" + first + "\"}")).andExpect(status().isUnauthorized());
  }

  @Test void customGradingSystemIsUsedForGradePoints() throws Exception {
    String tok = token();
    send("/api/v1/scales", tok, "{\"name\":\"Mine\",\"points\":{\"X\":5.5,\"Y\":1}}").andExpect(status().isCreated());
    mvc.perform(put("/api/v1/profile").header("Authorization", "Bearer " + tok)
        .contentType(MediaType.APPLICATION_JSON).content("{\"scale\":\"Mine\"}")).andExpect(status().isOk());
    long id = createSemester(tok, semester(subject("Java", "C1", "4", "X")));
    mvc.perform(get("/api/v1/semesters/" + id).header("Authorization", "Bearer " + tok))
        .andExpect(jsonPath("$.subjects[0].gp").value(5.5));
    send("/api/v1/semesters", tok, semester(subject("DSA", "C2", "3", "A+"))).andExpect(status().isBadRequest());
  }

  @Test void analyticsSummarisesTheStudentsSemesters() throws Exception {
    String tok = token();
    createSemester(tok, VALID);
    mvc.perform(get("/api/v1/analytics").header("Authorization", "Bearer " + tok))
        .andExpect(status().isOk()).andExpect(jsonPath("$.summary.semesters.length()").value(1))
        .andExpect(jsonPath("$.subjects[0].name").value("Java"));
  }
}
