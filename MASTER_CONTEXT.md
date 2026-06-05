# MASTER CONTEXT — Backend Cameroun Aventure
# Référence absolue pour tous les prompts Claude Code
# Lire ce fichier EN ENTIER avant de générer quoi que ce soit

---

## 1. IDENTITÉ DU PROJET

```
Nom          : Cameroun Aventure — Plateforme Tourisme
Backend      : Spring Boot 3.x
Base données : PostgreSQL
Auth         : JWT (Access Token + Refresh Token)
API          : REST, versionnée /api/v1/
Docs API     : Swagger / OpenAPI 3
```

---

## 2. ARCHITECTURE — Modulaire Monolithique

```
cameroun-aventure-backend/
├── src/main/java/com/camerounaventure/
│   ├── CameroupAventureApplication.java
│   ├── config/
│   │   ├── SecurityConfig.java
│   │   ├── JwtConfig.java
│   │   ├── SwaggerConfig.java
│   │   ├── MailConfig.java
│   │   ├── CinetPayConfig.java
│   │   └── DataInitializer.java
│   ├── shared/
│   │   ├── entity/
│   │   │   └── BaseEntity.java
│   │   ├── exception/
│   │   │   ├── BusinessException.java
│   │   │   ├── ResourceNotFoundException.java
│   │   │   └── GlobalExceptionHandler.java
│   │   ├── response/
│   │   │   ├── ApiResponse.java
│   │   │   └── PageResponse.java
│   │   └── util/
│   │       ├── SlugUtil.java
│   │       └── ReferenceGenerator.java
│   └── module/
│       ├── auth/
│       ├── user/
│       ├── circuit/
│       ├── destination/
│       ├── departure/
│       ├── booking/
│       ├── participant/
│       ├── payment/
│       ├── document/
│       ├── timeline/
│       ├── review/
│       ├── messaging/
│       ├── quote/
│       ├── notification/
│       ├── cms/
│       ├── partner/
│       ├── dashboard/
│       └── ai/
├── src/main/resources/
│   ├── application.properties
│   ├── application-dev.properties
│   ├── application-prod.properties
│   └── templates/email/
└── pom.xml
```

### Structure interne de chaque module
```
module/circuit/
├── controller/   CircuitController.java
├── service/      CircuitService.java + CircuitServiceImpl.java
├── repository/   CircuitRepository.java
├── entity/       Circuit.java + ItineraryDay.java
├── dto/
│   ├── request/  CircuitCreateRequest.java + CircuitUpdateRequest.java
│   └── response/ CircuitResponse.java + CircuitSummaryResponse.java
└── mapper/       CircuitMapper.java
```

---

## 3. CONVENTIONS ABSOLUES — Ne jamais dévier

```
Package racine   : com.camerounaventure
Langue du code   : Anglais (variables, méthodes, classes)
Langue des msgs  : Français (messages d'erreur, emails)
IDs              : UUID (String), généré automatiquement
Dates            : LocalDateTime (avec timezone UTC)
Prix             : BigDecimal (jamais double ou float)
Soft delete      : deleted = false sur BaseEntity (jamais de DELETE SQL)
API prefix       : /api/v1/
Pagination       : tous les endpoints de liste sont paginés
Response wrapper : toujours ApiResponse<T> ou ApiResponse<Page<T>>
```

---

## 4. BASE ENTITY — Héritée par TOUTES les entités

```java
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @CreatedBy
    private String createdBy;

    @LastModifiedBy
    private String updatedBy;

    @Column(nullable = false)
    private boolean deleted = false;
}
```

---

## 5. ENUMS — Référence exacte

