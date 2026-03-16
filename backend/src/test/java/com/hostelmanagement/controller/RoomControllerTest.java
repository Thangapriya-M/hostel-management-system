package com.hostelmanagement.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hostelmanagement.entity.Room;
import com.hostelmanagement.service.RoomService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RoomController.class)
@DisplayName("RoomController Integration Tests")
class RoomControllerTest {

    @Autowired MockMvc     mockMvc;
    @Autowired ObjectMapper objectMapper;
    @MockBean  RoomService  roomService;

    private Room buildRoom() {
        return Room.builder()
                .roomId(1L)
                .roomNumber("A-101")
                .capacity(2)
                .availabilityStatus(Room.AvailabilityStatus.AVAILABLE)
                .build();
    }

    @Test
    @WithMockUser
    @DisplayName("GET /api/rooms returns 200 with list of rooms")
    void getAllRooms_returns200() throws Exception {
        when(roomService.getAllRooms()).thenReturn(List.of(buildRoom()));

        mockMvc.perform(get("/api/rooms"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].roomNumber").value("A-101"))
                .andExpect(jsonPath("$[0].capacity").value(2));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /api/rooms/{id} returns 200 when found")
    void getRoomById_found_returns200() throws Exception {
        when(roomService.getRoomById(1L)).thenReturn(Optional.of(buildRoom()));

        mockMvc.perform(get("/api/rooms/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roomId").value(1));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /api/rooms/{id} returns 404 when not found")
    void getRoomById_notFound_returns404() throws Exception {
        when(roomService.getRoomById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/rooms/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    @DisplayName("POST /api/rooms returns 201 on creation")
    void createRoom_returns201() throws Exception {
        Room newRoom = buildRoom();
        when(roomService.createRoom(any(Room.class))).thenReturn(newRoom);

        mockMvc.perform(post("/api/rooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newRoom)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.roomNumber").value("A-101"));
    }
}
