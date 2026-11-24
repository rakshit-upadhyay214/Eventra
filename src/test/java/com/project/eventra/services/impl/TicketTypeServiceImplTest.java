package com.project.eventra.services.impl;

import com.project.eventra.domain.Event;
import com.project.eventra.domain.EventStatusEnum;
import com.project.eventra.domain.Ticket;
import com.project.eventra.domain.TicketStatusEnum;
import com.project.eventra.domain.TicketType;
import com.project.eventra.domain.User;
import com.project.eventra.exceptions.TicketSalesClosedException;
import com.project.eventra.exceptions.TicketTypeNotFoundException;
import com.project.eventra.exceptions.TicketsSoldOutException;
import com.project.eventra.respository.TicketRepository;
import com.project.eventra.respository.TicketTypeRepository;
import com.project.eventra.respository.UserRepository;
import com.project.eventra.services.QrCodeService;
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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TicketTypeServiceImplTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private TicketTypeRepository ticketTypeRepository;
    @Mock
    private TicketRepository ticketRepository;
    @Mock
    private QrCodeService qrCodeService;

    @InjectMocks
    private TicketTypeServiceImpl ticketTypeService;

    private final UUID userId = UUID.randomUUID();
    private final UUID eventId = UUID.randomUUID();
    private final UUID ticketTypeId = UUID.randomUUID();

    private User user;
    private Event event;
    private TicketType ticketType;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(userId);

        event = new Event();
        event.setId(eventId);
        event.setStatus(EventStatusEnum.PUBLISHED);

        ticketType = new TicketType();
        ticketType.setId(ticketTypeId);
        ticketType.setName("General");
        ticketType.setTotalAvailable(2);
        ticketType.setEvent(event);
    }

    @Test
    void purchaseTicket_createsTicketAndQrCode() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(ticketTypeRepository.findByIdWithLock(ticketTypeId)).thenReturn(Optional.of(ticketType));
        when(ticketRepository.countByTicketTypeId(ticketTypeId)).thenReturn(1L);
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(inv -> inv.getArgument(0));

        Ticket ticket = ticketTypeService.purchaseTicket(userId, eventId, ticketTypeId);

        assertEquals(TicketStatusEnum.PURCHASED, ticket.getStatus());
        assertEquals(user, ticket.getPurchaser());
        assertEquals(ticketType, ticket.getTicketType());
        verify(qrCodeService).generateQrCode(ticket);
    }

    @Test
    void purchaseTicket_whenSoldOut_throws() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(ticketTypeRepository.findByIdWithLock(ticketTypeId)).thenReturn(Optional.of(ticketType));
        when(ticketRepository.countByTicketTypeId(ticketTypeId)).thenReturn(2L);

        assertThrows(TicketsSoldOutException.class,
                () -> ticketTypeService.purchaseTicket(userId, eventId, ticketTypeId));
        verify(ticketRepository, never()).save(any());
    }

    @Test
    void purchaseTicket_whenTicketTypeBelongsToAnotherEvent_throws() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(ticketTypeRepository.findByIdWithLock(ticketTypeId)).thenReturn(Optional.of(ticketType));

        assertThrows(TicketTypeNotFoundException.class,
                () -> ticketTypeService.purchaseTicket(userId, UUID.randomUUID(), ticketTypeId));
    }

    @Test
    void purchaseTicket_whenEventNotPublished_throws() {
        event.setStatus(EventStatusEnum.DRAFT);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(ticketTypeRepository.findByIdWithLock(ticketTypeId)).thenReturn(Optional.of(ticketType));

        assertThrows(TicketSalesClosedException.class,
                () -> ticketTypeService.purchaseTicket(userId, eventId, ticketTypeId));
    }

    @Test
    void purchaseTicket_whenSalesEnded_throws() {
        event.setSalesEnd(LocalDateTime.now().minusDays(1));
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(ticketTypeRepository.findByIdWithLock(ticketTypeId)).thenReturn(Optional.of(ticketType));

        assertThrows(TicketSalesClosedException.class,
                () -> ticketTypeService.purchaseTicket(userId, eventId, ticketTypeId));
    }
}
