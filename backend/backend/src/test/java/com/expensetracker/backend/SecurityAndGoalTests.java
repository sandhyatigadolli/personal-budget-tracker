package com.expensetracker.backend;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityAndGoalTests {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    private JsonNode signupAndLogin() throws Exception {
        String email = UUID.randomUUID() + "@test.com";
        mvc.perform(post("/api/auth/signup").contentType(MediaType.APPLICATION_JSON)
                .content("{\"fullName\":\"Test\",\"email\":\"" + email + "\",\"password\":\"secret123\"}"))
                .andExpect(status().isOk());
        String body = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\",\"password\":\"secret123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.password").doesNotExist())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(body);
    }

    @Test
    void requestWithoutTokenIsRejected() throws Exception {
        mvc.perform(get("/api/expenses/user/1")).andExpect(status().isUnauthorized());
    }

    @Test
    void userCannotReadAnotherUsersData() throws Exception {
        JsonNode first = signupAndLogin();
        JsonNode second = signupAndLogin();
        mvc.perform(get("/api/expenses/user/" + first.at("/user/id").asLong())
                .header("Authorization", "Bearer " + second.get("token").asText()))
                .andExpect(status().isForbidden());
    }

    @Test
    void duplicateGoalForSamePeriodReturnsConflict() throws Exception {
        String auth = "Bearer " + signupAndLogin().get("token").asText();
        String goal = "{\"amount\":5000,\"period\":\"Monthly\",\"startDate\":\"2026-12-01\",\"endDate\":\"2026-12-31\"}";
        mvc.perform(post("/api/goals").header("Authorization", auth)
                .contentType(MediaType.APPLICATION_JSON).content(goal))
                .andExpect(status().isOk());
        mvc.perform(post("/api/goals").header("Authorization", auth)
                .contentType(MediaType.APPLICATION_JSON).content(goal))
                .andExpect(status().isConflict());
    }

    @Test
    void passwordCannotBeResetWithoutAValidToken() throws Exception {
        mvc.perform(post("/api/auth/reset-password").contentType(MediaType.APPLICATION_JSON)
                .content("{\"token\":\"made-up\",\"newPassword\":\"hacked123\"}"))
                .andExpect(status().isBadRequest());
    }
}
