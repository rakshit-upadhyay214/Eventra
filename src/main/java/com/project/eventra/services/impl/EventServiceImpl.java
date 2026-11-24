package com.project.eventra.services.impl;

import com.project.eventra.domain.CreateEventRequest;
import com.project.eventra.domain.Event;
import com.project.eventra.domain.EventStatusEnum;
import com.project.eventra.domain.TicketType;
import com.project.eventra.domain.UpdateEventRequest;
import com.project.eventra.domain.UpdateTicketTypeRequest;
import com.project.eventra.domain.User;
import com.project.eventra.exceptions.EventNotFoundException;
import com.project.eventra.exceptions.EventUpdateException;
import com.project.eventra.exceptions.InvalidEventException;
import com.project.eventra.exceptions.TicketTypeNotFoundException;
import com.project.eventra.exceptions.UserNotFoundException;
import com.project.eventra.respository.EventRepository;
import com.project.eventra.respository.TicketRepository;
import com.project.eventra.respository.UserRepository;
import com.project.eventra.services.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EventServiceImpl implements EventService {

    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final TicketRepository ticketRepository;

    @Override
    @Transactional
    public Event createEvent(UUID organizerId, CreateEventRequest request) {
        User organizer = userRepository.findById(organizerId)
                .orElseThrow(() -> new UserNotFoundException(
                        String.format("User with ID '%s' not found", organizerId)));

        validateDates(request.getEventStart(), request.getEventEnd(), request.getSalesStart(), request.getSalesEnd());

        Event event = new Event();
        event.setName(request.getName());
        event.setEventStart(request.getEventStart());
        event.setEventEnd(request.getEventEnd());
        event.setVenue(request.getVenue());
        event.setSalesStart(request.getSalesStart());
        event.setSalesEnd(request.getSalesEnd());
        event.setStatus(request.getStatus());
        event.setOrganizer(organizer);

        List<TicketType> ticketTypes = request.getTicketTypes().stream().map(ticketTypeRequest -> {
            TicketType ticketType = new TicketType();
            ticketType.setName(ticketTypeRequest.getName());
            ticketType.setPrice(ticketTypeRequest.getPrice());
            ticketType.setDescription(ticketTypeRequest.getDescription());
            ticketType.setTotalAvailable(ticketTypeRequest.getTotalAvailable());
            ticketType.setEvent(event);
            return ticketType;
        }).toList();
        event.getTicketTypes().addAll(ticketTypes);

        return eventRepository.save(event);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Event> listEventsForOrganizer(UUID organizerId, Pageable pageable) {
        return eventRepository.findByOrganizerId(organizerId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Event> getEventForOrganizer(UUID organizerId, UUID eventId) {
        return eventRepository.findByIdAndOrganizerId(eventId, organizerId);
    }

    @Override
    @Transactional
    public Event updateEventForOrganizer(UUID organizerId, UUID eventId, UpdateEventRequest request) {
        if (request.getId() == null) {
            throw new EventUpdateException("Event ID cannot be null");
        }
        if (!eventId.equals(request.getId())) {
            throw new EventUpdateException("Cannot update the ID of an event");
        }

        Event existingEvent = eventRepository.findByIdAndOrganizerId(eventId, organizerId)
                .orElseThrow(() -> new EventNotFoundException(
                        String.format("Event with ID '%s' does not exist", eventId)));

        validateDates(request.getEventStart(), request.getEventEnd(), request.getSalesStart(), request.getSalesEnd());

        existingEvent.setName(request.getName());
        existingEvent.setEventStart(request.getEventStart());
        existingEvent.setEventEnd(request.getEventEnd());
        existingEvent.setVenue(request.getVenue());
        existingEvent.setSalesStart(request.getSalesStart());
        existingEvent.setSalesEnd(request.getSalesEnd());
        existingEvent.setStatus(request.getStatus());

        // 1. Remove ticket types that are no longer in the request (only if nothing was sold)
        Set<UUID> requestTicketTypeIds = request.getTicketTypes().stream()
                .map(UpdateTicketTypeRequest::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        List<TicketType> toRemove = existingEvent.getTicketTypes().stream()
                .filter(existing -> !requestTicketTypeIds.contains(existing.getId()))
                .toList();
        for (TicketType ticketType : toRemove) {
            if (ticketRepository.countByTicketTypeId(ticketType.getId()) > 0) {
                throw new EventUpdateException(String.format(
                        "Cannot remove ticket type '%s' because tickets have already been sold", ticketType.getName()));
            }
        }
        existingEvent.getTicketTypes().removeAll(toRemove);

        // 2. Update existing ticket types and add new ones
        Map<UUID, TicketType> existingTicketTypes = existingEvent.getTicketTypes().stream()
                .collect(Collectors.toMap(TicketType::getId, Function.identity()));

        for (UpdateTicketTypeRequest ticketTypeRequest : request.getTicketTypes()) {
            if (ticketTypeRequest.getId() == null) {
                TicketType ticketType = new TicketType();
                ticketType.setName(ticketTypeRequest.getName());
                ticketType.setPrice(ticketTypeRequest.getPrice());
                ticketType.setDescription(ticketTypeRequest.getDescription());
                ticketType.setTotalAvailable(ticketTypeRequest.getTotalAvailable());
                ticketType.setEvent(existingEvent);
                existingEvent.getTicketTypes().add(ticketType);
            } else {
                TicketType existingTicketType = existingTicketTypes.get(ticketTypeRequest.getId());
                if (existingTicketType == null) {
                    throw new TicketTypeNotFoundException(String.format(
                            "Ticket type with ID '%s' does not exist for this event", ticketTypeRequest.getId()));
                }
                long sold = ticketRepository.countByTicketTypeId(existingTicketType.getId());
                if (ticketTypeRequest.getTotalAvailable() < sold) {
                    throw new EventUpdateException(String.format(
                            "Ticket type '%s' already has %d tickets sold; total available cannot be lower",
                            existingTicketType.getName(), sold));
                }
                existingTicketType.setName(ticketTypeRequest.getName());
                existingTicketType.setPrice(ticketTypeRequest.getPrice());
                existingTicketType.setDescription(ticketTypeRequest.getDescription());
                existingTicketType.setTotalAvailable(ticketTypeRequest.getTotalAvailable());
            }
        }

        return eventRepository.save(existingEvent);
    }

    @Override
    @Transactional
    public void deleteEventForOrganizer(UUID organizerId, UUID eventId) {
        Event event = eventRepository.findByIdAndOrganizerId(eventId, organizerId)
                .orElseThrow(() -> new EventNotFoundException(
                        String.format("Event with ID '%s' does not exist", eventId)));

        if (ticketRepository.existsByTicketTypeEventId(eventId)) {
            throw new EventUpdateException(
                    "Cannot delete an event that already has tickets sold; set its status to CANCELLED instead");
        }
        eventRepository.delete(event);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Event> listPublishedEvents(Pageable pageable) {
        return eventRepository.findByStatus(EventStatusEnum.PUBLISHED, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Event> searchPublishedEvents(String query, Pageable pageable) {
        return eventRepository.searchEvents(query.trim(), pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Event> getPublishedEvent(UUID eventId) {
        return eventRepository.findByIdAndStatus(eventId, EventStatusEnum.PUBLISHED);
    }

    private void validateDates(LocalDateTime eventStart, LocalDateTime eventEnd,
                               LocalDateTime salesStart, LocalDateTime salesEnd) {
        if (eventStart != null && eventEnd != null && eventEnd.isBefore(eventStart)) {
            throw new InvalidEventException("Event end must be after event start");
        }
        if (salesStart != null && salesEnd != null && salesEnd.isBefore(salesStart)) {
            throw new InvalidEventException("Sales end must be after sales start");
        }
    }
}
