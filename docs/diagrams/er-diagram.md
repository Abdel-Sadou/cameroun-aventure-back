# Schéma Entités-Relations — Cameroun Aventure

> Modifier ce fichier pour mettre à jour le schéma.
> Toutes les entités héritent de BaseEntity (id, createdAt, updatedAt, deleted).

```mermaid
erDiagram

    ROLE ||--o{ USER : "a"

    USER ||--o{ BOOKING : "passe"
    USER ||--o{ CONVERSATION : "ouvre"
    USER ||--o{ REVIEW : "poste"
    USER ||--o{ NOTIFICATION : "reçoit"
    USER ||--o{ BLOG_POST : "rédige"

    DESTINATION ||--o{ CIRCUIT : "contient"

    CIRCUIT ||--o{ DEPARTURE_DATE : "a"
    CIRCUIT ||--o{ REVIEW : "reçoit"
    CIRCUIT ||--o{ ITINERARY_DAY : "détaille"

    DEPARTURE_DATE }o--|| USER : "guide assigné"
    DEPARTURE_DATE ||--o{ BOOKING : "reçoit"

    BOOKING ||--o{ PARTICIPANT : "inclut"
    BOOKING ||--o{ PAYMENT : "génère"
    BOOKING ||--o{ DOCUMENT : "produit"
    BOOKING ||--o{ TIMELINE_STEP : "suit"
    BOOKING ||--o| REVIEW : "obtient"
    BOOKING }o--o| PROMO_CODE : "applique"

    CONVERSATION ||--o{ MESSAGE : "contient"

    QUOTE }o--o| CIRCUIT : "concerne"
    QUOTE }o--o| USER : "demandé par"
    QUOTE ||--o| BOOKING : "converti en"

    ROLE {
        string name "SUPER_ADMIN | MANAGER | GUIDE | CLIENT"
    }
    USER {
        string id PK
        string email "unique"
        string password "BCrypt"
        string phone
        bool enabled
        bool emailVerified
    }
    CIRCUIT {
        string id PK
        string title
        string slug "unique"
        decimal price
        int daysCount
        string difficulty
        string category
        bool published
        bool featured
    }
    DESTINATION {
        string id PK
        string name
        string slug "unique"
        string country
        string region
        bool published
    }
    DEPARTURE_DATE {
        string id PK
        date departureDate
        int maxParticipants
        int availableSpots
        string status "OPEN|FULL|WAITLIST|CLOSED"
        string season "HIGH|LOW|NORMAL"
    }
    BOOKING {
        string id PK
        string reference "CA-2026-XXXXX"
        string status "PENDING|CONFIRMED|IN_PROGRESS|COMPLETED|CANCELLED|EXPIRED"
        decimal totalPrice
        decimal depositAmount
        decimal remainingAmount
        datetime expiresAt
    }
    PARTICIPANT {
        string id PK
        string firstName
        string lastName
        string passportNumber
        date passportExpiry
        string emergencyContact
    }
    PAYMENT {
        string id PK
        decimal amount
        string currency "XAF"
        string type "DEPOSIT|BALANCE|REFUND"
        string status "PENDING|COMPLETED|FAILED"
        string method "MTN_MONEY|ORANGE_MONEY|VISA"
        string transactionId
        datetime paidAt
    }
    DOCUMENT {
        string id PK
        string type "CONTRACT|PROGRAMME|PACKING_LIST|RECEIPT"
        string fileName
        string filePath
        datetime generatedAt
    }
    TIMELINE_STEP {
        string id PK
        string title
        date stepDate
        string status "UPCOMING|CURRENT|COMPLETED"
        int orderIndex
    }
    REVIEW {
        string id PK
        int globalRating "1-5"
        int guideRating "1-5"
        string comment
        bool published
    }
    CONVERSATION {
        string id PK
        string subject
        string status "OPEN|CLOSED"
        datetime lastMessageAt
    }
    MESSAGE {
        string id PK
        string content
        datetime sentAt
        datetime readAt
    }
    QUOTE {
        string id PK
        string reference "DEV-2026-XXXXX"
        string status "PENDING|SENT|ACCEPTED|REFUSED|EXPIRED"
        decimal proposedPrice
        date validUntil
    }
    PROMO_CODE {
        string id PK
        string code "unique"
        string discountType "PERCENTAGE|FIXED"
        decimal discountValue
        int maxUsages
        bool active
    }
    ITINERARY_DAY {
        string id PK
        int dayNumber
        string title
        string accommodation
        string meals
    }
    BLOG_POST {
        string id PK
        string title
        string slug "unique"
        bool published
    }
    NOTIFICATION {
        string id PK
        string type
        string title
        bool read
    }
```

## Résumé des cardinalités

| Relation | Type | Note |
|---|---|---|
| USER → BOOKING | 1..N | Un client peut avoir plusieurs réservations |
| BOOKING → PARTICIPANT | 1..N | Une réservation pour N voyageurs |
| BOOKING → PAYMENT | 1..N | Acompte + solde = minimum 2 paiements |
| BOOKING → REVIEW | 1..1 | Un seul avis par réservation (OneToOne) |
| CIRCUIT → DEPARTURE_DATE | 1..N | Plusieurs dates de départ par circuit |
| DEPARTURE_DATE → BOOKING | 1..N | Plusieurs réservations par date de départ |
| DEPARTURE_DATE → USER (guide) | N..1 | Un guide par date de départ |