```java
// Rôles utilisateurs
enum RoleName { SUPER_ADMIN, MANAGER, GUIDE, CLIENT }

// Difficulté circuit
enum Difficulty { EASY, MODERATE, HARD, VERY_HARD }

// Catégorie circuit
enum CircuitCategory { SAFARI, TREKKING, CULTURAL, BEACH, ECOTOURISM, CUSTOM }

// Statut date de départ
enum DepartureDateStatus { OPEN, FULL, WAITLIST, CLOSED, CANCELLED }

// Saison
enum Season { HIGH, LOW, NORMAL }

// Statut réservation
enum BookingStatus { PENDING, CONFIRMED, IN_PROGRESS, COMPLETED, CANCELLED, EXPIRED }

// Options de réservation
enum BookingOption { INSURANCE, AIRPORT_TRANSFER, SINGLE_ROOM }

// Préférence chambre
enum RoomPreference { SINGLE, DOUBLE, TWIN, NO_PREFERENCE }

// Type de paiement
enum PaymentType { DEPOSIT, BALANCE, REFUND }

// Statut paiement
enum PaymentStatus { PENDING, COMPLETED, FAILED, REFUNDED }

// Méthode de paiement
enum PaymentMethod { MTN_MONEY, ORANGE_MONEY, VISA, MASTERCARD }

// Type de document
enum DocumentType { CONTRACT, PROGRAMME, PACKING_LIST, RECEIPT, INVOICE, GROUP_SHEET, QUOTE_PDF }

// Statut étape timeline
enum TimelineStatus { UPCOMING, CURRENT, COMPLETED }

// Statut conversation
enum ConversationStatus { OPEN, CLOSED, PENDING }

// Statut devis
enum QuoteStatus { PENDING, SENT, ACCEPTED, REFUSED, EXPIRED }

// Type de réduction
enum DiscountType { PERCENTAGE, FIXED_AMOUNT }

// Type de partenaire
enum PartnerType { HOTEL, LODGE, TRANSPORT, NATIONAL_PARK, LOCAL_GUIDE }

// Type de notification
enum NotificationType {
    BOOKING_CONFIRMED, BOOKING_CANCELLED, BOOKING_EXPIRING,
    PAYMENT_RECEIVED, PAYMENT_REMINDER, PAYMENT_OVERDUE,
    DEPARTURE_REMINDER_30, DEPARTURE_REMINDER_7, DEPARTURE_REMINDER_1,
    DOCUMENTS_READY, WELCOME_BACK, REVIEW_REQUEST,
    QUOTE_RECEIVED, QUOTE_EXPIRING,
    NEW_MESSAGE, WAITLIST_AVAILABLE
}
```

---

## 6. ENTITÉS — Champs exacts

### 6.1 Role
```java
@Entity @Table(name = "roles")
public class Role {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(unique = true, nullable = false)
    private RoleName name;
}
```

### 6.2 User
```java
@Entity @Table(name = "users")
public class User extends BaseEntity {
    @Column(nullable = false)          private String firstName;
    @Column(nullable = false)          private String lastName;
    @Column(unique = true, nullable = false) private String email;
    @Column(nullable = false)          private String password;          // BCrypt
    private String phone;
    private String whatsapp;
    private String profilePhoto;
    private String bio;                                                  // pour les guides
    private String languages;                                            // pour les guides, ex: "fr,en,de"
    private String specialties;                                          // pour les guides

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    private boolean enabled = true;
    private boolean emailVerified = false;
    private String emailVerificationToken;
    private String resetPasswordToken;
    private LocalDateTime resetPasswordTokenExpiry;
    private int failedLoginAttempts = 0;
    private LocalDateTime lockedUntil;

    @OneToMany(mappedBy = "user")      private List<Booking> bookings;
    @OneToMany(mappedBy = "user")      private List<Conversation> conversations;
    @OneToMany(mappedBy = "user")      private List<Review> reviews;
    @OneToMany(mappedBy = "user")      private List<Notification> notifications;
}
```

### 6.3 Circuit
```java
@Entity @Table(name = "circuits")
public class Circuit extends BaseEntity {
    @Column(nullable = false)          private String title;
    @Column(unique = true, nullable = false) private String slug;
    @Column(columnDefinition = "TEXT") private String description;
    private String shortDescription;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;                                            // prix de base en FCFA

    @Enumerated(EnumType.STRING)
    private Difficulty difficulty;

    private int daysCount;
    private int nightsCount;
    private Integer minAge;
    private Integer maxAge;
    private int minParticipants = 1;
    private int maxParticipants;

    @Enumerated(EnumType.STRING)
    private CircuitCategory category;

    @ElementCollection
    @CollectionTable(name = "circuit_tags")
    private List<String> tags = new ArrayList<>();

    private String coverImage;

    @ElementCollection
    @CollectionTable(name = "circuit_images")
    private List<String> images = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "circuit_includes")
    private List<String> includes = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "circuit_excludes")
    private List<String> excludes = new ArrayList<>();

    private String region;
    private String country = "Cameroun";
    private Double latitude;
    private Double longitude;

    private boolean featured = false;
    private boolean published = false;
    private int viewCount = 0;

    @ManyToOne
    @JoinColumn(name = "destination_id")
    private Destination destination;

    @OneToMany(mappedBy = "circuit", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("dayNumber ASC")
    private List<ItineraryDay> itinerary = new ArrayList<>();

    @OneToMany(mappedBy = "circuit", cascade = CascadeType.ALL)
    private List<DepartureDate> departureDates = new ArrayList<>();

    @OneToMany(mappedBy = "circuit")
    private List<Review> reviews = new ArrayList<>();
}
```

