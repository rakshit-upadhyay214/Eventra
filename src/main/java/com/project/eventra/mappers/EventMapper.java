package com.project.eventra.mappers;

import com.project.eventra.domain.CreateEventRequest;
import com.project.eventra.domain.CreateTicketTypeRequest;
import com.project.eventra.domain.Event;
import com.project.eventra.domain.TicketType;
import com.project.eventra.domain.UpdateEventRequest;
import com.project.eventra.domain.UpdateTicketTypeRequest;
import com.project.eventra.domain.dtos.CreateEventRequestDto;
import com.project.eventra.domain.dtos.CreateTicketTypeRequestDto;
import com.project.eventra.domain.dtos.EventDto;
import com.project.eventra.domain.dtos.PublishedEventDetailsDto;
import com.project.eventra.domain.dtos.PublishedEventSummaryDto;
import com.project.eventra.domain.dtos.PublishedEventTicketTypeDto;
import com.project.eventra.domain.dtos.TicketTypeDto;
import com.project.eventra.domain.dtos.UpdateEventRequestDto;
import com.project.eventra.domain.dtos.UpdateTicketTypeRequestDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface EventMapper {

    // ---- request DTO -> service request ----
    CreateTicketTypeRequest fromDto(CreateTicketTypeRequestDto dto);

    @Mapping(target = "eventStart", source = "start")
    @Mapping(target = "eventEnd", source = "end")
    CreateEventRequest fromDto(CreateEventRequestDto dto);

    UpdateTicketTypeRequest fromDto(UpdateTicketTypeRequestDto dto);

    @Mapping(target = "eventStart", source = "start")
    @Mapping(target = "eventEnd", source = "end")
    UpdateEventRequest fromDto(UpdateEventRequestDto dto);

    // ---- entity -> organizer response ----
    TicketTypeDto toTicketTypeDto(TicketType ticketType);

    @Mapping(target = "start", source = "eventStart")
    @Mapping(target = "end", source = "eventEnd")
    EventDto toEventDto(Event event);

    // ---- entity -> public (published) response ----
    PublishedEventTicketTypeDto toPublishedTicketTypeDto(TicketType ticketType);

    @Mapping(target = "start", source = "eventStart")
    @Mapping(target = "end", source = "eventEnd")
    PublishedEventSummaryDto toPublishedEventSummaryDto(Event event);

    @Mapping(target = "start", source = "eventStart")
    @Mapping(target = "end", source = "eventEnd")
    PublishedEventDetailsDto toPublishedEventDetailsDto(Event event);
}
