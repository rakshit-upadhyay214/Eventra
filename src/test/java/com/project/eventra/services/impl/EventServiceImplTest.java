package com.project.eventra.services.impl;

import com.project.eventra.domain.Event;
import com.project.eventra.domain.EventStatusEnum;
import com.project.eventra.domain.TicketType;
import com.project.eventra.domain.UpdateEventRequest;
import com.project.eventra.domain.UpdateTicketTypeRequest;
import com.project.eventra.exceptions.EventUpdateException;
import com.project.eventra.respository.EventRepository;
import com.project.eventra.respository.TicketRepository;
import com.project.eventra.respository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EventServiceImplTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private EventRepository eventRepository;
    @Mock
    private TicketRepository ticketRepository;

    @InjectMocks
    private EventServiceImpl eventService;

    private final UUID organizerId = UUID.randomUUID();
    private final UUID eventId = UUID.randomUUID();
    private Event event;
    private TicketType vip;
    private TicketType general;

    @BeforeEach
    void setUp() {
        event = new Event();
        event.setId(eventId);
        event.setStatus(EventStatusEnum.DRAFT);
        event.setTicketTypes(new ArrayList<>());

        vip = new TicketType();
        vip.setId(UUID.randomUUID());
        vip.setName("VIP");
        vip.setEvent(event);

        general = new TicketType();
        general.setId(UUID.randomUUID());
        general.setName("General");
        general.setEvent(event);

        event.getTicketTypes().addAll(List.of(vip, general));
    }

    private UpdateEventRequest request(List<UpdateTicketTypeRequest> ticketTypes) {
        UpdateEventRequest request = new UpdateEventRequest();
        request.setId(eventId);
        request.setName("Updated");
        request.setVenue("Indore");
        request.setStatus(EventStatusEnum.PUBLISHED);
        request.setTicketTypes(ticketTypes);
        return request;
    }

    @Test
    void update_updatesExisting_addsNew_removesMissing() {
        when(eventRepository.findByIdAndOrganizerId(eventId, organizerId)).thenReturn(Optional.of(event));
        when(ticketRepository.countByTicketTypeId(any())).thenReturn(0L);
        when(eventRepository.save(any(Event.class))).thenAnswer(inv -> inv.getArgument(0));

        UpdateEventRequest request = request(List.of(
                new UpdateTicketTypeRequest(vip.getId(), "VIP Gold", 999.0, null, 50),
                new UpdateTicketTypeRequest(null, "Student", 99.0, null, 100)));

        Event updated = eventService.updateEventForOrganizer(organizerId, eventId, request);

        assertEquals("Updated", updated.getName());
        assertEquals(EventStatusEnum.PUBLISHED, updated.getStatus());
        assertEquals(2, updated.getTicketTypes().size());
        assertTrue(updated.getTicketTypes().stream().anyMatch(t -> t.getName().equals("VIP Gold")));
        assertTrue(updated.getTicketTypes().stream().anyMatch(t -> t.getName().equals("Student") && t.getEvent() == event));
        assertTrue(updated.getTicketTypes().stream().noneMatch(t -> t.getName().equals("General")));
    }

    @Test
    void update_cannotRemoveTicketTypeWithSoldTickets() {
        when(eventRepository.findByIdAndOrganizerId(eventId, organizerId)).thenReturn(Optional.of(event));
        when(ticketRepository.countByTicketTypeId(general.getId())).thenReturn(3L);

        UpdateEventRequest request = request(List.of(
                new UpdateTicketTypeRequest(vip.getId(), "VIP", 999.0, null, 50)));

        assertThrows(EventUpdateException.class,
                () -> eventService.updateEventForOrganizer(organizerId, eventId, request));
    }

    @Test
    void update_withMismatchedId_throws() {
        UpdateEventRequest request = request(List.of());
        request.setId(UUID.randomUUID());

        assertThrows(EventUpdateException.class,
                () -> eventService.updateEventForOrganizer(organizerId, eventId, request));
    }
}
