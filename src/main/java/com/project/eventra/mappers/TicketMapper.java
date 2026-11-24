package com.project.eventra.mappers;

import com.project.eventra.domain.Ticket;
import com.project.eventra.domain.TicketType;
import com.project.eventra.domain.dtos.TicketDetailsDto;
import com.project.eventra.domain.dtos.TicketSummaryDto;
import com.project.eventra.domain.dtos.TicketSummaryTicketTypeDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TicketMapper {

    TicketSummaryTicketTypeDto toTicketSummaryTicketTypeDto(TicketType ticketType);

    TicketSummaryDto toTicketSummaryDto(Ticket ticket);

    @Mapping(target = "price", source = "ticketType.price")
    @Mapping(target = "description", source = "ticketType.description")
    @Mapping(target = "eventId", source = "ticketType.event.id")
    @Mapping(target = "eventName", source = "ticketType.event.name")
    @Mapping(target = "eventVenue", source = "ticketType.event.venue")
    @Mapping(target = "eventStart", source = "ticketType.event.eventStart")
    @Mapping(target = "eventEnd", source = "ticketType.event.eventEnd")
    TicketDetailsDto toTicketDetailsDto(Ticket ticket);
}
