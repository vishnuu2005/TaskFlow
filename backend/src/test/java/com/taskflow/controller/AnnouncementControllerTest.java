package com.taskflow.controller;

import com.taskflow.dto.AnnouncementRequest;
import com.taskflow.dto.AnnouncementResponse;
import com.taskflow.service.AnnouncementService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AnnouncementControllerTest {

    @Mock private AnnouncementService announcementService;
    private AnnouncementController controller;

    @BeforeEach
    void setUp() {
        controller = new AnnouncementController(announcementService);
    }

    @Test
    void getAnnouncements_ReturnsOk() {
        when(announcementService.getAnnouncements(null)).thenReturn(Collections.emptyList());
        ResponseEntity<List<AnnouncementResponse>> res = controller.getAnnouncements(null);
        assertEquals(HttpStatus.OK, res.getStatusCode());
    }

    @Test
    void createAnnouncement_ReturnsCreated() {
        AnnouncementRequest req = new AnnouncementRequest("Notice", "Body", null, "NORMAL");
        AnnouncementResponse resp = new AnnouncementResponse(1L, "Notice", "Body", null, null, null, 1L, "Admin", "ADMIN", "NORMAL", "2026-12-10");
        when(announcementService.createAnnouncement(req)).thenReturn(resp);

        ResponseEntity<AnnouncementResponse> res = controller.createAnnouncement(req);
        assertEquals(HttpStatus.CREATED, res.getStatusCode());
        assertEquals("Notice", res.getBody().title());
    }
}
