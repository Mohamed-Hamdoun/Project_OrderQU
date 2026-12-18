package com.university.queue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.university.queue.repository.QueueCounterRepository;
import com.university.queue.repository.QueueTicketRepository;
import com.university.queue.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
abstract class AbstractApiTest {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    @Autowired
    protected StudentRepository students;

    @Autowired
    protected QueueTicketRepository tickets;

    @Autowired
    protected QueueCounterRepository counters;

    @BeforeEach
    void resetDatabase() {
        tickets.deleteAll();
        counters.deleteAll();
        students.deleteAll();
    }

    protected String bearerToken() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of("username", "admin", "password", "Admin@12345"));
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return "Bearer " + json.get("token").asText();
    }

    protected long createStudent(String token, String universityId, String fullName) throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
                "universityId", universityId,
                "fullName", fullName,
                "phone", "+201000000000",
                "email", universityId.toLowerCase() + "@university.edu",
                "department", "Computer Science",
                "academicYear", 3
        ));
        MvcResult result = mockMvc.perform(post("/api/students")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }
}
