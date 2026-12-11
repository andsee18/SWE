package com.bookexchange.backendjava.controller;

import com.bookexchange.backendjava.model.ExchangeRequest;
import com.bookexchange.backendjava.repository.ExchangeRequestRepository;
import com.bookexchange.backendjava.service.BookService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class ExchangeRequestDecisionIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ExchangeRequestRepository requestRepository;

    @MockBean
    private BookService bookService;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("12", null, List.of()));
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("T-7: reject a pending request through the HTTP endpoint")
    void rejectPendingRequest_Returns200AndRestoresBooks() throws Exception {
        when(requestRepository.findById(501L)).thenReturn(Optional.of(request("pending")));
        when(requestRepository.transitionPending(501L, "rejected")).thenReturn(1);
        when(bookService.updateOwnerAndStatus(208L, 12L, "available")).thenReturn(true);
        when(bookService.updateOwnerAndStatus(103L, 7L, "available")).thenReturn(true);

        mockMvc.perform(post("/api/exchange/501/reject"))
                .andExpect(status().isOk())
                .andExpect(content().string("Exchange request rejected."));

        verify(bookService).updateOwnerAndStatus(208L, 12L, "available");
        verify(bookService).updateOwnerAndStatus(103L, 7L, "available");
    }

    @Test
    @DisplayName("T-8: return HTTP 400 for a terminal request without changing books")
    void rejectTerminalRequest_Returns400WithoutChangingBooks() throws Exception {
        when(requestRepository.findById(501L)).thenReturn(Optional.of(request("accepted")));
        when(requestRepository.transitionPending(501L, "rejected")).thenReturn(0);

        mockMvc.perform(post("/api/exchange/501/reject"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Failed to reject request or request not found/pending."));

        verify(requestRepository).transitionPending(501L, "rejected");
        verify(bookService, never()).updateOwnerAndStatus(anyLong(), anyLong(), anyString());
    }

    private ExchangeRequest request(String status) {
        ExchangeRequest request = new ExchangeRequest();
        request.setId(501L);
        request.setRequestedBookId(208L);
        request.setOfferedBookId(103L);
        request.setRequesterId(7L);
        request.setRecipientId(12L);
        request.setStatus(status);
        return request;
    }
}
