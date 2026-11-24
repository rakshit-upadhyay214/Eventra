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
import com.project.eventra.exceptions.UserNotFoundException;
import com.project.eventra.respository.TicketRepository;
import com.project.eventra.respository.TicketTypeRepository;
import com.project.eventra.respository.UserRepository;
import com.project.eventra.services.QrCodeService;
import com.project.eventra.services.TicketTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TicketTypeServiceImpl implements TicketTypeService {

    private final UserRepository userRepository;
    private final TicketTypeRepository ticketTypeRepository;
    private final TicketRepository ticketRepository;
    private final QrCodeService qrCodeService;

    @Override
    @Transactional
    public Ticket purchaseTicket(UUID userId, UUID eventId, UUID ticketTypeId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(
                        String.format("User with ID '%s' was not found", userId)));

        // Row lock held until the transaction commits -> no overselling under concurrent purchases
        TicketType ticketType = ticketTypeRepository.findByIdWithLock(ticketTypeId)
                .filter(tt -> tt.getEvent() != null && tt.getEvent().getId().equals(eventId))
                .orElseThrow(() -> new TicketTypeNotFoundException(
                        String.format("Ticket type with ID '%s' was not found for event '%s'", ticketTypeId, eventId)));

        Event event = ticketType.getEvent();
        if (event.getStatus() != EventStatusEnum.PUBLISHED) {
            throw new TicketSalesClosedException("Tickets can only be purchased for published events");
        }
        LocalDateTime now = LocalDateTime.now();
        if (event.getSalesStart() != null && now.isBefore(event.getSalesStart())) {
            throw new TicketSalesClosedException("Ticket sales for this event have not started yet");
        }
        if (event.getSalesEnd() != null && now.isAfter(event.getSalesEnd())) {
            throw new TicketSalesClosedException("Ticket sales for this event have ended");
        }

        long purchasedTickets = ticketRepository.countByTicketTypeId(ticketTypeId);
        if (purchasedTickets + 1 > ticketType.getTotalAvailable()) {
            throw new TicketsSoldOutException(
                    String.format("Ticket type '%s' is sold out", ticketType.getName()));
        }

        Ticket ticket = new Ticket();
        ticket.setStatus(TicketStatusEnum.PURCHASED);
        ticket.setTicketType(ticketType);
        ticket.setPurchaser(user);

        Ticket savedTicket = ticketRepository.save(ticket);
        qrCodeService.generateQrCode(savedTicket);

        return savedTicket;
    }
}
