package com.project.eventra.controllers;

import com.project.eventra.services.TicketTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

import static com.project.eventra.util.JwtUtil.parseUserId;

/**
 * Ticket purchase for any authenticated user.
 */
@RestController
@RequestMapping("/api/v1/events/{eventId}/ticket-types")
@RequiredArgsConstructor
public class TicketTypeController {

    private final TicketTypeService ticketTypeService;

    @PostMapping("/{ticketTypeId}/tickets")
    public ResponseEntity<Void> purchaseTicket(@AuthenticationPrincipal Jwt jwt,
                                               @PathVariable UUID eventId,
                                               @PathVariable UUID ticketTypeId) {
        ticketTypeService.purchaseTicket(parseUserId(jwt), eventId, ticketTypeId);
        // No body: the frontend only needs to know the purchase succeeded
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