### 6.4 ItineraryDay
```java
@Entity @Table(name = "itinerary_days")
public class ItineraryDay extends BaseEntity {
    private int dayNumber;
    private String title;
    @Column(columnDefinition = "TEXT") private String description;
    private String accommodation;
    private String meals;                                                // ex: "Petit-déjeuner, Déjeuner"
    private String activities;

    @ManyToOne @JoinColumn(name = "circuit_id", nullable = false)
    private Circuit circuit;
}
```

### 6.5 Destination
```java
@Entity @Table(name = "destinations")
public class Destination extends BaseEntity {
    @Column(nullable = false)          private String name;
    @Column(unique = true, nullable = false) private String slug;
    private String country;
    private String region;
    @Column(columnDefinition = "TEXT") private String description;
    @Column(columnDefinition = "TEXT") private String practicalInfo;     // visa, santé, devises
    private String bestTimeToVisit;
    private String coverImage;

    @ElementCollection
    @CollectionTable(name = "destination_images")
    private List<String> images = new ArrayList<>();

    private Double latitude;
    private Double longitude;
    private boolean published = false;

    @OneToMany(mappedBy = "destination")
    private List<Circuit> circuits = new ArrayList<>();
}
```

### 6.6 DepartureDate
```java
@Entity @Table(name = "departure_dates")
public class DepartureDate extends BaseEntity {
    @Column(nullable = false)          private LocalDate departureDate;
    private LocalDate returnDate;
    private LocalDate registrationDeadline;
    private int minParticipants;
    private int maxParticipants;
    private int availableSpots;

    @Column(precision = 12, scale = 2)
    private BigDecimal priceOverride;                                    // null = prix du circuit

    @Enumerated(EnumType.STRING)
    private DepartureDateStatus status = DepartureDateStatus.OPEN;

    @Enumerated(EnumType.STRING)
    private Season season = Season.NORMAL;

    @ManyToOne @JoinColumn(name = "circuit_id", nullable = false)
    private Circuit circuit;

    @ManyToOne @JoinColumn(name = "guide_id")
    private User guide;                                                  // rôle GUIDE

    @OneToMany(mappedBy = "departureDate")
    private List<Booking> bookings = new ArrayList<>();
}
```

### 6.7 Booking
```java
@Entity @Table(name = "bookings")
public class Booking extends BaseEntity {
    @Column(unique = true, nullable = false)
    private String bookingReference;                                     // CA-2026-XXXXX

    @ManyToOne @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne @JoinColumn(name = "departure_date_id", nullable = false)
    private DepartureDate departureDate;

    @Enumerated(EnumType.STRING)
    private BookingStatus status = BookingStatus.PENDING;

    @ElementCollection
    @CollectionTable(name = "booking_options")
    @Enumerated(EnumType.STRING)
    private List<BookingOption> options = new ArrayList<>();

    @Column(precision = 12, scale = 2) private BigDecimal totalPrice;
    @Column(precision = 12, scale = 2) private BigDecimal depositAmount; // 30%
    @Column(precision = 12, scale = 2) private BigDecimal remainingAmount;
    @Column(precision = 12, scale = 2) private BigDecimal discountAmount = BigDecimal.ZERO;

    @ManyToOne @JoinColumn(name = "promo_code_id")
    private PromoCode promoCode;

    private LocalDateTime expiresAt;                                     // +24h si non payé
    private LocalDateTime confirmedAt;
    private LocalDateTime cancelledAt;
    private String cancellationReason;
    @Column(columnDefinition = "TEXT") private String specialRequests;
    @Column(columnDefinition = "TEXT") private String internalNotes;     // admin uniquement

    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Participant> participants = new ArrayList<>();

    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL)
    private List<Payment> payments = new ArrayList<>();

    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL)
    private List<Document> documents = new ArrayList<>();

    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL)
    @OrderBy("orderIndex ASC")
    private List<TimelineStep> timelineSteps = new ArrayList<>();

    @OneToOne(mappedBy = "booking")
    private Review review;
}
```

