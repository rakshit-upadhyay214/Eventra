package com.project.eventra.services;

import com.project.eventra.domain.QrCode;
import com.project.eventra.domain.Ticket;

import java.util.UUID;

public interface QrCodeService {

    QrCode generateQrCode(Ticket ticket);

    byte[] getQrCodeImageForUserAndTicket(UUID userId, UUID ticketId);
}
