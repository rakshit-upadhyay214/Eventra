package com.project.eventra.services.impl;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.project.eventra.domain.QrCode;
import com.project.eventra.domain.QrCodeStatusEnum;
import com.project.eventra.domain.Ticket;
import com.project.eventra.exceptions.QrCodeGenerationException;
import com.project.eventra.exceptions.QrCodeNotFoundException;
import com.project.eventra.respository.QrCodeRepository;
import com.project.eventra.services.QrCodeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class QrCodeServiceImpl implements QrCodeService {

    private static final int QR_WIDTH = 300;
    private static final int QR_HEIGHT = 300;

    private final QRCodeWriter qrCodeWriter;
    private final QrCodeRepository qrCodeRepository;

    @Override
    @Transactional
    public QrCode generateQrCode(Ticket ticket) {
        try {
            // The QR image encodes the QR code's own id; staff scan it and send that id for validation
            UUID uniqueId = UUID.randomUUID();
            String qrCodeImage = generateQrCodeImage(uniqueId);

            QrCode qrCode = new QrCode();
            qrCode.setId(uniqueId);
            qrCode.setStatus(QrCodeStatusEnum.ACTIVE);
            qrCode.setValue(qrCodeImage);
            qrCode.setTicket(ticket);

            // The id is assigned (not generated), so Spring Data merges; use the returned managed instance
            return qrCodeRepository.save(qrCode);
        } catch (WriterException | IOException ex) {
            throw new QrCodeGenerationException("Failed to generate QR code", ex);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] getQrCodeImageForUserAndTicket(UUID userId, UUID ticketId) {
        QrCode qrCode = qrCodeRepository
                .findFirstByTicketIdAndTicketPurchaserIdAndStatus(ticketId, userId, QrCodeStatusEnum.ACTIVE)
                .orElseThrow(() -> new QrCodeNotFoundException(
                        String.format("No active QR code found for ticket '%s'", ticketId)));

        try {
            return Base64.getDecoder().decode(qrCode.getValue());
        } catch (IllegalArgumentException ex) {
            throw new QrCodeNotFoundException("Stored QR code image is invalid", ex);
        }
    }

    private String generateQrCodeImage(UUID uniqueId) throws WriterException, IOException {
        BitMatrix bitMatrix = qrCodeWriter.encode(uniqueId.toString(), BarcodeFormat.QR_CODE, QR_WIDTH, QR_HEIGHT);
        BufferedImage qrCodeImage = MatrixToImageWriter.toBufferedImage(bitMatrix);

        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            ImageIO.write(qrCodeImage, "PNG", outputStream);
            return Base64.getEncoder().encodeToString(outputStream.toByteArray());
        }
    }
}
