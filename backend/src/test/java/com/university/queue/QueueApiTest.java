package com.university.queue;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class QueueApiTest extends AbstractApiTest {

    private JsonNode register(String token, long studentId) throws Exception {
        String body = objectMapper.writeValueAsString(Map.of("studentId", studentId));
        MvcResult result = mockMvc.perform(post("/api/queue/tickets").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString());
    }

    @Test
    void queueNumbersAreIssuedInOrderAndDuplicatesAreBlocked() throws Exception {
        String token = bearerToken();
        long first = createStudent(token, "CS-2021-101", "Nour Hassan");
        long second = createStudent(token, "CS-2021-102", "Youssef Adel");

        assertThat(register(token, first).get("queueNumber").asInt()).isEqualTo(1);
        assertThat(register(token, second).get("queueNumber").asInt()).isEqualTo(2);

        String duplicate = objectMapper.writeValueAsString(Map.of("studentId", first));
        mockMvc.perform(post("/api/queue/tickets").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content(duplicate))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("already has an active ticket")));
    }

    @Test
    void callNextServesInNumberOrderAndCompletes() throws Exception {
        String token = bearerToken();
        long first = createStudent(token, "CS-2021-201", "Aya Mahmoud");
        long second = createStudent(token, "CS-2021-202", "Hazem Tarek");
        register(token, first);
        register(token, second);

        mockMvc.perform(post("/api/queue/call-next").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.queueNumber").value(1))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.studentName").value("Aya Mahmoud"));

        // A second call must fail while the first student is still being served.
        mockMvc.perform(post("/api/queue/call-next").header("Authorization", token))
                .andExpect(status().isConflict());

        long ticketId = tickets.findByStudentIdAndActiveFlag(first, 1).orElseThrow().getId();
        mockMvc.perform(patch("/api/queue/tickets/" + ticketId + "/status").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("status", "COMPLETED"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        mockMvc.perform(post("/api/queue/call-next").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.queueNumber").value(2))
                .andExpect(jsonPath("$.studentName").value("Hazem Tarek"));
    }

    @Test
    void cancelledTicketFreesTheStudentForANewNumber() throws Exception {
        String token = bearerToken();
        long student = createStudent(token, "CS-2021-301", "Farida Samir");
        register(token, student);
        long ticketId = tickets.findByStudentIdAndActiveFlag(student, 1).orElseThrow().getId();

        mockMvc.perform(post("/api/queue/tickets/" + ticketId + "/cancel").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("notes", "Left the office"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        assertThat(register(token, student).get("queueNumber").asInt()).isEqualTo(2);
    }

    @Test
    void filteringAndDashboardCountersWork() throws Exception {
        String token = bearerToken();
        long first = createStudent(token, "CS-2021-401", "Kareem Fouad");
        long second = createStudent(token, "CS-2021-402", "Dina Ashraf");
        register(token, first);
        register(token, second);

        mockMvc.perform(post("/api/queue/call-next").header("Authorization", token))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/queue/tickets").param("status", "WAITING").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].queueNumber").value(2));

        mockMvc.perform(get("/api/queue/current").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.queueNumber").value(1));

        mockMvc.perform(get("/api/dashboard/stats").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalStudents").value(2))
                .andExpect(jsonPath("$.waiting").value(1))
                .andExpect(jsonPath("$.inProgress").value(1))
                .andExpect(jsonPath("$.completed").value(0))
                .andExpect(jsonPath("$.cancelled").value(0))
                .andExpect(jsonPath("$.currentQueueNumber").value(1))
                .andExpect(jsonPath("$.ticketsToday").value(2));
    }

    @Test
    void cannotCompleteAStudentWhoWasNeverCalled() throws Exception {
        String token = bearerToken();
        long student = createStudent(token, "CS-2021-501", "Rana Ibrahim");
        register(token, student);
        long ticketId = tickets.findByStudentIdAndActiveFlag(student, 1).orElseThrow().getId();

        mockMvc.perform(patch("/api/queue/tickets/" + ticketId + "/status").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("status", "COMPLETED"))))
                .andExpect(status().isConflict());
    }
}
