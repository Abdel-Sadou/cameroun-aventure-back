# PROMPT 08 — Notifications, CMS, Dashboard, Partner
# Lire MASTER_CONTEXT.md EN ENTIER avant de commencer
# PROMPTS 01-07 doivent être complétés avant

---

## MISSION
Générer le système de notifications complet, le CMS,
le dashboard admin et la gestion des partenaires.

## ÉTAPE 1 — ENTITÉS

Notification.java  : section 6.18 de MASTER_CONTEXT
BlogPost.java      : section 6.19 de MASTER_CONTEXT
FAQ.java           : section 6.20 de MASTER_CONTEXT
Partner.java       : section 6.17 de MASTER_CONTEXT

## ÉTAPE 2 — NOTIFICATIONS

NotificationRepository :
- findAllByUserIdAndDeletedFalse(String, Pageable) → Page<Notification>
- countByUserIdAndReadFalse(String) → long
- findAllByUserIdAndReadFalse(String) → List<Notification>

EmailTemplateService :
Créer des méthodes qui retournent du HTML stylé pour chaque type d'email.
Couleurs : vert #1B4332, amber #F4A261, fond blanc.
Templates à créer (méthodes Java qui retournent String HTML) :
- welcome(String firstName) → email de bienvenue
- bookingConfirmation(Booking) → confirmation réservation
- paymentReceived(Payment) → reçu paiement
- departureReminder(Booking, int daysLeft) → rappel J-30, J-7, J-1
- documentsReady(Booking) → documents disponibles
- reviewRequest(Booking) → demande d'avis post-voyage
- quoteSent(Quote) → devis envoyé avec PDF
- quoteExpiring(Quote) → devis sur le point d'expirer
- passwordReset(String resetLink) → réinitialisation mdp
- emailVerification(String verifyLink) → vérification email

NotificationService + NotificationServiceImpl :

notify(String userId, NotificationType type, String title, String message,
       String relatedEntityType, String relatedEntityId) :
- Créer Notification en base
- Envoyer email selon le type (EmailTemplateService + Spring Mail)

IMPLÉMENTER LES 13 TRIGGERS (section 8 notifications, MASTER_CONTEXT) :
notifyBookingCreated(Booking)
notifyBookingConfirmed(Booking)
notifyBookingCancelled(Booking, String reason)
notifyPaymentReceived(Payment)
notifyDepartureReminder(Booking, int daysLeft)  [appelé par scheduler]
notifyDocumentsReady(Booking)
notifyWelcomeBack(Booking)
notifyReviewRequest(Booking)
notifyQuoteReceived(Quote)
notifyQuoteExpiring(Quote)
notifyNewMessage(Message, User recipient)
notifyWaitlistAvailable(DepartureDate)
notifyManagerNewBooking(Booking)

ScheduledNotificationService :
@Scheduled(cron = "0 8 * * * ?") sendDailyReminders() :
- Trouver bookings avec départ dans 30j → notifyDepartureReminder(..., 30)
- Trouver bookings avec départ dans 7j  → notifyDepartureReminder(..., 7)
- Trouver bookings avec départ dans 1j  → notifyDepartureReminder(..., 1)
- Trouver bookings terminés à J+2       → notifyReviewRequest()
- Trouver bookings terminés à J+2 (retour) → notifyWelcomeBack()
- Trouver devis expirant dans 2j        → notifyQuoteExpiring()

NotificationController (/api/v1/notifications) :
- GET  /                  → mes notifications paginées (CLIENT+)
- GET  /unread-count      → nombre non lus
- PUT  /{id}/read         → marquer lu
- PUT  /read-all          → tout marquer lu
- DELETE /{id}            → supprimer (soft)

## ÉTAPE 3 — CMS

Repositories :
BlogPostRepository :
- findBySlug(String) → Optional<BlogPost>
- findAllByPublishedTrueAndDeletedFalse(Pageable) → Page<BlogPost>
- findAllByDeletedFalse(Pageable) → Page<BlogPost>     [admin]
- findAllByCategory(String, Pageable) → Page<BlogPost>

FaqRepository :
- findAllByPublishedTrueOrderByOrderIndexAsc() → List<FAQ>
- findAllByOrderByOrderIndexAsc() → List<FAQ>          [admin]
- findAllByCategory(String) → List<FAQ>

