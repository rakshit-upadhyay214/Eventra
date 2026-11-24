package com.project.eventra.services.impl;

import com.project.eventra.domain.Event;
import com.project.eventra.domain.EventStatusEnum;
import com.project.eventra.domain.QrCode;
import com.project.eventra.domain.QrCodeStatusEnum;
import com.project.eventra.domain.Ticket;
import com.project.eventra.domain.TicketStatusEnum;
import com.project.eventra.domain.TicketValidation;
import com.project.eventra.domain.TicketValidationEnum;
import com.project.eventra.domain.TicketValidationMethodEnum;
import com.project.eventra.exceptions.QrCodeNotFoundException;
import com.project.eventra.exceptions.TicketNotFoundException;
import com.project.eventra.respository.QrCodeRepository;
import com.project.eventra.respository.TicketRepository;
import com.project.eventra.respository.TicketValidationRepository;
import com.project.eventra.services.TicketValidationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TicketValidationServiceImpl implements TicketValidationService {

    private final QrCodeRepository qrCodeRepository;
    private final TicketRepository ticketRepository;
    private final TicketValidationRepository ticketValidationRepository;

    @Override
    @Transactional
    public TicketValidation validateTicketByQrCode(UUID qrCodeId) {
        QrCode qrCode = qrCodeRepository.findByIdAndStatus(qrCodeId, QrCodeStatusEnum.ACTIVE)
                .orElseThrow(() -> new QrCodeNotFoundException(
                        String.format("QR code with ID '%s' was not found", qrCodeId)));

        return validateTicket(qrCode.getTicket(), TicketValidationMethodEnum.QR_SCAN);
    }

    @Override
    @Transactional
    public TicketValidation validateTicketManually(UUID ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new TicketNotFoundException(
                        String.format("Ticket with ID '%s' was not found", ticketId)));

        return validateTicket(ticket, TicketValidationMethodEnum.MANUAL);
    }

    private TicketValidation validateTicket(Ticket ticket, TicketValidationMethodEnum method) {
        TicketValidation ticketValidation = new TicketValidation();
        ticketValidation.setTicket(ticket);
        ticketValidation.setValidationMethod(method);
        ticketValidation.setStatus(determineStatus(ticket));

        ticket.getValidations().add(ticketValidation);
        return ticketValidationRepository.save(ticketValidation);
    }

    private TicketValidationEnum determineStatus(Ticket ticket) {
        Event event = ticket.getTicketType().getEvent();

        if (ticket.getStatus() != TicketStatusEnum.PURCHASED || event.getStatus() == EventStatusEnum.CANCELLED) {
            return TicketValidationEnum.INVALID;
        }
        if (event.getStatus() == EventStatusEnum.COMPLETED
                || (event.getEventEnd() != null && LocalDateTime.now().isAfter(event.getEventEnd()))) {
            return TicketValidationEnum.EXPIRED;
        }
        // A ticket admits one person once: any earlier successful validation makes it invalid
        boolean alreadyUsed = ticket.getValidations().stream()
                .anyMatch(v -> v.getStatus() == TicketValidationEnum.VALID);
        return alreadyUsed ? TicketValidationEnum.INVALID : TicketValidationEnum.VALID;
    }
}
