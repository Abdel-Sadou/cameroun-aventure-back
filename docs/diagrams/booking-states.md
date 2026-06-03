# États d'une réservation — Cameroun Aventure

> Modifier ce fichier pour mettre à jour le diagramme.
> Rendu automatique dans IntelliJ (plugin Mermaid), GitHub et VS Code.

```mermaid
stateDiagram-v2
    direction TB

    [*] --> PENDING : nouvelle réservation

    PENDING --> CONFIRMED  : acompte 30% reçu (webhook CinetPay)
    PENDING --> EXPIRED    : délai 24h dépassé (@Scheduled)

    CONFIRMED --> IN_PROGRESS : date de départ atteinte
    CONFIRMED --> CANCELLED   : annulation (remboursement 100% si J-30)

    IN_PROGRESS --> COMPLETED  : date de retour atteinte
    IN_PROGRESS --> CANCELLED  : annulation exceptionnelle

    COMPLETED --> [*]
    EXPIRED   --> [*]
    CANCELLED --> [*]

    note right of PENDING
        Règles R1-R7 :
        - Vérif. places dispo (R1)
        - Verrouillage place (R2)
        - expiresAt = +24h (R3)
    end note

    note right of CONFIRMED
        Règles P1-P2 :
        - Solde dû à J-30
        - Docs générés à J-14
    end note

    note right of COMPLETED
        Avis déclenché auto à J+2
    end note
```

## Règles de transition

| De → Vers | Déclencheur | Règle |
|---|---|---|
| PENDING → CONFIRMED | Webhook paiement acompte reçu | R6, P1 |
| PENDING → EXPIRED | @Scheduled toutes les 5 min | R3, R4 |
| CONFIRMED → IN_PROGRESS | Date de départ = aujourd'hui | — |
| CONFIRMED → CANCELLED | Demande client ou admin | P3/P4/P5 |
| IN_PROGRESS → COMPLETED | Date de retour = aujourd'hui | — |
| IN_PROGRESS → CANCELLED | Admin uniquement | P5 |