### 6.8 Participant
```java
@Entity @Table(name = "participants")
public class Participant extends BaseEntity {
    @Column(nullable = false)  private String firstName;
    @Column(nullable = false)  private String lastName;
    private String email;
    private String phone;
    private String nationality;
    private String passportNumber;
    private LocalDate passportExpiry;
    private LocalDate dateOfBirth;
    private String emergencyContactName;
    private String emergencyContactPhone;
    private String dietaryRestrictions;
    private String medicalNeeds;

    @Enumerated(EnumType.STRING)
    private RoomPreference roomPreference = RoomPreference.NO_PREFERENCE;

    @ManyToOne @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;
}
```

### 6.9 Payment
```java
@Entity @Table(name = "payments")
public class Payment extends BaseEntity {
    @ManyToOne @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    private String currency = "XAF";                                     // FCFA

    @Enumerated(EnumType.STRING) private PaymentType type;
    @Enumerated(EnumType.STRING) private PaymentStatus status = PaymentStatus.PENDING;
    @Enumerated(EnumType.STRING) private PaymentMethod paymentMethod;

    private String transactionId;                                        // ID CinetPay
    private String cinetpayToken;
    private String cinetpayPaymentUrl;

    private LocalDateTime paidAt;
    @Column(columnDefinition = "TEXT") private String metadata;          // JSON CinetPay
}
```

### 6.10 Document
```java
@Entity @Table(name = "documents")
public class Document extends BaseEntity {
    @ManyToOne @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @Enumerated(EnumType.STRING)
    private DocumentType type;

    private String fileName;
    private String filePath;
    private Long fileSize;
    private LocalDateTime generatedAt;
    private int downloadCount = 0;
}
```

### 6.11 TimelineStep
```java
@Entity @Table(name = "timeline_steps")
public class TimelineStep extends BaseEntity {
    @ManyToOne @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    private String title;
    @Column(columnDefinition = "TEXT") private String description;
    private LocalDate stepDate;
    private int orderIndex;

    @Enumerated(EnumType.STRING)
    private TimelineStatus status = TimelineStatus.UPCOMING;

    @ElementCollection
    @CollectionTable(name = "timeline_step_photos")
    private List<String> photos = new ArrayList<>();

    @ManyToOne @JoinColumn(name = "added_by")
    private User addedBy;
}
```

### 6.12 Review
```java
@Entity @Table(name = "reviews")
public class Review extends BaseEntity {
    @OneToOne @JoinColumn(name = "booking_id", nullable = false, unique = true)
    private Booking booking;

    @ManyToOne @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne @JoinColumn(name = "circuit_id", nullable = false)
    private Circuit circuit;

    @Column(nullable = false) private int globalRating;                  // 1-5
    private int guideRating;
    private int organizationRating;
    private int accommodationRating;
    private int valueRating;

    @Column(columnDefinition = "TEXT") private String comment;

    @ElementCollection
    @CollectionTable(name = "review_photos")
    private List<String> photos = new ArrayList<>();

    private boolean published = false;
    @Column(columnDefinition = "TEXT") private String adminReply;
    private LocalDateTime adminReplyAt;
}
```

### 6.13 Conversation
```java
@Entity @Table(name = "conversations")
public class Conversation extends BaseEntity {
    @ManyToOne @JoinColumn(name = "user_id", nullable = false)
    private User user;                                                   // le client

    @ManyToOne @JoinColumn(name = "assigned_to")
    private User assignedTo;                                             // manager/admin

    @ManyToOne @JoinColumn(name = "booking_id")
    private Booking booking;                                             // optionnel

    private String subject;

    @Enumerated(EnumType.STRING)
    private ConversationStatus status = ConversationStatus.OPEN;

    private LocalDateTime lastMessageAt;

    @OneToMany(mappedBy = "conversation", cascade = CascadeType.ALL)
    @OrderBy("sentAt ASC")
    private List<Message> messages = new ArrayList<>();
}
```

