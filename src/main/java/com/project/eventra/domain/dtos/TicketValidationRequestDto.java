package com.project.eventra.domain.dtos;

import com.project.eventra.domain.TicketValidationMethodEnum;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TicketValidationRequestDto {
    /** QR code id when method is QR_SCAN, ticket id when method is MANUAL */
    @NotNull(message = "An id is required")
    private UUID id;

    @NotNull(message = "A validation method is required")
    private TicketValidationMethodEnum method;
}
