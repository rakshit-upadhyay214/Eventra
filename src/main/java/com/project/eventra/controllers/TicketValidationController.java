package com.project.eventra.controllers;

import com.project.eventra.domain.TicketValidation;
import com.project.eventra.domain.TicketValidationMethodEnum;
import com.project.eventra.domain.dtos.TicketValidationRequestDto;
import com.project.eventra.domain.dtos.TicketValidationResponseDto;
import com.project.eventra.mappers.TicketValidationMapper;
import com.project.eventra.services.TicketValidationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Ticket validation at the venue entrance, for staff (ROLE_STAFF).
 */
@RestController
@RequestMapping("/api/v1/ticket-validations")
@RequiredArgsConstructor
public class TicketValidationController {

    private final TicketValidationService ticketValidationService;
    private final TicketValidationMapper ticketValidationMapper;

    @PostMapping
    public ResponseEntity<TicketValidationResponseDto> validateTicket(
            @Valid @RequestBody TicketValidationRequestDto request) {
        TicketValidation ticketValidation = request.getMethod() == TicketValidationMethodEnum.MANUAL
                ? ticketValidationService.validateTicketManually(request.getId())
                : ticketValidationService.validateTicketByQrCode(request.getId());

        return ResponseEntity.ok(ticketValidationMapper.toTicketValidationResponseDto(ticketValidation));
    }
}