### 6.14 Message
```java
@Entity @Table(name = "messages")
public class Message extends BaseEntity {
    @ManyToOne @JoinColumn(name = "conversation_id", nullable = false)
    private Conversation conversation;

    @ManyToOne @JoinColumn(name = "sender_id", nullable = false)
    private User sender;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;

    private LocalDateTime sentAt;
    private LocalDateTime readAt;
}
```

### 6.15 Quote (Devis)
```java
@Entity @Table(name = "quotes")
public class Quote extends BaseEntity {
    @Column(unique = true, nullable = false)
    private String quoteReference;                                       // DEV-2026-XXXXX

    @ManyToOne @JoinColumn(name = "user_id")
    private User user;                                                   // null si visiteur anonyme

    private String firstName;
    private String lastName;
    @Column(nullable = false) private String email;
    private String phone;

    @ManyToOne @JoinColumn(name = "circuit_id")
    private Circuit circuit;                                             // null si destination libre

    private String destinationText;                                      // si circuit non choisi
    private LocalDate desiredDepartureDate;
    private int participantsCount;
    private int desiredDuration;
    @Column(precision = 12, scale = 2) private BigDecimal budget;
    @Column(columnDefinition = "TEXT") private String message;

    @Column(precision = 12, scale = 2) private BigDecimal proposedPrice;
    private LocalDate validUntil;

    @Enumerated(EnumType.STRING)
    private QuoteStatus status = QuoteStatus.PENDING;

    private String quoteDocumentPath;                                    // PDF généré
    @Column(columnDefinition = "TEXT") private String adminNotes;

    @OneToOne @JoinColumn(name = "converted_booking_id")
    private Booking convertedToBooking;                                  // après acceptation
}
```

### 6.16 PromoCode
```java
@Entity @Table(name = "promo_codes")
public class PromoCode extends BaseEntity {
    @Column(unique = true, nullable = false) private String code;
    private String description;

    @Enumerated(EnumType.STRING)
    private DiscountType discountType;

    @Column(precision = 10, scale = 2, nullable = false)
    private BigDecimal discountValue;

    private int maxUsages = 0;                                           // 0 = illimité
    private int currentUsages = 0;
    private LocalDate validFrom;
    private LocalDate validUntil;
    private boolean active = true;

    @ManyToMany
    @JoinTable(name = "promo_code_circuits")
    private List<Circuit> circuits = new ArrayList<>();                  // vide = tous les circuits
}
```

### 6.17 Partner (Prestataire)
```java
@Entity @Table(name = "partners")
public class Partner extends BaseEntity {
    @Column(nullable = false)  private String name;
    @Enumerated(EnumType.STRING) private PartnerType type;
    private String contact;
    private String phone;
    private String email;
    private String address;
    private String region;
    @Column(columnDefinition = "TEXT") private String description;
    @Column(precision = 10, scale = 2) private BigDecimal costPerPerson;
    private String currency = "XAF";
    private boolean active = true;
}
```

### 6.18 Notification
```java
@Entity @Table(name = "notifications")
public class Notification extends BaseEntity {
    @ManyToOne @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    private NotificationType type;

    private String title;
    @Column(columnDefinition = "TEXT") private String message;
    private boolean read = false;
    private LocalDateTime readAt;
    private String relatedEntityType;                                    // "BOOKING", "PAYMENT"...
    private String relatedEntityId;
}
```

### 6.19 BlogPost
```java
@Entity @Table(name = "blog_posts")
public class BlogPost extends BaseEntity {
    @Column(nullable = false)          private String title;
    @Column(unique = true, nullable = false) private String slug;
    @Column(columnDefinition = "TEXT") private String content;
    private String excerpt;
    private String coverImage;
    private String category;

    @ManyToOne @JoinColumn(name = "author_id")
    private User author;

    @ElementCollection
    @CollectionTable(name = "blog_tags")
    private List<String> tags = new ArrayList<>();

    private boolean published = false;
    private LocalDateTime publishedAt;
    private int viewCount = 0;
}
```

### 6.20 FAQ
```java
@Entity @Table(name = "faqs")
public class FAQ extends BaseEntity {
    @Column(nullable = false)          private String question;
    @Column(columnDefinition = "TEXT", nullable = false) private String answer;
    private String category;
    private int orderIndex = 0;
    private boolean published = true;
}
```

---

## 7. RELATIONS — Résumé

