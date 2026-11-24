package com.project.eventra.respository;

import com.project.eventra.domain.QrCode;
import com.project.eventra.domain.QrCodeStatusEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface QrCodeRepository extends JpaRepository<QrCode, UUID> {

    Optional<QrCode> findFirstByTicketIdAndTicketPurchaserIdAndStatus(UUID ticketId, UUID purchaserId, QrCodeStatusEnum status);

    Optional<QrCode> findByIdAndStatus(UUID id, QrCodeStatusEnum status);
}
