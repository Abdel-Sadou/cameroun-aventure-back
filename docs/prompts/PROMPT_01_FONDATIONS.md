# PROMPT 01 — Fondations
# Lire MASTER_CONTEXT.md EN ENTIER avant de commencer

---

## MISSION
Mettre en place la structure de base du projet Spring Boot.
Ne générer AUCUN module métier — uniquement les fondations.

## ÉTAPE 1 — gradle
Générer le build.gradle complet avec TOUTES les dépendances
listées dans la section 12 de MASTER_CONTEXT.md.
Java 21, Spring Boot 3.x, groupe : com.camerounaventure

## ÉTAPE 2 — application.properties
Générer les 3 fichiers de config (section 13 MASTER_CONTEXT) :
- application.properties (commun)
- application-dev.properties (dev local)
- application-prod.properties (production, valeurs vides)

## ÉTAPE 3 — BaseEntity
Fichier : shared/entity/BaseEntity.java
Copier EXACTEMENT le code de la section 4 de MASTER_CONTEXT.
Activer @EnableJpaAuditing dans la classe principale.

## ÉTAPE 4 — Shared classes
Générer dans shared/ :

ApiResponse.java :
- Champs : boolean success, String message, T data, LocalDateTime timestamp
- Méthodes statiques : success(data), success(message, data), error(message)

PageResponse.java :
- Champs : List<T> content, int page, int size, long totalElements, int totalPages, boolean last
- Méthode statique : of(Page<T> page)

BusinessException.java :
- extends RuntimeException
- Champs : String code, int httpStatus
- Constructeurs appropriés

ResourceNotFoundException.java :
- extends BusinessException
- Message standard : "Ressource introuvable : {resource} avec id {id}"

GlobalExceptionHandler.java (@RestControllerAdvice) :
- Gérer BusinessException → status approprié
- Gérer ResourceNotFoundException → 404
- Gérer MethodArgumentNotValidException → 400 avec liste des erreurs
- Gérer AccessDeniedException → 403
- Gérer Exception générique → 500

SlugUtil.java :
- Méthode : static String generate(String text)
- Convertir en minuscules, remplacer espaces/accents par tirets

ReferenceGenerator.java :
- Méthode : static String booking(int sequence) → "CA-2026-00001"
- Méthode : static String quote(int sequence)   → "DEV-2026-00001"

## ÉTAPE 5 — Tous les Enums
Créer un fichier par enum dans shared/enums/ :
Copier EXACTEMENT les valeurs de la section 5 de MASTER_CONTEXT.
Enums à créer : RoleName, Difficulty, CircuitCategory, DepartureDateStatus,
Season, BookingStatus, BookingOption, RoomPreference, PaymentType,
PaymentStatus, PaymentMethod, DocumentType, TimelineStatus,
ConversationStatus, QuoteStatus, DiscountType, PartnerType, NotificationType

## ÉTAPE 6 — Security & JWT Config

SecurityConfig.java :
- BCryptPasswordEncoder bean
- SecurityFilterChain avec les règles de la section 11 MASTER_CONTEXT
- CORS configuré pour app.frontend.url
- Endpoints publics : /api/v1/auth/**, /api/v1/circuits (GET),
  /api/v1/destinations (GET), /api/v1/blog (GET), /api/v1/faq (GET),
  /api/v1/quotes (POST), /api/v1/ai/chat (POST), /api/v1/payments/webhook (POST)
- Tous les autres : authentifiés

JwtConfig.java :
- Lire secret depuis properties
- generateAccessToken(UserDetails) → expiry app.jwt.access-token-expiry
- generateRefreshToken(UserDetails) → expiry app.jwt.refresh-token-expiry
- validateToken(token), extractUsername(token)
- JwtAuthenticationFilter extends OncePerRequestFilter

SwaggerConfig.java :
- Titre : "Cameroun Aventure API"
- Version : "1.0"
- Bearer auth scheme

## ÉTAPE 7 — DataInitializer
Implements ApplicationRunner.
Au démarrage, si les rôles n'existent pas → créer les 4 rôles.
Si aucun SUPER_ADMIN n'existe → créer le compte admin
(voir section 14 de MASTER_CONTEXT).

## ÉTAPE 8 — CameroupAventureApplication.java
Classe principale avec @SpringBootApplication + @EnableJpaAuditing.

## VALIDATION
Après génération :
[ ] Le projet compile sans erreur (mvn compile)
[ ] Swagger accessible sur /swagger-ui/index.html
[ ] DataInitializer crée les rôles et l'admin au démarrage
