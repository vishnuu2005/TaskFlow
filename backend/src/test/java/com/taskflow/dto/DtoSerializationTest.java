package com.taskflow.dto;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DtoSerializationTest {

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void authResponse_SerializesTokenAndRole() throws Exception {
        AuthResponse dto = new AuthResponse("tok", "Bearer", "STUDENT", "Alice", "alice@taskflow.com");
        String json = mapper.writeValueAsString(dto);
        assertTrue(json.contains("\"token\":\"tok\""));
        assertTrue(json.contains("\"role\":\"STUDENT\""));
    }

    @Test
    void subTaskDto_RoundTripsThroughJson() throws Exception {
        SubTaskDto dto = new SubTaskDto(1L, "Check logs", true);
        String json = mapper.writeValueAsString(dto);
        SubTaskDto parsed = mapper.readValue(json, SubTaskDto.class);
        assertEquals("Check logs", parsed.title());
        assertTrue(parsed.completed());
    }
}
