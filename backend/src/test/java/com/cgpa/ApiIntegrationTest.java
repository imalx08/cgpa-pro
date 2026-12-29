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
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import jakarta.servlet.http.Cookie;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MvcResult;
import com.cgpa.service.MailService;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiIntegrationTest {
  @Autowired MockMvc mvc;
  @MockBean MailService mail;
  private final ObjectMapper om = new ObjectMapper();

  private static final String VALID = "{\"name\":\"Sem 1\",\"subjects\":["
      + "{\"name\":\"Java\",\"code\":\"CS1\",\"credits\":4,\"grade\":\"A+\"},"
      + "{\"name\":\"DSA\",\"code\":\"CS2\",\"credits\":3,\"grade\":\"A\"}]}";

  private static String semester(String subjects) { return "{\"name\":\"Sem X\",\"subjects\":[" + subjects + "]}"; }
  private static String subject(String name, String code, String credits, String grade) {
    return "{\"name\":\"" + name + "\",\"code\":\"" + code + "\",\"credits\":" + credits + ",\"grade\":\"" + grade + "\"}";
  }

  private MvcResult registerResult(String email) throws Exception {
    return mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON)
        .content("{\"email\":\"" + email + "\",\"password\":\"secret123\"}")).andExpect(status().isOk()).andReturn();
  }
  private MvcResult registerResult() throws Exception { return registerResult("u" + UUID.randomUUID() + "@test.com"); }
  private JsonNode register() throws Exception { return om.readTree(registerResult().getResponse().getContentAsString()); }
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

  @Test void refreshTokenLivesInAnHttpOnlyCookieAndIsRotated() throws Exception {
    MvcResult reg = registerResult();
    assertFalse(reg.getResponse().getContentAsString().contains("refreshToken"));
    Cookie first = reg.getResponse().getCookie("refresh_token");
    assertNotNull(first);
    assertTrue(first.isHttpOnly());
    MvcResult next = mvc.perform(post("/api/v1/auth/refresh").cookie(first)).andExpect(status().isOk())
        .andExpect(jsonPath("$.accessToken").exists()).andReturn();
    assertNotEquals(first.getValue(), next.getResponse().getCookie("refresh_token").getValue());
    mvc.perform(post("/api/v1/auth/refresh").cookie(first)).andExpect(status().isUnauthorized());
  }

  @Test void refreshWithoutACookieIsRejected() throws Exception {
    mvc.perform(post("/api/v1/auth/refresh")).andExpect(status().isUnauthorized());
  }

  @Test void logoutRevokesTheSessionAndClearsTheCookie() throws Exception {
    Cookie c = registerResult().getResponse().getCookie("refresh_token");
    MvcResult out = mvc.perform(post("/api/v1/auth/logout").cookie(c)).andExpect(status().isNoContent()).andReturn();
    assertEquals(0, out.getResponse().getCookie("refresh_token").getMaxAge());
    mvc.perform(post("/api/v1/auth/refresh").cookie(c)).andExpect(status().isUnauthorized());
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

  private JsonNode createSemesterJson(String tok, String body) throws Exception {
    return om.readTree(send("/api/v1/semesters", tok, body).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString());
  }
  private long createBacklog(String tok, long subjectId) throws Exception {
    String body = "{\"subject\":\"Java\",\"code\":\"C1\",\"credits\":4,\"attempts\":1,\"status\":\"pending\","
        + "\"failGp\":0,\"clearedGp\":0,\"subjectId\":" + subjectId + "}";
    return om.readTree(send("/api/v1/backlogs", tok, body).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString()).get("id").asLong();
  }
  private void setProfile(String tok, String json) throws Exception {
    mvc.perform(put("/api/v1/profile").header("Authorization", "Bearer " + tok)
        .contentType(MediaType.APPLICATION_JSON).content(json)).andExpect(status().isOk());
  }

  @Test void clearingABacklogReplacesTheFailedGrade() throws Exception {
    String tok = token();
    JsonNode sem = createSemesterJson(tok, semester(subject("Java", "C1", "4", "F")));
    long semId = sem.get("id").asLong(), subjectId = sem.get("subjects").get(0).get("id").asLong();
    long blId = createBacklog(tok, subjectId);
    send("/api/v1/backlogs/" + blId + "/clear", tok, "{\"grade\":\"A\"}")
        .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("cleared"));
    mvc.perform(get("/api/v1/semesters/" + semId).header("Authorization", "Bearer " + tok))
        .andExpect(jsonPath("$.subjects[0].grade").value("A")).andExpect(jsonPath("$.subjects[0].gp").value(8.0));
  }

  @Test void bothAttemptsRuleAddsARetakeInsteadOfReplacing() throws Exception {
    String tok = token();
    setProfile(tok, "{\"backlogRule\":\"both\"}");
    JsonNode sem = createSemesterJson(tok, semester(subject("Java", "C1", "4", "F")));
    long semId = sem.get("id").asLong(), subjectId = sem.get("subjects").get(0).get("id").asLong();
    long blId = createBacklog(tok, subjectId);
    send("/api/v1/backlogs/" + blId + "/clear", tok, "{\"grade\":\"A\"}").andExpect(status().isOk());
    mvc.perform(get("/api/v1/semesters/" + semId).header("Authorization", "Bearer " + tok))
        .andExpect(jsonPath("$.subjects.length()").value(2))
        .andExpect(jsonPath("$.subjects[0].grade").value("F"))
        .andExpect(jsonPath("$.subjects[1].name").value("Java (attempt 2)"));
  }

  @Test void aBacklogCannotLinkToAnotherStudentsSubject() throws Exception {
    JsonNode sem = createSemesterJson(token(), semester(subject("Java", "C1", "4", "F")));
    String body = "{\"subject\":\"Java\",\"credits\":4,\"attempts\":1,\"status\":\"pending\",\"failGp\":0,\"clearedGp\":0,\"subjectId\":"
        + sem.get("subjects").get(0).get("id").asLong() + "}";
    send("/api/v1/backlogs", token(), body).andExpect(status().isBadRequest());
  }

  @Test void recalculateRefreshesGradePointsAfterSwitchingScale() throws Exception {
    String tok = token();
    long id = createSemester(tok, semester(subject("Java", "C1", "4", "A")));
    send("/api/v1/scales", tok, "{\"name\":\"Four\",\"points\":{\"A\":4,\"F\":0}}").andExpect(status().isCreated());
    setProfile(tok, "{\"scale\":\"Four\"}");
    send("/api/v1/semesters/recalculate", tok, "{}").andExpect(status().isOk()).andExpect(jsonPath("$.updated").value(1));
    mvc.perform(get("/api/v1/semesters/" + id).header("Authorization", "Bearer " + tok))
        .andExpect(jsonPath("$.subjects[0].gp").value(4.0));
  }

  @Test void failedCreditsCanBeExcludedFromCgpa() throws Exception {
    String tok = token();
    createSemester(tok, semester(subject("Java", "C1", "4", "A") + "," + subject("DSA", "C2", "4", "F")));
    mvc.perform(get("/api/v1/summary").header("Authorization", "Bearer " + tok)).andExpect(jsonPath("$.semesters[0].sgpa").value(4.0));
    setProfile(tok, "{\"countFailedCredits\":false}");
    mvc.perform(get("/api/v1/summary").header("Authorization", "Bearer " + tok)).andExpect(jsonPath("$.semesters[0].sgpa").value(8.0));
  }

  private String shareToken(String tok) throws Exception {
    return om.readTree(mvc.perform(post("/api/v1/share").header("Authorization", "Bearer " + tok))
        .andExpect(status().isOk()).andReturn().getResponse().getContentAsString()).get("token").asText();
  }

  @Test void sharedProgressIsPublicReadOnlyAndHidesPrivateData() throws Exception {
    String tok = token();
    createSemester(tok, VALID);
    String link = shareToken(tok);
    mvc.perform(get("/api/v1/public/" + link)).andExpect(status().isOk())
        .andExpect(jsonPath("$.summary.semesters.length()").value(1))
        .andExpect(jsonPath("$.email").doesNotExist())
        .andExpect(jsonPath("$.summary.semesters[0].name").value("Sem 1"));
    mvc.perform(delete("/api/v1/share").header("Authorization", "Bearer " + tok)).andExpect(status().isNoContent());
    mvc.perform(get("/api/v1/public/" + link)).andExpect(status().isNotFound());
  }

  @Test void creatingANewShareLinkRetiresTheOldOne() throws Exception {
    String tok = token();
    String oldLink = shareToken(tok), newLink = shareToken(tok);
    assertNotEquals(oldLink, newLink);
    mvc.perform(get("/api/v1/public/" + oldLink)).andExpect(status().isNotFound());
    mvc.perform(get("/api/v1/public/" + newLink)).andExpect(status().isOk());
  }

  @Test void shareSettingsNeedALogin() throws Exception {
    mvc.perform(post("/api/v1/share")).andExpect(status().isUnauthorized());
  }

  private ResultActions json(String url, String body) throws Exception {
    return mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(body));
  }

  @Test void passwordCanBeResetWithTheEmailedLinkOnlyOnce() throws Exception {
    String email = "reset" + UUID.randomUUID() + "@test.com";
    registerResult(email);
    json("/api/v1/auth/forgot", "{\"email\":\"" + email + "\"}").andExpect(status().isNoContent());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(mail).send(eq(email), anyString(), body.capture());
    Matcher m = Pattern.compile("#/reset/([A-Za-z0-9_-]+)").matcher(body.getValue());
    assertTrue(m.find());
    String reset = "{\"token\":\"" + m.group(1) + "\",\"newPassword\":\"brandnew123\"}";
    json("/api/v1/auth/reset", reset).andExpect(status().isNoContent());
    json("/api/v1/auth/login", "{\"email\":\"" + email + "\",\"password\":\"brandnew123\"}").andExpect(status().isOk());
    json("/api/v1/auth/login", "{\"email\":\"" + email + "\",\"password\":\"secret123\"}").andExpect(status().isUnauthorized());
    json("/api/v1/auth/reset", reset).andExpect(status().isBadRequest());
  }

  @Test void forgotPasswordDoesNotRevealWhetherAnEmailIsRegistered() throws Exception {
    String email = "nobody" + UUID.randomUUID() + "@test.com";
    json("/api/v1/auth/forgot", "{\"email\":\"" + email + "\"}").andExpect(status().isNoContent());
    verify(mail, never()).send(eq(email), anyString(), anyString());
  }

  @Test void resetRejectsAnUnknownTokenAndAShortPassword() throws Exception {
    json("/api/v1/auth/reset", "{\"token\":\"nope\",\"newPassword\":\"brandnew123\"}").andExpect(status().isBadRequest());
    json("/api/v1/auth/reset", "{\"token\":\"nope\",\"newPassword\":\"abc\"}").andExpect(status().isBadRequest());
  }
}
