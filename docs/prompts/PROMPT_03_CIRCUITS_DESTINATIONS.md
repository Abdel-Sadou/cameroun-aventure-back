# PROMPT 03 — Modules Circuit, Destination, DepartureDate
# Lire MASTER_CONTEXT.md EN ENTIER avant de commencer
# PROMPT_01 et PROMPT_02 doivent être complétés avant

---

## MISSION
Générer les modules circuit, destination et departure_date complets.
Entités : sections 6.3, 6.4, 6.5 de MASTER_CONTEXT.

## ÉTAPE 1 — Entités

Destination.java (module/destination/entity/) :
Section 6.4 de MASTER_CONTEXT — copier exactement.

Circuit.java (module/circuit/entity/) :
Section 6.3 de MASTER_CONTEXT — copier exactement.

ItineraryDay.java (module/circuit/entity/) :
Section 6.4 de MASTER_CONTEXT — copier exactement.

DepartureDate.java (module/departure/entity/) :
Section 6.5 de MASTER_CONTEXT — copier exactement.

## ÉTAPE 2 — Repositories

DestinationRepository.java :
- findBySlug(String slug) → Optional<Destination>
- findAllByPublishedTrueAndDeletedFalse(Pageable) → Page<Destination>

CircuitRepository.java :
- findBySlug(String slug) → Optional<Circuit>
- Méthode de recherche avec @Query JPQL supportant les filtres :
  category, difficulty, region, destination, minPrice, maxPrice,
  minDays, maxDays, published=true, deleted=false
- findAllByFeaturedTrueAndPublishedTrue() → List<Circuit>
- findAllByDestinationId(String destId, Pageable) → Page<Circuit>

ItineraryDayRepository.java :
- findAllByCircuitIdOrderByDayNumberAsc(String circuitId) → List<ItineraryDay>
- deleteAllByCircuitId(String circuitId)

DepartureDateRepository.java :
- findByCircuitIdAndDeletedFalseOrderByDepartureDateAsc(String) → List<DepartureDate>
- findAvailableByCircuitId(String circuitId, LocalDate from) → List<DepartureDate>
- Vérification guide déjà assigné (règle G1) :
  existsByGuideIdAndDepartureDateAndDeletedFalse(String, LocalDate) → boolean

## ÉTAPE 3 — DTOs

DESTINATION :
DestinationCreateRequest : name, country, region, description, coverImage,
  images, latitude, longitude, practicalInfo, bestTimeToVisit, published
DestinationResponse : tous les champs + circuitsCount (calculé)
DestinationSummaryResponse : id, name, slug, country, region, coverImage, circuitsCount

CIRCUIT :
CircuitCreateRequest : title, description, shortDescription, price, difficulty,
  daysCount, nightsCount, minAge, maxAge, minParticipants, maxParticipants,
  category, tags, coverImage, images, includes, excludes, region, country,
  latitude, longitude, destinationId, featured, published, itinerary
CircuitUpdateRequest : mêmes champs (tous optionnels)
CircuitResponse : tous les champs + itinerary, averageRating, reviewCount
CircuitSummaryResponse : id, title, slug, price, difficulty, daysCount,
  nightsCount, category, coverImage, region, featured, averageRating, reviewCount
CircuitSearchRequest : category, difficulty, region, destinationId,
  minPrice, maxPrice, minDays, maxDays, search (texte libre)

ITINERARY :
ItineraryDayRequest : dayNumber, title, description, accommodation, meals, activities
ItineraryDayResponse : tous les champs

DEPARTURE DATE :
DepartureDateCreateRequest : departureDate, returnDate, registrationDeadline,
  minParticipants, maxParticipants, priceOverride, season, circuitId
DepartureDateResponse : tous les champs + availableSpots calculé
AssignGuideRequest : guideId (@NotBlank)

## ÉTAPE 4 — Services

DestinationService + DestinationServiceImpl :
- getAll(Pageable) → Page<DestinationSummaryResponse>
- getBySlug(String) → DestinationResponse
- create(DestinationCreateRequest) → DestinationResponse    [MANAGER+]
- update(String id, DestinationCreateRequest) → DestinationResponse [MANAGER+]
- delete(String id)                                         [MANAGER+]

CircuitService + CircuitServiceImpl :
- search(CircuitSearchRequest, Pageable) → Page<CircuitSummaryResponse>
- getBySlug(String) → CircuitResponse (incrémenter viewCount)
- getFeatured() → List<CircuitSummaryResponse>
- create(CircuitCreateRequest) → CircuitResponse            [MANAGER+]
- update(String id, CircuitUpdateRequest) → CircuitResponse [MANAGER+]
- delete(String id)                                         [MANAGER+]
- generateSlug(String title) → utiliser SlugUtil

DepartureDateService + DepartureDateServiceImpl :
- getByCircuit(String circuitId) → List<DepartureDateResponse>
- getAvailable(String circuitId) → List<DepartureDateResponse>
- create(DepartureDateCreateRequest) → DepartureDateResponse [MANAGER+]
- update(String id, DepartureDateCreateRequest)              [MANAGER+]
- assignGuide(String departureDateId, AssignGuideRequest)    [MANAGER+]
  → RÈGLE G1 : vérifier que le guide n'est pas déjà assigné ce jour-là
  → BusinessException si conflit
- updateStatus(String id, DepartureDateStatus)               [MANAGER+]

## ÉTAPE 5 — Controllers

DestinationController (/api/v1/destinations) :
- GET  /                → getAll (public)
- GET  /{slug}          → getBySlug (public)
- POST /admin/destinations        (MANAGER+)
- PUT  /admin/destinations/{id}   (MANAGER+)
- DELETE /admin/destinations/{id} (MANAGER+)

CircuitController (/api/v1/circuits) :
- GET  /                → search avec filtres (public)
- GET  /featured        → getFeatured (public)
- GET  /{slug}          → getBySlug (public)
- POST /admin/circuits           (MANAGER+)
- PUT  /admin/circuits/{id}      (MANAGER+)
- DELETE /admin/circuits/{id}    (MANAGER+)

DepartureDateController :
- GET  /api/v1/circuits/{circuitId}/departures     (public)
- POST /api/v1/admin/departures                    (MANAGER+)
- PUT  /api/v1/admin/departures/{id}               (MANAGER+)
- PUT  /api/v1/admin/departures/{id}/guide         (MANAGER+)
- PUT  /api/v1/admin/departures/{id}/status        (MANAGER+)

## VALIDATION
[ ] GET /api/v1/circuits avec filtres fonctionne
[ ] GET /api/v1/circuits/{slug} incrémente viewCount
[ ] Assignation guide vérifie la règle G1
[ ] Slug généré automatiquement depuis le titre
[ ] Tous les endpoints testables dans Swagger
