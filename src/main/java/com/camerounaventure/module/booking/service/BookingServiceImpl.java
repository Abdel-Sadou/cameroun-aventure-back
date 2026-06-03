package com.camerounaventure.module.booking.service;

import com.camerounaventure.module.booking.dto.request.BookingCreateRequest;
import com.camerounaventure.module.booking.dto.request.CancelBookingRequest;
import com.camerounaventure.module.booking.dto.request.ParticipantRequest;
import com.camerounaventure.module.booking.dto.request.UpdateBookingStatusRequest;
import com.camerounaventure.module.booking.dto.response.BookingResponse;
import com.camerounaventure.module.booking.dto.response.BookingSummaryResponse;
import com.camerounaventure.module.booking.entity.Booking;
import com.camerounaventure.module.booking.entity.PromoCode;
import com.camerounaventure.module.booking.mapper.BookingMapper;
import com.camerounaventure.module.booking.repository.BookingRepository;
import com.camerounaventure.module.booking.repository.PromoCodeRepository;
import com.camerounaventure.module.departure.entity.DepartureDate;
import com.camerounaventure.module.departure.repository.DepartureDateRepository;
import com.camerounaventure.module.notification.service.NotificationService;
import com.camerounaventure.module.participant.dto.response.ParticipantResponse;
import com.camerounaventure.module.participant.entity.Participant;
import com.camerounaventure.module.participant.mapper.ParticipantMapper;
import com.camerounaventure.module.participant.repository.ParticipantRepository;
import com.camerounaventure.module.user.entity.User;
import com.camerounaventure.module.user.repository.UserRepository;
import com.camerounaventure.shared.enums.BookingStatus;
import com.camerounaventure.shared.enums.DepartureDateStatus;
import com.camerounaventure.shared.enums.DiscountType;
import com.camerounaventure.shared.exception.BusinessException;
import com.camerounaventure.shared.exception.ResourceNotFoundException;
import com.camerounaventure.shared.util.ReferenceGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final DepartureDateRepository departureDateRepository;
    private final UserRepository userRepository;
    private final PromoCodeRepository promoCodeRepository;
    private final ParticipantRepository participantRepository;
    private final BookingMapper bookingMapper;
    private final ParticipantMapper participantMapper;
    private final NotificationService notificationService;

    @Override
    public BookingResponse create(BookingCreateRequest request, String userId) {
        // 1. Récupérer DepartureDate
        DepartureDate dd = departureDateRepository.findByIdAndDeletedFalse(request.getDepartureDateId())
                .orElseThrow(() -> new ResourceNotFoundException("DepartureDate", request.getDepartureDateId()));

        // 2. Vérifier status = OPEN
        if (dd.getStatus() != DepartureDateStatus.OPEN) {
            throw new BusinessException("Ce départ n'est pas disponible à la réservation", 400);
        }

        // 3. Règle R1 : availableSpots >= participants.size()
        int participantCount = request.getParticipants().size();
        if (dd.getAvailableSpots() < participantCount) {
            throw new BusinessException(
                    "Nombre de places insuffisant. Disponibles : " + dd.getAvailableSpots(), 400);
        }

        // 4. Règle R2 : décrémenter availableSpots, passer à FULL si épuisé
        dd.setAvailableSpots(dd.getAvailableSpots() - participantCount);
        if (dd.getAvailableSpots() == 0) {
            dd.setStatus(DepartureDateStatus.FULL);
        }
        departureDateRepository.save(dd);

        // 5. Règle R5 : totalPrice = unitPrice * participants.size
        BigDecimal unitPrice = dd.getPriceOverride() != null
                ? dd.getPriceOverride()
                : dd.getCircuit().getPrice();
        BigDecimal totalPrice = unitPrice.multiply(BigDecimal.valueOf(participantCount));

        // 6. Appliquer promoCode si présent (PC1, PC2, PC3)
        BigDecimal discountAmount = BigDecimal.ZERO;
        PromoCode promoCodeEntity = null;
        if (request.getPromoCode() != null && !request.getPromoCode().isBlank()) {
            promoCodeEntity = promoCodeRepository.findByCodeAndDeletedFalse(request.getPromoCode())
                    .orElseThrow(() -> new BusinessException("Code promo invalide ou inexistant", 400));

            // PC1 : active + validité dates
            LocalDate today = LocalDate.now();
            if (!promoCodeEntity.isActive()
                    || (promoCodeEntity.getValidFrom() != null && today.isBefore(promoCodeEntity.getValidFrom()))
                    || (promoCodeEntity.getValidUntil() != null && today.isAfter(promoCodeEntity.getValidUntil()))) {
                throw new BusinessException("Code promo expiré ou inactif", 400);
            }

            // PC2 : limite d'utilisation
            if (promoCodeEntity.getMaxUsages() > 0
                    && promoCodeEntity.getCurrentUsages() >= promoCodeEntity.getMaxUsages()) {
                throw new BusinessException("Ce code promo a atteint sa limite d'utilisation", 400);
            }

            // Calculer la réduction
            if (promoCodeEntity.getDiscountType() == DiscountType.PERCENTAGE) {
                discountAmount = totalPrice
                        .multiply(promoCodeEntity.getDiscountValue())
                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            } else {
                discountAmount = promoCodeEntity.getDiscountValue();
            }
            totalPrice = totalPrice.subtract(discountAmount).max(BigDecimal.ZERO);

            // PC3 : incrémenter usage
            promoCodeEntity.setCurrentUsages(promoCodeEntity.getCurrentUsages() + 1);
            promoCodeRepository.save(promoCodeEntity);
        }

        // 7. Règle R6 : depositAmount = 30%, Règle R7 : remainingAmount
        BigDecimal depositAmount = totalPrice.multiply(new BigDecimal("0.30"))
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal remainingAmount = totalPrice.subtract(depositAmount);

        // 8. Générer bookingReference
        int sequence = (int) bookingRepository.count() + 1;
        String reference = ReferenceGenerator.booking(sequence);

        // 9. Règle R3 : expiresAt = now + 24h
        LocalDateTime expiresAt = LocalDateTime.now().plusHours(24);

        // 10. Récupérer l'utilisateur
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        Booking booking = new Booking();
        booking.setBookingReference(reference);
        booking.setUser(user);
        booking.setDepartureDate(dd);
        booking.setStatus(BookingStatus.PENDING);
        booking.setTotalPrice(totalPrice);
        booking.setDepositAmount(depositAmount);
        booking.setRemainingAmount(remainingAmount);
        booking.setDiscountAmount(discountAmount);
        booking.setPromoCode(promoCodeEntity);
        booking.setExpiresAt(expiresAt);
        booking.setSpecialRequests(request.getSpecialRequests());
        if (request.getOptions() != null) {
            booking.setOptions(request.getOptions());
        }

        // 11. Construire les participants et lier (cascade ALL)
        List<Participant> participants = new ArrayList<>();
        for (ParticipantRequest pr : request.getParticipants()) {
            Participant p = buildParticipant(pr, booking);
            participants.add(p);
        }
        booking.setParticipants(participants);

        Booking savedBooking = bookingRepository.save(booking);

        // 12. Notification
        notificationService.notifyBookingCreated(savedBooking);

        return bookingMapper.toResponse(savedBooking);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BookingSummaryResponse> getMyBookings(String userId, Pageable pageable) {
        return bookingRepository.findAllByUserIdAndDeletedFalse(userId, pageable)
                .map(bookingMapper::toSummaryResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public BookingResponse getByReference(String reference, String userId, boolean isAdmin) {
        Booking booking = bookingRepository.findByBookingReference(reference)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", reference));

        if (!isAdmin && !booking.getUser().getId().equals(userId)) {
            throw new BusinessException("Vous n'êtes pas autorisé à consulter cette réservation", 403);
        }

        return bookingMapper.toResponse(booking);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BookingSummaryResponse> getAllBookings(Pageable pageable, BookingStatus status) {
        if (status != null) {
            return bookingRepository.findAllByStatusAndDeletedFalse(status, pageable)
                    .map(bookingMapper::toSummaryResponse);
        }
        return bookingRepository.findAllByDeletedFalse(pageable)
                .map(bookingMapper::toSummaryResponse);
    }

    @Override
    public void cancel(String bookingId, CancelBookingRequest request, String userId, boolean isAdmin) {
        Booking booking = bookingRepository.findByIdAndDeletedFalse(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", bookingId));

        if (!isAdmin && !booking.getUser().getId().equals(userId)) {
            throw new BusinessException("Vous n'êtes pas autorisé à annuler cette réservation", 403);
        }

        if (booking.getStatus() == BookingStatus.CANCELLED
                || booking.getStatus() == BookingStatus.EXPIRED) {
            throw new BusinessException("Cette réservation est déjà annulée ou expirée", 400);
        }

        if (booking.getStatus() == BookingStatus.COMPLETED) {
            throw new BusinessException("Impossible d'annuler une réservation terminée", 400);
        }

        // Calcul remboursement (P3/P4/P5) — pour référence uniquement
        BigDecimal refund = calculateRefund(booking);
        log.info("[BOOKING] Annulation {} — remboursement prévu : {} FCFA",
                booking.getBookingReference(), refund);

        // Règle R4 : libérer les places
        DepartureDate dd = booking.getDepartureDate();
        dd.setAvailableSpots(dd.getAvailableSpots() + booking.getParticipants().size());
        if (dd.getStatus() == DepartureDateStatus.FULL
                || dd.getStatus() == DepartureDateStatus.WAITLIST) {
            dd.setStatus(DepartureDateStatus.OPEN);
        }
        departureDateRepository.save(dd);

        booking.setStatus(BookingStatus.CANCELLED);
        booking.setCancellationReason(request.getReason());
        booking.setCancelledAt(LocalDateTime.now());
        bookingRepository.save(booking);

        notificationService.notifyBookingCancelled(booking);
    }

    @Override
    public BookingResponse updateStatus(String id, UpdateBookingStatusRequest request) {
        Booking booking = bookingRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", id));

        BookingStatus newStatus = request.getStatus();
        booking.setStatus(newStatus);

        if (request.getInternalNotes() != null) {
            booking.setInternalNotes(request.getInternalNotes());
        }

        if (newStatus == BookingStatus.CONFIRMED) {
            booking.setConfirmedAt(LocalDateTime.now());
        } else if (newStatus == BookingStatus.CANCELLED) {
            booking.setCancelledAt(LocalDateTime.now());
        }

        Booking saved = bookingRepository.save(booking);
        notificationService.notifyBookingStatusChanged(saved);

        return bookingMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ParticipantResponse> getParticipants(String bookingId) {
        return participantRepository.findAllByBookingId(bookingId)
                .stream().map(participantMapper::toResponse).toList();
    }

    // Règles R4 + expiration automatique toutes les 5 minutes
    @Scheduled(fixedDelay = 300_000)
    public void expireOldBookings() {
        List<Booking> toExpire = bookingRepository
                .findAllByStatusAndExpiresAtBefore(BookingStatus.PENDING, LocalDateTime.now());

        for (Booking booking : toExpire) {
            DepartureDate dd = booking.getDepartureDate();
            int count = booking.getParticipants().size();
            dd.setAvailableSpots(dd.getAvailableSpots() + count);
            if (dd.getStatus() == DepartureDateStatus.FULL
                    || dd.getStatus() == DepartureDateStatus.WAITLIST) {
                dd.setStatus(DepartureDateStatus.OPEN);
            }
            departureDateRepository.save(dd);

            booking.setStatus(BookingStatus.EXPIRED);
            bookingRepository.save(booking);

            log.info("[BOOKING] Réservation {} expirée automatiquement", booking.getBookingReference());
            notificationService.notifyBookingExpired(booking);
        }
    }

    // P3 >= 30j → 100%, P4 >= 15j → 50%, P5 < 15j → 0%
    private BigDecimal calculateRefund(Booking booking) {
        LocalDate departure = booking.getDepartureDate().getDepartureDate();
        long daysLeft = ChronoUnit.DAYS.between(LocalDate.now(), departure);

        if (daysLeft >= 30) {
            return booking.getDepositAmount();
        } else if (daysLeft >= 15) {
            return booking.getDepositAmount()
                    .multiply(new BigDecimal("0.50"))
                    .setScale(2, RoundingMode.HALF_UP);
        }
        return BigDecimal.ZERO;
    }

    private Participant buildParticipant(ParticipantRequest pr, Booking booking) {
        Participant p = new Participant();
        p.setFirstName(pr.getFirstName());
        p.setLastName(pr.getLastName());
        p.setEmail(pr.getEmail());
        p.setPhone(pr.getPhone());
        p.setNationality(pr.getNationality());
        p.setPassportNumber(pr.getPassportNumber());
        p.setPassportExpiry(pr.getPassportExpiry());
        p.setDateOfBirth(pr.getDateOfBirth());
        p.setEmergencyContactName(pr.getEmergencyContactName());
        p.setEmergencyContactPhone(pr.getEmergencyContactPhone());
        p.setDietaryRestrictions(pr.getDietaryRestrictions());
        p.setMedicalNeeds(pr.getMedicalNeeds());
        if (pr.getRoomPreference() != null) {
            p.setRoomPreference(pr.getRoomPreference());
        }
        p.setBooking(booking);
        return p;
    }
}
