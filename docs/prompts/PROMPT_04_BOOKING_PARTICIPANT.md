# PROMPT 04 — Modules Booking & Participant
# Lire MASTER_CONTEXT.md EN ENTIER avant de commencer
# PROMPTS 01, 02, 03 doivent être complétés avant

---

## MISSION
Générer le module de réservation complet avec toutes les règles métier.
C'est le module le plus complexe — prendre le temps de bien implémenter
chaque règle de la section 8 de MASTER_CONTEXT.

## ÉTAPE 1 — Entités

Booking.java (module/booking/entity/) :
Section 6.7 de MASTER_CONTEXT — copier exactement.

Participant.java (module/participant/entity/) :
Section 6.8 de MASTER_CONTEXT — copier exactement.

## ÉTAPE 2 — Repositories

BookingRepository.java :
- findByBookingReference(String) → Optional<Booking>
- findAllByUserIdAndDeletedFalse(String, Pageable) → Page<Booking>
- findAllByDeletedFalse(Pageable) → Page<Booking>      [admin]
- findAllByStatusAndExpiresAtBefore(BookingStatus, LocalDateTime) → List<Booking>
  (pour expiration automatique)
- findAllByDepartureDateId(String, Pageable) → Page<Booking>
- countByDepartureDateIdAndStatusIn(String, List<BookingStatus>) → long
- findAllByStatusAndDeletedFalse(BookingStatus, Pageable) → Page<Booking>

ParticipantRepository.java :
- findAllByBookingId(String bookingId) → List<Participant>
- deleteAllByBookingId(String bookingId)

## ÉTAPE 3 — DTOs

BOOKING :
BookingCreateRequest :
- departureDateId (@NotBlank)
- participants : List<ParticipantRequest> (@NotEmpty, @Size(min=1))
- options : List<BookingOption>
- promoCode : String (optionnel)
- specialRequests : String (optionnel)

ParticipantRequest :
- firstName, lastName (@NotBlank)
- email, phone, nationality
- passportNumber, passportExpiry, dateOfBirth
- emergencyContactName, emergencyContactPhone
- dietaryRestrictions, medicalNeeds
- roomPreference

BookingResponse :
- id, bookingReference, status
- departureDate (DepartureDateResponse)
- circuit (CircuitSummaryResponse)
- participants (List<ParticipantResponse>)
- payments (List<PaymentSummaryResponse>)
- totalPrice, depositAmount, remainingAmount, discountAmount
- options, specialRequests
- expiresAt, confirmedAt, cancelledAt
- createdAt

BookingSummaryResponse :
- id, bookingReference, status, totalPrice, depositAmount
- circuitTitle, departureDate, participantsCount, createdAt

CancelBookingRequest :
- reason (@NotBlank)

UpdateBookingStatusRequest :
- status (@NotNull)
- internalNotes

PARTICIPANT :
ParticipantResponse : tous les champs de l'entité sauf bookingId
UpdateParticipantRequest : tous les champs optionnels

## ÉTAPE 4 — Service Booking

BookingService + BookingServiceImpl :

create(BookingCreateRequest, String userId) → BookingResponse :
IMPLÉMENTER DANS L'ORDRE EXACT :
1. Récupérer DepartureDate (ResourceNotFoundException si absent)
2. Vérifier status = OPEN (BusinessException si FULL/CLOSED/CANCELLED)
3. RÈGLE R1 : vérifier availableSpots >= participants.size()
4. RÈGLE R2 : décrémenter availableSpots (et mettre à FULL si = 0)
5. Calculer totalPrice (section 8, règle R5)
6. Appliquer promoCode si présent (valider règles PC1, PC2, PC3)
7. Calculer depositAmount (R6) et remainingAmount (R7)
8. Générer bookingReference (ReferenceGenerator)
9. RÈGLE R3 : expiresAt = now() + 24h
10. Sauvegarder Booking avec status PENDING
11. Sauvegarder tous les Participants liés
12. Déclencher notification BOOKING_CREATED (via NotificationService)
13. Retourner BookingResponse

getMyBookings(String userId, Pageable) → Page<BookingSummaryResponse>
getByReference(String reference) → BookingResponse
getAllBookings(Pageable, BookingStatus filter) → Page<BookingSummaryResponse> [MANAGER+]

cancel(String bookingId, CancelBookingRequest, String userId) :
- Vérifier que le booking appartient à l'userId (ou rôle MANAGER+)
- Calculer le remboursement selon les règles P3/P4/P5
- RÈGLE R4 : libérer la place (availableSpots++)
- Mettre status = CANCELLED
- Sauvegarder cancellationReason et cancelledAt
- Déclencher notification BOOKING_CANCELLED

updateStatus(String id, UpdateBookingStatusRequest) [MANAGER+] :
- Mettre à jour le statut et les timestamps correspondants
- Déclencher la notification appropriée

expireOldBookings() [@Scheduled(fixedDelay = 300000)] :
- RÈGLE R4 : trouver tous les PENDING dont expiresAt < now()
- Les passer en EXPIRED
- Libérer les places correspondantes

calculateRefund(Booking) → BigDecimal :
- Calculer la différence en jours entre today et departureDate
- Appliquer P3 (>30j → 100%), P4 (>15j → 50%), P5 (<7j → 0%)

## ÉTAPE 5 — Controller

BookingController (/api/v1) :
- POST /bookings                         (CLIENT)
- GET  /bookings/my                      (CLIENT)
- GET  /bookings/{reference}             (CLIENT - vérifier ownership, ou MANAGER+)
- DELETE /bookings/{id}/cancel           (CLIENT - vérifier ownership, ou MANAGER+)
- GET  /admin/bookings                   (MANAGER+, filter par status optionnel)
- PUT  /admin/bookings/{id}/status       (MANAGER+)
- GET  /admin/bookings/{id}/participants (MANAGER+)

## VALIDATION
[ ] Créer réservation décrémente availableSpots
[ ] DepartureDate passe à FULL si plus de places
[ ] Booking PENDING expiré automatiquement après 24h
[ ] Calcul remboursement correct selon le délai
[ ] Client ne peut voir que ses propres réservations
[ ] Règle R5 : prix total calculé correctement
