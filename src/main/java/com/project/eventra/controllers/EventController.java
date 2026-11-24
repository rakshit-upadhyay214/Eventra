package com.project.eventra.controllers;

import com.project.eventra.domain.CreateEventRequest;
import com.project.eventra.domain.Event;
import com.project.eventra.domain.UpdateEventRequest;
import com.project.eventra.domain.dtos.CreateEventRequestDto;
import com.project.eventra.domain.dtos.EventDto;
import com.project.eventra.domain.dtos.UpdateEventRequestDto;
import com.project.eventra.mappers.EventMapper;
import com.project.eventra.services.EventService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

import static com.project.eventra.util.JwtUtil.parseUserId;

/**
 * Event management for organizers (ROLE_ORGANIZER). Organizers only ever see their own events.
 */
@RestController
@RequestMapping("/api/v1/events")
@RequiredArgsConstructor
public class EventController {

    private final EventMapper eventMapper;
    private final EventService eventService;

    @PostMapping
    public ResponseEntity<EventDto> createEvent(@AuthenticationPrincipal Jwt jwt,
                                                @Valid @RequestBody CreateEventRequestDto createEventRequestDto) {
        CreateEventRequest createEventRequest = eventMapper.fromDto(createEventRequestDto);
        Event createdEvent = eventService.createEvent(parseUserId(jwt), createEventRequest);
        return new ResponseEntity<>(eventMapper.toEventDto(createdEvent), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<Page<EventDto>> listEvents(@AuthenticationPrincipal Jwt jwt, Pageable pageable) {
        Page<Event> events = eventService.listEventsForOrganizer(parseUserId(jwt), pageable);
        return ResponseEntity.ok(events.map(eventMapper::toEventDto));
    }

    @GetMapping(value = "/{eventId}", headers = "key=val", params = )
    public ResponseEntity<EventDto> getEvent(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID eventId) {
        return eventService.getEventForOrganizer(parseUserId(jwt), eventId)
                .map(eventMapper::toEventDto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{eventId}")
    public ResponseEntity<EventDto> updateEvent(@AuthenticationPrincipal Jwt jwt,
                                                @PathVariable UUID eventId,
                                                @Valid @RequestBody UpdateEventRequestDto updateEventRequestDto) {
        UpdateEventRequest updateEventRequest = eventMapper.fromDto(updateEventRequestDto);
        Event updatedEvent = eventService.updateEventForOrganizer(parseUserId(jwt), eventId, updateEventRequest);
        return ResponseEntity.ok(eventMapper.toEventDto(updatedEvent));
    }

    @DeleteMapping("/{eventId}")
    public ResponseEntity<Void> deleteEvent(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID eventId) {
        eventService.deleteEventForOrganizer(parseUserId(jwt), eventId);
        return ResponseEntity.noContent().build();
    }
}
