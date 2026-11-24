package com.project.eventra.services.impl;

import com.project.eventra.domain.Event;
import com.project.eventra.domain.EventStatusEnum;
import com.project.eventra.domain.QrCode;
import com.project.eventra.domain.QrCodeStatusEnum;
import com.project.eventra.domain.Ticket;
import com.project.eventra.domain.TicketStatusEnum;
import com.project.eventra.domain.TicketType;
import com.project.eventra.domain.TicketValidation;
import com.project.eventra.domain.TicketValidationEnum;
import com.project.eventra.domain.TicketValidationMethodEnum;
import com.project.eventra.exceptions.QrCodeNotFoundException;
import com.project.eventra.respository.QrCodeRepository;
import com.project.eventra.respository.TicketRepository;
import com.project.eventra.respository.TicketValidationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TicketValidationServiceImplTest {

    @Mock
    private QrCodeRepository qrCodeRepository;
    @Mock
    private TicketRepository ticketRepository;
    @Mock
    private TicketValidationRepository ticketValidationRepository;

    @InjectMocks
    private TicketValidationServiceImpl ticketValidationService;

    private Event event;
    private Ticket ticket;

    @BeforeEach
    void setUp() {
        event = new Event();
        event.setStatus(EventStatusEnum.PUBLISHED);

        TicketType ticketType = new TicketType();
        ticketType.setEvent(event);

        ticket = new Ticket();
        ticket.setId(UUID.randomUUID());
        ticket.setStatus(TicketStatusEnum.PURCHASED);
        ticket.setTicketType(ticketType);

        lenient().when(ticketValidationRepository.save(any(TicketValidation.class)))
                .thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void manualValidation_firstTime_isValid_secondTime_isInvalid() {
        when(ticketRepository.findById(ticket.getId())).thenReturn(Optional.of(ticket));

        TicketValidation first = ticketValidationService.validateTicketManually(ticket.getId());
        TicketValidation second = ticketValidationService.validateTicketManually(ticket.getId());

        assertEquals(TicketValidationEnum.VALID, first.getStatus());
        assertEquals(TicketValidationMethodEnum.MANUAL, first.getValidationMethod());
        assertEquals(TicketValidationEnum.INVALID, second.getStatus());
    }

    @Test
    void qrValidation_usesTicketOfActiveQrCode() {
        QrCode qrCode = new QrCode();
        qrCode.setId(UUID.randomUUID());
        qrCode.setStatus(QrCodeStatusEnum.ACTIVE);
        qrCode.setTicket(ticket);
        when(qrCodeRepository.findByIdAndStatus(qrCode.getId(), QrCodeStatusEnum.ACTIVE)).thenReturn(Optional.of(qrCode));

        TicketValidation validation = ticketValidationService.validateTicketByQrCode(qrCode.getId());

        assertEquals(TicketValidationEnum.VALID, validation.getStatus());
        assertEquals(TicketValidationMethodEnum.QR_SCAN, validation.getValidationMethod());
        assertEquals(ticket, validation.getTicket());
    }

    @Test
    void qrValidation_unknownQrCode_throws() {
        UUID qrCodeId = UUID.randomUUID();
        when(qrCodeRepository.findByIdAndStatus(qrCodeId, QrCodeStatusEnum.ACTIVE)).thenReturn(Optional.empty());

        assertThrows(QrCodeNotFoundException.class, () -> ticketValidationService.validateTicketByQrCode(qrCodeId));
    }

    @Test
    void validation_afterEventEnded_isExpired() {
        event.setEventEnd(LocalDateTime.now().minusHours(1));
        when(ticketRepository.findById(ticket.getId())).thenReturn(Optional.of(ticket));

        assertEquals(TicketValidationEnum.EXPIRED,
                ticketValidationService.validateTicketManually(ticket.getId()).getStatus());
    }

    @Test
    void validation_cancelledTicket_isInvalid() {
        ticket.setStatus(TicketStatusEnum.CANCELLED);
        when(ticketRepository.findById(ticket.getId())).thenReturn(Optional.of(ticket));

        assertEquals(TicketValidationEnum.INVALID,
                ticketValidationService.validateTicketManually(ticket.getId()).getStatus());
    }
}
