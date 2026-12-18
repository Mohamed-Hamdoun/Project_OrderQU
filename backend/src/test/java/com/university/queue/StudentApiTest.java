package com.university.queue;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class StudentApiTest extends AbstractApiTest {

    @Test
    void createListSearchUpdateAndDelete() throws Exception {
        String token = bearerToken();
        long id = createStudent(token, "CS-2021-001", "Mona Ahmed");

        mockMvc.perform(get("/api/students").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].fullName").value("Mona Ahmed"));

        mockMvc.perform(get("/api/students").param("search", "mona").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1));

        mockMvc.perform(get("/api/students").param("search", "CS-2021").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1));

        mockMvc.perform(get("/api/students").param("search", "nobody").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0));

        String update = objectMapper.writeValueAsString(Map.of(
                "universityId", "CS-2021-001",
                "fullName", "Mona Ahmed Ali",
                "phone", "+201000000001",
                "email", "cs-2021-001@university.edu",
                "department", "Information Systems",
                "academicYear", 4
        ));
        mockMvc.perform(put("/api/students/" + id).header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content(update))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Mona Ahmed Ali"))
                .andExpect(jsonPath("$.department").value("Information Systems"))
                .andExpect(jsonPath("$.academicYear").value(4));

        mockMvc.perform(delete("/api/students/" + id).header("Authorization", token))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/students/" + id).header("Authorization", token))
                .andExpect(status().isNotFound());
    }

    @Test
    void duplicateUniversityIdIsRejected() throws Exception {
        String token = bearerToken();
        createStudent(token, "CS-2021-002", "Omar Khaled");

        String duplicate = objectMapper.writeValueAsString(Map.of(
                "universityId", "CS-2021-002",
                "fullName", "Another Student",
                "phone", "+201000000002",
                "email", "another@university.edu",
                "department", "Civil Engineering",
                "academicYear", 2
        ));

        mockMvc.perform(post("/api/students").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content(duplicate))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("University ID CS-2021-002 is already registered."));
    }

    @Test
    void invalidPayloadReturnsFieldErrors() throws Exception {
        String token = bearerToken();
        String invalid = objectMapper.writeValueAsString(Map.of(
                "universityId", "x",
                "fullName", "",
                "phone", "abc",
                "email", "not-an-email",
                "department", "",
                "academicYear", 9
        ));

        mockMvc.perform(post("/api/students").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content(invalid))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.universityId").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.academicYear").exists());
    }

    @Test
    void optionsEndpointFeedsTheQueueForm() throws Exception {
        String token = bearerToken();
        createStudent(token, "ENG-2022-010", "Salma Youssef");

        mockMvc.perform(get("/api/students/options").param("q", "salma").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].fullName").value("Salma Youssef"))
                .andExpect(jsonPath("$[0].universityId").value("ENG-2022-010"));
    }
}
