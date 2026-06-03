# Règles métier — Cameroun Aventure Backend

> Ce fichier est la référence des règles à implémenter dans les Services Spring Boot.
> Chaque règle est référencée par un code (R1, P1, etc.) utilisé dans les commentaires du code.

---

## Réservation (R)

| Code | Règle | Implémentation |
|---|---|---|
| R1 | availableSpots >= participants.size() avant création | `BookingServiceImpl.create()` |
| R2 | Décrémenter availableSpots immédiatement (verrouillage) | `BookingServiceImpl.create()` |
| R3 | expiresAt = createdAt + 24h | `BookingServiceImpl.create()` |
| R4 | Si expiresAt < now() → EXPIRED + availableSpots++ | `BookingServiceImpl.expireOldBookings()` |
| R5 | totalPrice = (circuit.price × participants.size) + optionsPrices − discountAmount | `BookingServiceImpl.calculateTotal()` |
| R6 | depositAmount = totalPrice × 0.30 | `BookingServiceImpl.calculateTotal()` |
| R7 | remainingAmount = totalPrice − depositAmount | `BookingServiceImpl.calculateTotal()` |

---

## Paiement (P)

| Code | Règle | Implémentation |
|---|---|---|
| P1 | Webhook acompte reçu → booking.status = CONFIRMED | `PaymentServiceImpl.handleWebhook()` |
| P2 | Webhook solde reçu → booking.remainingAmount = 0 | `PaymentServiceImpl.handleWebhook()` |
| P3 | Annulation > J-30 → remboursement 100% de l'acompte | `BookingServiceImpl.calculateRefund()` |
| P4 | Annulation entre J-15 et J-30 → remboursement 50% | `BookingServiceImpl.calculateRefund()` |
| P5 | Annulation < J-7 → remboursement 0% | `BookingServiceImpl.calculateRefund()` |

---

## Avis (RV)

| Code | Règle | Implémentation |
|---|---|---|
| RV1 | Créer un avis uniquement si booking.status = COMPLETED | `ReviewServiceImpl.create()` |
| RV2 | Un seul avis par booking (vérifier existsByBookingId) | `ReviewServiceImpl.create()` |
| RV3 | globalRating doit être entre 1 et 5 (@Min @Max) | `CreateReviewRequest` validation |

---

## Guides (G)

| Code | Règle | Implémentation |
|---|---|---|
| G1 | Un guide ne peut pas être assigné à 2 départs le même jour | `DepartureDateServiceImpl.assignGuide()` |

```java
// G1 — Vérification avant assignation
boolean conflict = departureDateRepository
    .existsByGuideIdAndDepartureDateAndDeletedFalse(guideId, date);
if (conflict) throw new BusinessException("Guide déjà assigné ce jour");
```

---

## Codes promo (PC)

| Code | Règle | Implémentation |
|---|---|---|
| PC1 | Vérifier active = true ET validFrom <= today <= validUntil | `QuoteServiceImpl.validatePromoCode()` |
| PC2 | Vérifier currentUsages < maxUsages (si maxUsages > 0) | `QuoteServiceImpl.validatePromoCode()` |
| PC3 | Incrémenter currentUsages à l'utilisation | `BookingServiceImpl.create()` |

---

## Devis (D)

| Code | Règle | Implémentation |
|---|---|---|
| D1 | Relance auto si devis non répondu après 48h | `ScheduledNotificationService.sendDailyReminders()` |
| D2 | Devis accepté → créer automatiquement un BOOKING | `QuoteServiceImpl.convertToBooking()` |

---

## Dates de départ (DD)

| Code | Règle | Note |
|---|---|---|
| DD1 | availableSpots se met à jour à chaque réservation | R2 et R4 |
| DD2 | Status passe à FULL quand availableSpots = 0 | `BookingServiceImpl.create()` |
| DD3 | Status passe à WAITLIST si liste d'attente active | Futur — Phase 2 |

---

## Triggers de notification (N)

| Événement | Destinataire | Délai |
|---|---|---|
| Inscription | Client | Immédiat |
| Réservation créée | Client + Admin | Immédiat |
| Paiement acompte reçu | Client | Immédiat |
| Solde restant dû | Client | J-30 avant départ |
| Solde non payé | Client | J-15 avant départ |
| Documents disponibles | Client | J-14 avant départ |
| Rappel pré-départ | Client | J-3 avant départ |
| Retour voyage | Client | J+2 après retour |
| Demande d'avis | Client | J+2 après retour |
| Devis non finalisé | Client | J+2 après création |
| Nouvelle réservation | Admin | Immédiat |
| Paiement reçu | Admin | Immédiat |
