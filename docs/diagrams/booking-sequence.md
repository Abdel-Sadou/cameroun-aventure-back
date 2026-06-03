# Séquence Réservation + Paiement — Cameroun Aventure

> Modifier ce fichier pour mettre à jour le diagramme.

```mermaid
sequenceDiagram
    autonumber
    actor C as Client (Angular)
    participant API as Spring Boot
    participant DB as PostgreSQL
    participant CP as CinetPay
    participant ML as Spring Mail

    rect rgb(240, 248, 255)
        Note over C,DB: Phase 1 — Création de la réservation
        C->>API: POST /api/v1/bookings
        API->>DB: Vérifier availableSpots >= participants
        DB-->>API: OK disponible
        API->>DB: INSERT BOOKING (status=PENDING, expiresAt=+24h)
        API->>DB: availableSpots--
        API-->>C: bookingReference + expiresAt
    end

    rect rgb(255, 248, 230)
        Note over C,CP: Phase 2 — Initiation du paiement
        C->>API: POST /api/v1/payments/initiate (DEPOSIT)
        API->>CP: Créer paiement (montant 30%, bookingId)
        CP-->>API: paymentToken + paymentUrl
        API->>DB: INSERT PAYMENT (status=PENDING)
        API-->>C: lien de paiement CinetPay
        C->>CP: Paiement MTN/Orange Money (hors app)
    end

    rect rgb(240, 255, 245)
        Note over CP,ML: Phase 3 — Confirmation asynchrone (Webhook)
        CP->>API: POST /api/v1/payments/webhook (async)
        Note right of API: Vérifier signature SHA256
        API->>DB: PAYMENT status=COMPLETED
        API->>DB: BOOKING status=CONFIRMED
        API->>ML: Envoyer email confirmation + reçu PDF
        ML-->>C: Email reçu
    end
```

## Points clés à retenir

- Le **webhook est asynchrone** — le client ne doit pas attendre la réponse
- La **signature CinetPay** doit être vérifiée avant tout traitement (sécurité)
- Si paiement non reçu avant `expiresAt` → `@Scheduled` passe BOOKING en EXPIRED
- La génération du **reçu PDF** se fait dans le même handler que la confirmation