```
Role         ←(N:1)─ User
User         ─(1:N)→ Booking
User         ─(1:N)→ Conversation        (en tant que client)
User         ─(1:N)→ Message             (en tant qu'expéditeur)
User         ─(1:N)→ Review
User         ─(1:N)→ Notification
User         ─(1:N)→ DepartureDate       (en tant que guide assigné)
User         ─(1:N)→ BlogPost            (en tant qu'auteur)
Booking      ─(N:1)→ User
Booking      ─(N:1)→ DepartureDate
Booking      ─(1:N)→ Participant
Booking      ─(1:N)→ Payment
Booking      ─(1:N)→ Document
Booking      ─(1:N)→ TimelineStep
Booking      ─(1:1)→ Review
Booking      ─(N:1)→ PromoCode
DepartureDate─(N:1)→ Circuit
DepartureDate─(N:1)→ User (guide)
DepartureDate─(1:N)→ Booking
Circuit      ─(1:N)→ DepartureDate
Circuit      ─(1:N)→ ItineraryDay
Circuit      ─(1:N)→ Review
Circuit      ─(N:1)→ Destination
Destination  ─(1:N)→ Circuit
Review       ─(1:1)→ Booking
Review       ─(N:1)→ User
Review       ─(N:1)→ Circuit
Conversation ─(N:1)→ User (client)
Conversation ─(N:1)→ User (manager)
Conversation ─(N:1)→ Booking (optionnel)
Conversation ─(1:N)→ Message
Message      ─(N:1)→ Conversation
Message      ─(N:1)→ User (expéditeur)
Quote        ─(N:1)→ User (optionnel)
Quote        ─(N:1)→ Circuit (optionnel)
Quote        ─(1:1)→ Booking (après acceptation)
PromoCode    ─(N:N)→ Circuit
TimelineStep ─(N:1)→ Booking
TimelineStep ─(N:1)→ User (addedBy)
```

---

## 8. RÈGLES MÉTIER CRITIQUES

### Réservation
```
R1 : Créer BOOKING → vérifier availableSpots > 0 sur DepartureDate
R2 : Créer BOOKING → verrouiller une place (availableSpots--)
R3 : BOOKING.expiresAt = createdAt + 24h
R4 : Si paiement acompte non reçu avant expiresAt → status = EXPIRED, libérer la place
R5 : BOOKING.totalPrice = (circuit.price * participants.size) + optionsPrices - discountAmount
R6 : BOOKING.depositAmount = totalPrice * 0.30
R7 : BOOKING.remainingAmount = totalPrice - depositAmount
```

### Paiement
```
P1 : Paiement acompte reçu (webhook) → BOOKING.status = CONFIRMED
P2 : Paiement solde reçu → BOOKING.remainingAmount = 0
P3 : Annulation J-30 → remboursement 100% de l'acompte
P4 : Annulation J-15 → remboursement 50% de l'acompte
P5 : Annulation J-7 → aucun remboursement
```

### Avis
```
RV1 : Review possible UNIQUEMENT si booking.status = COMPLETED
RV2 : Un booking ne peut avoir qu'un seul Review (OneToOne)
RV3 : Review.globalRating doit être entre 1 et 5
```

### Guide
```
G1 : Un guide ne peut pas être assigné à 2 DepartureDates le même jour
G2 : Vérification avant assignation : SELECT count FROM departure_dates
     WHERE guide_id = ? AND departure_date = ? AND deleted = false
```

### Devis
```
D1 : Devis → relance automatique si pas de réponse après 48h
D2 : Devis accepté → génère automatiquement un BOOKING
D3 : Devis expiré après validUntil
```

### PromoCode
```
PC1 : Vérifier active = true ET validFrom <= today <= validUntil
PC2 : Vérifier currentUsages < maxUsages (si maxUsages > 0)
PC3 : Incrémenter currentUsages à l'utilisation
```

---

## 9. API RESPONSE FORMAT

```java
// Toutes les réponses utilisent ce wrapper
public class ApiResponse<T> {
    private boolean success;
    private String message;
    private T data;
    private LocalDateTime timestamp = LocalDateTime.now();
}

// Pour les listes paginées
public class PageResponse<T> {
    private List<T> content;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
    private boolean last;
}
```

---

## 10. ENDPOINTS — Vue d'ensemble

