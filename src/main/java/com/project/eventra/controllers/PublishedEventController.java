package com.project.eventra.controllers;

import com.project.eventra.domain.Event;
import com.project.eventra.domain.dtos.PublishedEventDetailsDto;
import com.project.eventra.domain.dtos.PublishedEventSummaryDto;
import com.project.eventra.mappers.EventMapper;
import com.project.eventra.services.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Public, unauthenticated browsing of published events.
 */
@RestController
@RequestMapping("/api/v1/published-events")
@RequiredArgsConstructor
public class PublishedEventController {

    private final EventService eventService;
    private final EventMapper eventMapper;

    @GetMapping
    public ResponseEntity<Page<PublishedEventSummaryDto>> listPublishedEvents(
            @RequestParam(required = false) String q, Pageable pageable) {
        Page<Event> events = (q != null && !q.isBlank())
                ? eventService.searchPublishedEvents(q, pageable)
                : eventService.listPublishedEvents(pageable);
        return ResponseEntity.ok(events.map(eventMapper::toPublishedEventSummaryDto));
    }

    @GetMapping("/{eventId}")
    public ResponseEntity<PublishedEventDetailsDto> getPublishedEventDetails(@PathVariable UUID eventId) {
        return eventService.getPublishedEvent(eventId)
                .map(eventMapper::toPublishedEventDetailsDto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
