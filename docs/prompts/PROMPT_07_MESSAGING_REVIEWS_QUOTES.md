# PROMPT 07 — Modules Messagerie, Avis & Devis
# Lire MASTER_CONTEXT.md EN ENTIER avant de commencer
# PROMPTS 01-06 doivent être complétés avant

---

## MISSION
Générer les modules messagerie client↔agence, avis clients et devis.

## ÉTAPE 1 — Entités

Conversation.java : section 6.13 de MASTER_CONTEXT
Message.java      : section 6.14 de MASTER_CONTEXT
Review.java       : section 6.12 de MASTER_CONTEXT
Quote.java        : section 6.15 de MASTER_CONTEXT
PromoCode.java    : section 6.16 de MASTER_CONTEXT

## ÉTAPE 2 — Repositories

ConversationRepository :
- findAllByUserIdAndDeletedFalse(String, Pageable) → Page<Conversation>
- findAllByDeletedFalse(Pageable) → Page<Conversation>     [admin]
- findAllByStatusAndDeletedFalse(ConversationStatus, Pageable)

MessageRepository :
- findAllByConversationIdOrderBySentAtAsc(String) → List<Message>
- countByConversationIdAndReadAtIsNullAndSenderIdNot(String, String) → long
  (messages non lus pour l'utilisateur courant)

ReviewRepository :
- findByBookingId(String) → Optional<Review>
- findAllByCircuitIdAndPublishedTrue(String, Pageable) → Page<Review>
- findAverageRatingByCircuitId(String) → Double    [@Query]
- existsByBookingId(String) → boolean

QuoteRepository :
- findByQuoteReference(String) → Optional<Quote>
- findAllByUserIdAndDeletedFalse(String, Pageable) → Page<Quote>
- findAllByDeletedFalse(Pageable) → Page<Quote>    [admin]
- findAllByStatusAndValidUntilBefore(QuoteStatus, LocalDate) → List<Quote>

PromoCodeRepository :
- findByCode(String) → Optional<PromoCode>
- findAllByActiveTrueAndValidUntilAfter(LocalDate) → List<PromoCode>

## ÉTAPE 3 — MESSAGERIE

DTOs :
CreateConversationRequest : subject (@NotBlank), message (@NotBlank), bookingId (optionnel)
SendMessageRequest : content (@NotBlank)
ConversationResponse : id, subject, status, user, assignedTo, lastMessageAt, unreadCount, booking
MessageResponse : id, sender (UserSummaryResponse), content, sentAt, readAt
ConversationSummaryResponse : id, subject, status, lastMessageAt, unreadCount, userFullName

Service ConversationService + ConversationServiceImpl :

createConversation(CreateConversationRequest, String userId) → ConversationResponse :
- Créer Conversation avec status OPEN
- Créer le premier Message
- Notifier les MANAGER (NEW_MESSAGE)

sendMessage(String convId, SendMessageRequest, String senderId) → MessageResponse :
- Vérifier accès (ownership ou MANAGER+)
- Créer Message avec sentAt = now()
- Mettre à jour lastMessageAt sur la Conversation
- Notifier l'autre partie (NEW_MESSAGE)

getConversations(String userId, Pageable) → Page<ConversationSummaryResponse>
getMessages(String convId, String userId) → List<MessageResponse>
  (marquer les messages de l'autre comme lus au passage)
assignConversation(String convId, String managerId)  [MANAGER+]
closeConversation(String convId)                     [MANAGER+]

## ÉTAPE 4 — AVIS

DTOs :
CreateReviewRequest :
- bookingId (@NotBlank)
- globalRating (@Min(1) @Max(5) @NotNull)
- guideRating, organizationRating, accommodationRating, valueRating (1-5)
- comment (@NotBlank)
- photos : List<String>

ReviewResponse : tous les champs + circuitTitle + userFullName
AdminReplyRequest : adminReply (@NotBlank)

Service ReviewService + ReviewServiceImpl :

create(CreateReviewRequest, String userId) → ReviewResponse :
1. RÈGLE RV1 : vérifier booking.status = COMPLETED
   → BusinessException("Impossible de noter un voyage non terminé")
2. RÈGLE RV2 : vérifier qu'il n'existe pas déjà un review pour ce booking
   → BusinessException("Vous avez déjà noté ce voyage")
3. RÈGLE RV3 : valider toutes les notes entre 1 et 5
4. Créer Review avec published = false (modération)
5. Mettre à jour la note moyenne du circuit (recalculer)

getCircuitReviews(String circuitId, Pageable) → Page<ReviewResponse>
publishReview(String reviewId)              [MANAGER+]
addAdminReply(String reviewId, AdminReplyRequest) [MANAGER+]
recalculateCircuitRating(String circuitId) : méthode privée

## ÉTAPE 5 — DEVIS

DTOs :
QuoteRequestDto :
- firstName, lastName, email (@Email @NotBlank), phone
- circuitId (optionnel), destinationText (optionnel)
- desiredDepartureDate, participantsCount (@Min(1))
- desiredDuration, budget, message (@NotBlank)

QuoteResponse : tous les champs + circuitTitle
SendQuoteRequest : proposedPrice, validUntil, adminNotes
QuoteConvertRequest : departureDateId (@NotBlank)

Service QuoteService + QuoteServiceImpl :

requestQuote(QuoteRequestDto) → QuoteResponse :
- Lier au User connecté si authentifié (optionnel)
- Générer quoteReference (ReferenceGenerator)
- Statut = PENDING
- Notifier les MANAGER (QUOTE_RECEIVED)

getAllQuotes(Pageable, QuoteStatus filter) → Page<QuoteResponse> [MANAGER+]

sendQuote(String quoteId, SendQuoteRequest) → QuoteResponse [MANAGER+] :
- Générer le PDF devis (via DocumentService/PdfGeneratorService)
- Statut = SENT
- Envoyer email avec le PDF en pièce jointe

convertToBooking(String quoteId, QuoteConvertRequest) [MANAGER+] :
- RÈGLE D2 : créer automatiquement un Booking depuis les données du devis
- Lier quote.convertedToBooking = le nouveau Booking
- Status = ACCEPTED

expireOldQuotes() [@Scheduled(cron = "0 0 9 * * ?")] :
- Trouver tous les SENT dont validUntil < today → status = EXPIRED

validatePromoCode(String code, String circuitId) → PromoCodeValidationResponse :
- Règles PC1, PC2 (section 8 MASTER_CONTEXT)
- Retourner le type et la valeur de réduction

## ÉTAPE 6 — Controllers

ConversationController (/api/v1/conversations) :
- GET  /                    (CLIENT - ses convs | MANAGER+ - toutes)
- POST /                    (CLIENT)
- GET  /{id}/messages       (ownership ou MANAGER+)
- POST /{id}/messages       (ownership ou MANAGER+)
- PUT  /admin/{id}/assign   (MANAGER+)
- PUT  /admin/{id}/close    (MANAGER+)

ReviewController (/api/v1) :
- POST /reviews                           (CLIENT)
- GET  /circuits/{id}/reviews             (public)
- PUT  /admin/reviews/{id}/publish        (MANAGER+)
- PUT  /admin/reviews/{id}/reply          (MANAGER+)

QuoteController (/api/v1) :
- POST /quotes                    (public)
- GET  /admin/quotes              (MANAGER+)
- GET  /admin/quotes/{id}         (MANAGER+)
- PUT  /admin/quotes/{id}/send    (MANAGER+)
- PUT  /admin/quotes/{id}/convert (MANAGER+)
- GET  /promo-codes/validate/{code} (CLIENT, param: circuitId optionnel)

PromoCodeController (/api/v1/admin/promo-codes) :
- GET  /           (MANAGER+)
- POST /           (MANAGER+)
- PUT  /{id}       (MANAGER+)
- DELETE /{id}     (MANAGER+)

## VALIDATION
[ ] RÈGLE RV1 : tentative de review sur booking non COMPLETED → erreur
[ ] RÈGLE RV2 : double review sur même booking → erreur
[ ] Dévis converti crée automatiquement un Booking
[ ] Messages non lus comptés correctement
[ ] Note moyenne circuit recalculée à chaque nouveau review
