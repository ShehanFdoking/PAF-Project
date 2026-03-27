package com.paf.smartcampus.facilities;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.paf.smartcampus.facilities.domain.ResourceStatus;
import com.paf.smartcampus.facilities.domain.ResourceType;
import com.paf.smartcampus.facilities.dto.ResourceRequest;
import com.paf.smartcampus.facilities.dto.ResourceStatusUpdateRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ResourceControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldCreateAndQueryAndUpdateAndDeleteResource() throws Exception {
        ResourceRequest request = new ResourceRequest(
                "Lab A1",
                ResourceType.LAB,
                60,
                "Block A - Level 1",
                LocalTime.of(8, 0),
                LocalTime.of(18, 0),
                ResourceStatus.ACTIVE,
                "Computer laboratory"
        );

        String createBody = mockMvc.perform(post("/api/v1/resources")
                        .with(SecurityMockMvcRequestPostProcessors.httpBasic("admin", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Lab A1"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long resourceId = objectMapper.readTree(createBody).get("id").asLong();

        mockMvc.perform(get("/api/v1/resources")
                        .with(SecurityMockMvcRequestPostProcessors.httpBasic("user", "user123"))
                        .param("type", "LAB")
                        .param("minCapacity", "40")
                        .param("location", "block a"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(resourceId));

        ResourceRequest update = new ResourceRequest(
                "Lab A1 Updated",
                ResourceType.LAB,
                70,
                "Block A - Level 1",
                LocalTime.of(8, 30),
                LocalTime.of(19, 0),
                ResourceStatus.ACTIVE,
                "Upgraded computers"
        );

        mockMvc.perform(put("/api/v1/resources/{id}", resourceId)
                        .with(SecurityMockMvcRequestPostProcessors.httpBasic("admin", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(update)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Lab A1 Updated"));

        ResourceStatusUpdateRequest statusUpdate = new ResourceStatusUpdateRequest(ResourceStatus.OUT_OF_SERVICE);
        mockMvc.perform(patch("/api/v1/resources/{id}/status", resourceId)
                        .with(SecurityMockMvcRequestPostProcessors.httpBasic("admin", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(statusUpdate)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("OUT_OF_SERVICE"));

        mockMvc.perform(delete("/api/v1/resources/{id}", resourceId)
                        .with(SecurityMockMvcRequestPostProcessors.httpBasic("admin", "admin123")))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldRejectCreateForNonAdmin() throws Exception {
        ResourceRequest request = new ResourceRequest(
                "Hall B",
                ResourceType.LECTURE_HALL,
                200,
                "Block B",
                LocalTime.of(8, 0),
                LocalTime.of(17, 0),
                ResourceStatus.ACTIVE,
                null
        );

        mockMvc.perform(post("/api/v1/resources")
                        .with(SecurityMockMvcRequestPostProcessors.httpBasic("user", "user123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldValidateAvailabilityWindow() throws Exception {
        ResourceRequest invalidRequest = new ResourceRequest(
                "Cam 01",
                ResourceType.EQUIPMENT,
                1,
                "Media Store",
                LocalTime.of(12, 0),
                LocalTime.of(10, 0),
                ResourceStatus.ACTIVE,
                "Camera"
        );

        mockMvc.perform(post("/api/v1/resources")
                        .with(SecurityMockMvcRequestPostProcessors.httpBasic("admin", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("availabilityStart must be earlier than availabilityEnd"));
    }
}
