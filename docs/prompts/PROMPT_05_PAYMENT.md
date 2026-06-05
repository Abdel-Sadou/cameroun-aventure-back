# PROMPT 05 — Module Payment + Intégration CinetPay
# Lire MASTER_CONTEXT.md EN ENTIER avant de commencer
# PROMPT_04 doit être complété avant

---

## MISSION
Générer le module de paiement avec intégration CinetPay réelle.
Gérer l'acompte, le solde, les webhooks et la génération de reçus PDF.

## ÉTAPE 1 — Entité
Payment.java : section 6.9 de MASTER_CONTEXT — copier exactement.

## ÉTAPE 2 — Repository
PaymentRepository.java :
- findAllByBookingId(String) → List<Payment>
- findByTransactionId(String) → Optional<Payment>
- sumAmountByBookingIdAndStatus(String, PaymentStatus) → BigDecimal
- findAllByStatusAndCreatedAtBefore(PaymentStatus, LocalDateTime) → List<Payment>

## ÉTAPE 3 — CinetPay Integration

CinetPayConfig.java (déjà dans config/) :
- @ConfigurationProperties(prefix = "app.cinetpay")
- Champs : apiKey, siteId, secretKey, notifyUrl, returnUrl

CinetPayService.java :
- initializePayment(InitPaymentRequest) → CinetPayResponse
  Appel POST https://api-checkout.cinetpay.com/v2/payment
  Body : {
    apikey, site_id, transaction_id (unique), amount, currency: "XAF",
    description, notify_url, return_url,
    customer_name, customer_email, customer_phone_number,
    channels: "ALL", metadata: bookingId
  }
- verifyPayment(String transactionId) → CinetPayVerifyResponse
  Appel POST https://api-checkout.cinetpay.com/v2/payment/check
- validateWebhookSignature(String cpmTransId, String signature) → boolean
  Calculer SHA256(site_id + cpmTransId + secretKey)

## ÉTAPE 4 — DTOs

InitPaymentRequest :
- bookingId (@NotBlank)
- paymentType : DEPOSIT ou BALANCE (@NotNull)
- paymentMethod (@NotNull)

PaymentInitResponse :
- paymentToken, paymentUrl, transactionId
- bookingReference, amount, currency

WebhookRequest :
- cpm_trans_id, cpm_site_id, cpm_trans_date
- cpm_amount, cpm_currency, cpm_payid
- cpm_payment_config, cpm_custom
- cpm_result, cpm_error_message
- signature

PaymentResponse :
- id, type, status, amount, currency, paymentMethod
- transactionId, paidAt, createdAt

PaymentSummaryResponse :
- type, status, amount, paidAt

## ÉTAPE 5 — Service

PaymentService + PaymentServiceImpl :

initiate(InitPaymentRequest, String userId) → PaymentInitResponse :
1. Récupérer le booking (vérifier ownership)
2. Vérifier status CONFIRMED ou PENDING (selon type)
3. Calculer le montant (DEPOSIT → depositAmount, BALANCE → remainingAmount)
4. Créer Payment avec status PENDING
5. Appeler CinetPayService.initializePayment()
6. Sauvegarder cinetpayToken et cinetpayPaymentUrl
7. Retourner PaymentInitResponse avec le lien de paiement

handleWebhook(WebhookRequest) :
1. Valider signature CinetPay
2. Trouver Payment par transactionId
3. Si cpm_result = "00" (succès) :
   a. Payment.status = COMPLETED, paidAt = now()
   b. RÈGLE P1 : si type = DEPOSIT → Booking.status = CONFIRMED
   c. RÈGLE P2 : si type = BALANCE → Booking.remainingAmount = 0
   d. Mettre à jour confirmedAt si DEPOSIT
   e. Déclencher notification PAYMENT_RECEIVED
   f. Générer reçu PDF (via DocumentService)
4. Si échec → Payment.status = FAILED

getBookingPayments(String bookingId, String userId) → List<PaymentResponse>

## ÉTAPE 6 — Controller

PaymentController (/api/v1/payments) :
- POST /initiate              → initier paiement (CLIENT)
- POST /webhook               → webhook CinetPay (public, pas d'auth JWT)
- GET  /bookings/{id}/payments → historique (CLIENT - ownership, MANAGER+)
- GET  /admin/payments         → tous les paiements (MANAGER+)

## VALIDATION
[ ] POST /payments/initiate retourne un lien de paiement CinetPay
[ ] Webhook valide la signature avant traitement
[ ] Booking passe à CONFIRMED après acompte reçu
[ ] Reçu PDF généré automatiquement (même si vide pour l'instant)
[ ] Endpoint webhook accessible sans JWT
