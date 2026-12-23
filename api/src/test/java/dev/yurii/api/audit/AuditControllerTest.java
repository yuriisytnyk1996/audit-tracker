package dev.yurii.api.audit;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AuditController.class)
@Import(AuditService.class)
class AuditControllerTest {
  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private AuditService auditService;

  @Test
  void createsAudit() throws Exception {
    mockMvc.perform(post("/api/audits")
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
            {"name": "Shop"}
            """))
      .andExpect(status().isCreated())
      .andExpect(jsonPath("$.id").exists())
      .andExpect(jsonPath("$.name").value("Shop"))
      .andExpect(jsonPath("$.status").value("DRAFT"));
  }

  @Test
  void listsAudits() throws Exception {
    Audit audit = auditService.create("Shop");

    mockMvc.perform(get("/api/audits"))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$[*].id", hasItem(audit.id().toString())));
  }

  @Test
  void findsAuditById() throws Exception {
    Audit audit = auditService.create("Shop");

    mockMvc.perform(get("/api/audits/{id}", audit.id()))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.id").value(audit.id().toString()))
      .andExpect(jsonPath("$.name").value("Shop"));
  }

  @Test
  void returnsNotFoundForUnknownId() throws Exception {
    mockMvc.perform(get("/api/audits/{id}", UUID.randomUUID()))
      .andExpect(status().isNotFound());
  }

  @Test
  void rejectsInvalidName() throws Exception {
    for (String name : new String[] {"", "  ", "a".repeat(101)}) {
      mockMvc.perform(post("/api/audits").contentType(MediaType.APPLICATION_JSON).content("{\"name\": \"" + name + "\"}"))
        .andExpect(status().isBadRequest());
    }
    mockMvc.perform(post("/api/audits").contentType(MediaType.APPLICATION_JSON).content("{}"))
      .andExpect(status().isBadRequest());
  }

  @Test
  void deletesAudit() throws Exception {
    Audit audit = auditService.create("Shop");

    mockMvc.perform(delete("/api/audits/{id}", audit.id()))
      .andExpect(status().isNoContent());
    mockMvc.perform(get("/api/audits/{id}", audit.id()))
      .andExpect(status().isNotFound());
  }

  @Test
  void returnsNotFoundWhenDeletingUnknownId() throws Exception {
    mockMvc.perform(delete("/api/audits/{id}", UUID.randomUUID()))
      .andExpect(status().isNotFound());
  }

  @Test
  void renamesAudit() throws Exception {
    Audit audit = auditService.create("Shop");

    mockMvc.perform(patch("/api/audits/{id}", audit.id())
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
            {"name": "New shop"}
            """))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.id").value(audit.id().toString()))
      .andExpect(jsonPath("$.name").value("New shop"))
      .andExpect(jsonPath("$.status").value("DRAFT"));
    mockMvc.perform(get("/api/audits/{id}", audit.id()))
      .andExpect(jsonPath("$.name").value("New shop"));
  }

  @Test
  void rejectsRenameToBlankName() throws Exception {
    Audit audit = auditService.create("Shop");

    mockMvc.perform(patch("/api/audits/{id}", audit.id())
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
            {"name": " "}
            """))
      .andExpect(status().isBadRequest());
    mockMvc.perform(get("/api/audits/{id}", audit.id()))
      .andExpect(jsonPath("$.name").value("Shop"));
  }

  @Test
  void returnsNotFoundWhenRenamingUnknownId() throws Exception {
    mockMvc.perform(patch("/api/audits/{id}", UUID.randomUUID())
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
            {"name": "New shop"}
            """))
      .andExpect(status().isNotFound());
  }

  @Test
  void changesStatus() throws Exception {
    Audit audit = auditService.create("Shop");

    mockMvc.perform(put("/api/audits/{id}/status", audit.id())
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
            {"status": "ACTIVE"}
            """))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.status").value("ACTIVE"));
    mockMvc.perform(get("/api/audits/{id}", audit.id()))
      .andExpect(jsonPath("$.status").value("ACTIVE"));
  }

  @Test
  void rejectsSkippingStatus() throws Exception {
    Audit audit = auditService.create("Shop");

    mockMvc.perform(put("/api/audits/{id}/status", audit.id())
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
            {"status": "CLOSED"}
            """))
      .andExpect(status().isConflict());
    mockMvc.perform(get("/api/audits/{id}", audit.id()))
      .andExpect(jsonPath("$.status").value("DRAFT"));
  }

  @Test
  void rejectsMissingOrUnknownStatus() throws Exception {
    Audit audit = auditService.create("Shop");

    for (String body : new String[] {"{}", "{\"status\": \"BANANA\"}"}) {
      mockMvc.perform(put("/api/audits/{id}/status", audit.id())
          .contentType(MediaType.APPLICATION_JSON)
          .content(body))
        .andExpect(status().isBadRequest());
    }
  }

  @Test
  void returnsNotFoundWhenChangingStatusOfUnknownId() throws Exception {
    mockMvc.perform(put("/api/audits/{id}/status", UUID.randomUUID())
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
            {"status": "ACTIVE"}
            """))
      .andExpect(status().isNotFound());
  }

  @Test
  void rejectsRenamingClosedAudit() throws Exception {
    Audit audit = createClosedAudit();

    mockMvc.perform(patch("/api/audits/{id}", audit.id())
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
            {"name": "New shop"}
            """))
      .andExpect(status().isConflict());
    mockMvc.perform(get("/api/audits/{id}", audit.id()))
      .andExpect(jsonPath("$.name").value("Shop"));
  }

  @Test
  void rejectsDeletingClosedAudit() throws Exception {
    Audit audit = createClosedAudit();

    mockMvc.perform(delete("/api/audits/{id}", audit.id()))
      .andExpect(status().isConflict());
    mockMvc.perform(get("/api/audits/{id}", audit.id()))
      .andExpect(status().isOk());
  }

  private Audit createClosedAudit() {
    Audit audit = auditService.create("Shop");
    auditService.changeStatus(audit.id(), AuditStatus.ACTIVE);
    auditService.changeStatus(audit.id(), AuditStatus.REPORTING);
    return auditService.changeStatus(audit.id(), AuditStatus.CLOSED).orElseThrow();
  }
}
