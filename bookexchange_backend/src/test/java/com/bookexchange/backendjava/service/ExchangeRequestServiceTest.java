package com.bookexchange.backendjava.service;

import com.bookexchange.backendjava.model.ExchangeRequest;
import com.bookexchange.backendjava.repository.ExchangeRequestRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExchangeRequestServiceTest {

    @Mock
    private ExchangeRequestRepository requestRepository;

    @Mock
    private BookService bookService;

    private ExchangeRequestService service;

    @BeforeEach
    void setUp() {
        service = new ExchangeRequestService(requestRepository, bookService);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("12", null, List.of()));
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void acceptRequest_PendingRequestByRecipient_AcceptsAndSwapsBooks() {
        when(requestRepository.findById(501L)).thenReturn(Optional.of(request("pending")));
        when(requestRepository.transitionPending(501L, "accepted")).thenReturn(1);
        when(bookService.updateOwnerAndStatus(208L, 7L, "hidden")).thenReturn(true);
        when(bookService.updateOwnerAndStatus(103L, 12L, "hidden")).thenReturn(true);

        assertTrue(service.acceptRequest(501L));

        verify(bookService).updateOwnerAndStatus(208L, 7L, "hidden");
        verify(bookService).updateOwnerAndStatus(103L, 12L, "hidden");
    }

    @Test
    void acceptRequest_TerminalRequest_DoesNotChangeBooks() {
        when(requestRepository.findById(501L)).thenReturn(Optional.of(request("rejected")));

        assertFalse(service.acceptRequest(501L));

        verify(bookService, never()).updateOwnerAndStatus(anyLong(), anyLong(), anyString());
    }

    @Test
    void rejectRequest_PendingRequestByRecipient_RejectsAndRestoresBooks() {
        ExchangeRequest request = request("pending");
        when(requestRepository.findById(501L)).thenReturn(Optional.of(request));
        when(requestRepository.transitionPending(501L, "rejected")).thenReturn(1);
        when(bookService.updateOwnerAndStatus(208L, 12L, "available")).thenReturn(true);
        when(bookService.updateOwnerAndStatus(103L, 7L, "available")).thenReturn(true);

        assertTrue(service.rejectRequest(501L));

        verify(bookService).updateOwnerAndStatus(208L, 12L, "available");
        verify(bookService).updateOwnerAndStatus(103L, 7L, "available");
    }

    @Test
    void rejectRequest_TerminalRequest_DoesNotChangeBooks() {
        when(requestRepository.findById(501L)).thenReturn(Optional.of(request("accepted")));
        when(requestRepository.transitionPending(501L, "rejected")).thenReturn(0);

        assertFalse(service.rejectRequest(501L));

        verify(bookService, never()).updateOwnerAndStatus(anyLong(), anyLong(), anyString());
    }

    @Test
    void cancelRequest_PendingRequestByRequester_CancelsAndRestoresBooks() {
        ExchangeRequest request = request("pending");
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("7", null, List.of()));
        when(requestRepository.findById(501L)).thenReturn(Optional.of(request));
        when(requestRepository.transitionPending(501L, "cancelled")).thenReturn(1);
        when(bookService.updateOwnerAndStatus(208L, 12L, "available")).thenReturn(true);
        when(bookService.updateOwnerAndStatus(103L, 7L, "available")).thenReturn(true);

        assertTrue(service.cancelRequest(501L));

        verify(bookService).updateOwnerAndStatus(208L, 12L, "available");
        verify(bookService).updateOwnerAndStatus(103L, 7L, "available");
    }

    @Test
    void cancelRequest_TerminalRequest_DoesNotChangeBooks() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("7", null, List.of()));
        when(requestRepository.findById(501L)).thenReturn(Optional.of(request("rejected")));
        when(requestRepository.transitionPending(501L, "cancelled")).thenReturn(0);

        assertFalse(service.cancelRequest(501L));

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
