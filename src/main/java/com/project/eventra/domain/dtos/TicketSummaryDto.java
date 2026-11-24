package com.project.eventra.domain.dtos;

import com.project.eventra.domain.TicketStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TicketSummaryDto {
    private UUID id;
    private TicketStatusEnum status;
    private TicketSummaryTicketTypeDto ticketType;
}