DTOs Blog :
BlogPostCreateRequest : title, content, excerpt, coverImage, category, tags, published
BlogPostResponse : tous les champs + authorName
BlogPostSummaryResponse : id, title, slug, excerpt, coverImage, category, publishedAt, viewCount

DTOs FAQ :
FaqCreateRequest : question, answer, category, orderIndex, published
FaqResponse : id, question, answer, category, orderIndex

Services :
BlogService + BlogServiceImpl :
- getAll(Pageable) → Page<BlogPostSummaryResponse>       [public, published only]
- getBySlug(String) → BlogPostResponse (incrémenter viewCount)
- getAllAdmin(Pageable) → Page<BlogPostSummaryResponse>   [MANAGER+, tous]
- create(BlogPostCreateRequest, String authorId)          [MANAGER+]
  → Générer slug automatiquement (SlugUtil)
  → publishedAt = now() si published = true
- update(String id, BlogPostCreateRequest)                [MANAGER+]
- delete(String id)                                       [MANAGER+]

FaqService + FaqServiceImpl :
- getAll() → List<FaqResponse>             [public]
- getAllAdmin() → List<FaqResponse>        [MANAGER+]
- create(FaqCreateRequest)                 [MANAGER+]
- update(String id, FaqCreateRequest)      [MANAGER+]
- delete(String id)                        [MANAGER+]
- reorder(List<FaqReorderRequest>)         [MANAGER+]

Controllers :
BlogController (/api/v1/blog) :
- GET  /           → public, paginé
- GET  /{slug}     → public
- POST /admin/blog          [MANAGER+]
- PUT  /admin/blog/{id}     [MANAGER+]
- DELETE /admin/blog/{id}   [MANAGER+]
- GET  /admin/blog          [MANAGER+, tous]

FaqController (/api/v1/faq) :
- GET  /           → public
- POST /admin/faq           [MANAGER+]
- PUT  /admin/faq/{id}      [MANAGER+]
- DELETE /admin/faq/{id}    [MANAGER+]
- PUT  /admin/faq/reorder   [MANAGER+]

## ÉTAPE 4 — PARTNER (Prestataire)

PartnerRepository :
- findAllByActiveTrueAndDeletedFalse() → List<Partner>
- findAllByDeletedFalse(Pageable) → Page<Partner>
- findAllByType(PartnerType) → List<Partner>
- findAllByRegion(String) → List<Partner>

DTOs :
PartnerCreateRequest : name, type, contact, phone, email, address,
  region, description, costPerPerson, currency
PartnerResponse : tous les champs

PartnerService + PartnerServiceImpl :
- getAll(Pageable) → Page<PartnerResponse>     [MANAGER+]
- getByType(PartnerType) → List<PartnerResponse> [MANAGER+]
- create(PartnerCreateRequest)                 [MANAGER+]
- update(String id, PartnerCreateRequest)      [MANAGER+]
- delete(String id)                            [MANAGER+]

PartnerController (/api/v1/admin/partners) : CRUD complet [MANAGER+]

## ÉTAPE 5 — DASHBOARD

DashboardService :

getGlobalStats() → DashboardStatsResponse :
- totalBookings, bookingsThisMonth, bookingsGrowth (% vs mois précédent)
- totalRevenue, revenueThisMonth, revenueGrowth
- totalClients, newClientsThisMonth
- averageOccupancyRate (places vendues / places totales)
- topCircuits : List<{circuitTitle, bookingsCount, revenue}> (top 5)
- bookingsByStatus : Map<BookingStatus, Long>
- revenueByMonth : List<{month, revenue}> (12 derniers mois)

getGuideSchedule(String guideId) → List<DepartureScheduleResponse> :
- Départs assignés au guide, triés par date

getDepartureCalendar(int year, int month) → List<DepartureCalendarResponse> :
- Tous les départs du mois avec leurs bookings

DashboardController (/api/v1/admin) :
- GET /stats                      [MANAGER+]
- GET /stats/revenue              [MANAGER+] (paramètre: year, month)
- GET /guides/{id}/schedule       [MANAGER+]
- GET /calendar                   [MANAGER+] (params: year, month)
- GET /bookings/export            [MANAGER+] → CSV des réservations
- GET /clients/export             [MANAGER+] → CSV des clients

## VALIDATION
[ ] Tous les 13 triggers de notification fonctionnent
[ ] Scheduler envoie les rappels aux bonnes dates
[ ] Dashboard stats calcule correctement
[ ] Blog et FAQ gérables depuis l'admin
[ ] Export CSV fonctionne
