package com.project.eventra.services;

import com.project.eventra.domain.Ticket;

import java.util.UUID;

public interface TicketTypeService {

    Ticket purchaseTicket(UUID userId, UUID eventId, UUID ticketTypeId);
}
