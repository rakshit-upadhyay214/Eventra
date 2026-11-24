package com.project.eventra.domain.dtos;

import com.project.eventra.domain.TicketStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TicketDetailsDto {
    private UUID id;
    private TicketStatusEnum status;
    private Double price;
    private String description;
    private UUID eventId;
    private String eventName;
    private String eventVenue;
    private LocalDateTime eventStart;
    private LocalDateTime eventEnd;
}