```
AUTH
POST   /api/v1/auth/register
POST   /api/v1/auth/login
POST   /api/v1/auth/refresh
POST   /api/v1/auth/logout
POST   /api/v1/auth/forgot-password
POST   /api/v1/auth/reset-password
GET    /api/v1/auth/verify-email/{token}

CIRCUITS (public + admin)
GET    /api/v1/circuits                    → liste paginée + filtres
GET    /api/v1/circuits/{slug}             → détail
GET    /api/v1/circuits/featured           → circuits en vedette
POST   /api/v1/admin/circuits              → créer (MANAGER+)
PUT    /api/v1/admin/circuits/{id}         → modifier
DELETE /api/v1/admin/circuits/{id}         → soft delete

DEPARTURE DATES
GET    /api/v1/circuits/{id}/departures    → dates de départ disponibles
POST   /api/v1/admin/departures            → créer
PUT    /api/v1/admin/departures/{id}       → modifier
PUT    /api/v1/admin/departures/{id}/guide → assigner un guide

DESTINATIONS
GET    /api/v1/destinations
GET    /api/v1/destinations/{slug}
POST   /api/v1/admin/destinations

BOOKINGS
POST   /api/v1/bookings                    → créer (CLIENT)
GET    /api/v1/bookings/my                 → mes réservations (CLIENT)
GET    /api/v1/bookings/{reference}        → détail
DELETE /api/v1/bookings/{id}/cancel        → annuler
GET    /api/v1/admin/bookings              → toutes les réservations (MANAGER+)
PUT    /api/v1/admin/bookings/{id}/status  → changer statut

PAYMENTS
POST   /api/v1/payments/initiate           → initier paiement CinetPay
POST   /api/v1/payments/webhook            → webhook CinetPay (public, sécurisé par signature)
GET    /api/v1/bookings/{id}/payments      → historique paiements

TIMELINE
GET    /api/v1/bookings/{id}/timeline      → voir la timeline
POST   /api/v1/admin/timeline/{bookingId}  → ajouter une étape (GUIDE, MANAGER)
PUT    /api/v1/admin/timeline/{stepId}     → modifier une étape
POST   /api/v1/admin/timeline/{stepId}/photos → upload photos

REVIEWS
POST   /api/v1/reviews                     → créer avis (CLIENT, booking COMPLETED)
GET    /api/v1/circuits/{id}/reviews       → avis du circuit
PUT    /api/v1/admin/reviews/{id}/reply    → répondre à un avis
PUT    /api/v1/admin/reviews/{id}/publish  → publier/masquer

MESSAGING
GET    /api/v1/conversations               → mes conversations
POST   /api/v1/conversations               → créer conversation
GET    /api/v1/conversations/{id}/messages → messages
POST   /api/v1/conversations/{id}/messages → envoyer message

QUOTES
POST   /api/v1/quotes                      → demander devis (public)
GET    /api/v1/admin/quotes                → toutes les demandes
PUT    /api/v1/admin/quotes/{id}/send      → envoyer devis au client
PUT    /api/v1/admin/quotes/{id}/convert   → convertir en réservation

NOTIFICATIONS
GET    /api/v1/notifications               → mes notifications (CLIENT)
PUT    /api/v1/notifications/{id}/read     → marquer comme lu
PUT    /api/v1/notifications/read-all      → tout marquer lu

ADMIN - USERS
GET    /api/v1/admin/users
PUT    /api/v1/admin/users/{id}/role
PUT    /api/v1/admin/users/{id}/toggle     → activer/désactiver

ADMIN - GUIDES
GET    /api/v1/admin/guides                → liste des guides
GET    /api/v1/admin/guides/{id}/schedule  → planning d'un guide

ADMIN - DASHBOARD
GET    /api/v1/admin/stats                 → statistiques générales
GET    /api/v1/admin/stats/revenue         → revenus par période
GET    /api/v1/admin/stats/bookings        → réservations par statut

CMS
GET    /api/v1/blog
GET    /api/v1/blog/{slug}
POST   /api/v1/admin/blog
GET    /api/v1/faq
POST   /api/v1/admin/faq

AI
POST   /api/v1/ai/chat                     → chatbot recommandation
POST   /api/v1/ai/quote                    → devis automatique IA
POST   /api/v1/ai/assistant                → assistant voyage (CLIENT auth)
```

---

## 11. SÉCURITÉ — Matrice des accès

