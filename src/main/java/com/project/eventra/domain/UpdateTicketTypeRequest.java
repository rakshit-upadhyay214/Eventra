package com.project.eventra.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateTicketTypeRequest {
    /** null for a new ticket type, otherwise the id of an existing ticket type of the event */
    private UUID id;
    private String name;
    private Double price;
    private String description;
    private Integer totalAvailable;
}