```
ENDPOINT               PUBLIC  CLIENT  GUIDE   MANAGER  SUPER_ADMIN
───────────────────────────────────────────────────────────────────
GET /circuits            ✅      ✅      ✅       ✅         ✅
POST /bookings           ❌      ✅      ❌       ❌         ❌
GET /bookings/my         ❌      ✅      ❌       ❌         ❌
GET /admin/bookings      ❌      ❌      ❌       ✅         ✅
POST /admin/circuits     ❌      ❌      ❌       ✅         ✅
POST /timeline photos    ❌      ❌      ✅       ✅         ✅
GET /admin/users         ❌      ❌      ❌       ❌         ✅
POST /payments/webhook   ✅      ❌      ❌       ❌         ❌
POST /ai/chat            ✅      ✅      ❌       ❌         ❌
POST /ai/assistant       ❌      ✅      ❌       ❌         ❌
```

---

## 12. DÉPENDANCES pom.xml

```xml
<!-- Spring Boot Starter Web -->
<!-- Spring Boot Starter Data JPA -->
<!-- Spring Boot Starter Security -->
<!-- Spring Boot Starter Mail -->
<!-- Spring Boot Starter Validation -->
<!-- Spring Boot Starter Actuator -->
<!-- PostgreSQL Driver -->
<!-- JWT : io.jsonwebtoken:jjwt-api:0.11.5 -->
<!-- JWT : io.jsonwebtoken:jjwt-impl:0.11.5 -->
<!-- JWT : io.jsonwebtoken:jjwt-jackson:0.11.5 -->
<!-- Lombok -->
<!-- MapStruct : org.mapstruct:mapstruct:1.5.5.Final -->
<!-- MapStruct Processor : org.mapstruct:mapstruct-processor:1.5.5.Final -->
<!-- iText PDF : com.itextpdf:itextpdf:5.5.13.3 -->
<!-- SpringDoc OpenAPI : org.springdoc:springdoc-openapi-starter-webmvc-ui:2.3.0 -->
<!-- Apache HttpClient : org.apache.httpcomponents.client5:httpclient5 -->
```

---

## 13. APPLICATION.PROPERTIES — Clés requises

```properties
# Database
spring.datasource.url=jdbc:postgresql://localhost:5432/cameroun_aventure
spring.datasource.username=postgres
spring.datasource.password=
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false

# JWT
app.jwt.secret=
app.jwt.access-token-expiry=3600000
app.jwt.refresh-token-expiry=604800000

# Mail
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=
spring.mail.password=
spring.mail.properties.mail.smtp.starttls.enable=true

# CinetPay
app.cinetpay.api-key=
app.cinetpay.site-id=
app.cinetpay.secret-key=
app.cinetpay.notify-url=
app.cinetpay.return-url=

# Anthropic IA
app.anthropic.api-key=
app.anthropic.model=claude-sonnet-4-20250514

# Upload
app.upload.path=./uploads
app.upload.max-size=10MB

# Frontend URL (CORS)
app.frontend.url=http://localhost:4200
```

---

## 14. DATA INITIALIZER — À créer au démarrage

```java
// Créer automatiquement au démarrage si inexistants :
// 1. Les 4 rôles : SUPER_ADMIN, MANAGER, GUIDE, CLIENT
// 2. Un compte SUPER_ADMIN :
//    email    : admin@camerounaventure.com
//    password : Admin@2026 (à changer en production)
//    firstName: Admin
//    lastName : System
```

---

## 15. GÉNÉRATION DES RÉFÉRENCES

```java
// Réservations : CA-2026-00001, CA-2026-00002...
// Devis        : DEV-2026-00001, DEV-2026-00002...
// Format       : PREFIX-ANNÉE-NUMÉRO(5 chiffres)
// Générés dans : ReferenceGenerator.java (shared/util)
```

---

## INSTRUCTION FINALE POUR CLAUDE CODE

1. Lire ce fichier EN ENTIER avant de générer quoi que ce soit
2. Respecter EXACTEMENT les noms de champs définis ici
3. Respecter EXACTEMENT la structure des packages
4. Chaque entité hérite de BaseEntity
5. Toutes les réponses utilisent ApiResponse<T>
6. Toujours implémenter le soft delete (deleted = false)
7. Ne jamais utiliser double ou float pour les prix — BigDecimal uniquement
8. Tous les endpoints de liste → paginés avec PageResponse<T>
