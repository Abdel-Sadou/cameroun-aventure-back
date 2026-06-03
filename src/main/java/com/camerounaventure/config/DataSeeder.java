package com.camerounaventure.config;

import com.camerounaventure.module.auth.entity.Role;
import com.camerounaventure.module.auth.repository.RoleRepository;
import com.camerounaventure.module.circuit.entity.Circuit;
import com.camerounaventure.module.circuit.entity.ItineraryDay;
import com.camerounaventure.module.circuit.repository.CircuitRepository;
import com.camerounaventure.module.departure.entity.DepartureDate;
import com.camerounaventure.module.departure.repository.DepartureDateRepository;
import com.camerounaventure.module.destination.entity.Destination;
import com.camerounaventure.module.destination.repository.DestinationRepository;
import com.camerounaventure.module.user.entity.User;
import com.camerounaventure.module.user.repository.UserRepository;
import com.camerounaventure.shared.enums.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements ApplicationRunner {

    private final CircuitRepository circuitRepository;
    private final DestinationRepository destinationRepository;
    private final DepartureDateRepository departureDateRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (circuitRepository.count() > 0) {
            log.info("DataSeeder: données déjà présentes, skip.");
            return;
        }
        log.info("DataSeeder: insertion du contenu initial...");
        seedDestinations();
        seedCircuits();
        seedDepartureDates();
        seedSampleGuide();
        log.info("DataSeeder: terminé avec succès.");
    }

    // =========================================================================
    // DESTINATIONS
    // =========================================================================

    private void seedDestinations() {
        Destination estCam = new Destination();
        estCam.setName("Est Cameroun");
        estCam.setSlug("est-cameroun");
        estCam.setCountry("Cameroun");
        estCam.setRegion("Est");
        estCam.setDescription("Région forestière abritant la réserve de biosphère du Dja " +
            "et le parc national de Lobéké. Terre des peuples Pygmées Baka, " +
            "l'un des derniers grands espaces naturels préservés d'Afrique centrale.");
        estCam.setPracticalInfo("Accès depuis Yaoundé (6-8h de route). " +
            "Vaccin fièvre jaune obligatoire. Prévoir répulsifs anti-moustiques.");
        estCam.setBestTimeToVisit("Novembre à Mars (saison sèche)");
        estCam.setCoverImage("assets/images/destination/d1-1.webp");
        estCam.setLatitude(3.2028);
        estCam.setLongitude(13.7925);
        estCam.setPublished(true);

        Destination nord = new Destination();
        nord.setName("Grand Nord");
        nord.setSlug("grand-nord");
        nord.setCountry("Cameroun");
        nord.setRegion("Nord - Extrême-Nord - Adamaoua");
        nord.setDescription("Du sultanat de Maroua aux falaises de Rhumsiki, " +
            "en passant par les parcs de Waza et Bouba Ndjida. " +
            "Le Cameroun sahélien dans toute sa diversité culturelle et faunique.");
        nord.setPracticalInfo("Accès par avion Yaoundé-Maroua ou route (12h). " +
            "Paludisme à risque élevé. Chaleur extrême de mars à juin.");
        nord.setBestTimeToVisit("Octobre à Février");
        nord.setCoverImage("assets/images/destination/d1-2.webp");
        nord.setLatitude(10.5904);
        nord.setLongitude(14.3164);
        nord.setPublished(true);

        Destination littoral = new Destination();
        littoral.setName("Littoral & Mont Cameroun");
        littoral.setSlug("littoral-mont-cameroun");
        littoral.setCountry("Cameroun");
        littoral.setRegion("Littoral - Sud-Ouest");
        littoral.setDescription("Du volcan actif du Mont Cameroun (4 095m) aux plages dorées de Kribi. " +
            "Trekking en haute altitude, chutes de la Lobé se jetant dans l'Atlantique, " +
            "mangroves et pêche traditionnelle.");
        littoral.setPracticalInfo("Accès depuis Douala (60km). Bonne infrastructure hôtelière à Kribi. " +
            "Équipement de trekking indispensable pour le Mont Cameroun.");
        littoral.setBestTimeToVisit("Novembre à Mars pour le trek. Toute l'année pour Kribi.");
        littoral.setCoverImage("assets/images/destination/d1-3.webp");
        littoral.setLatitude(4.2035);
        littoral.setLongitude(9.1917);
        littoral.setPublished(true);

        Destination ouest = new Destination();
        ouest.setName("Grand Ouest");
        ouest.setSlug("grand-ouest");
        ouest.setCountry("Cameroun");
        ouest.setRegion("Ouest - Nord-Ouest");
        ouest.setDescription("Pays Bamiléké et Bamoun, chefferies royales et traditions millénaires. " +
            "Les Grassfields offrent des paysages de collines verdoyantes, " +
            "des lacs de cratère et une richesse culturelle incomparable.");
        ouest.setPracticalInfo("Accès depuis Yaoundé (4h) ou Douala (3h). " +
            "Températures clémentes toute l'année. " +
            "Tenue correcte exigée dans les chefferies.");
        ouest.setBestTimeToVisit("Toute l'année (climat doux)");
        ouest.setCoverImage("assets/images/destination/d1-4.webp");
        ouest.setLatitude(5.4764);
        ouest.setLongitude(10.4176);
        ouest.setPublished(true);

        Destination sud = new Destination();
        sud.setName("Sud Cameroun");
        sud.setSlug("sud-cameroun");
        sud.setCountry("Cameroun");
        sud.setRegion("Sud - Centre - Littoral");
        sud.setDescription("Kribi et ses plages idylliques, le parc Campo Ma'an et ses forêts denses, " +
            "Dizangue et ses paysages lacustres, Yaoundé et sa richesse culturelle.");
        sud.setPracticalInfo("Accès depuis Yaoundé (3h pour Kribi). " +
            "Nombreuses options d'hébergement. " +
            "Parcs accessibles avec guide obligatoire.");
        sud.setBestTimeToVisit("Décembre à Avril");
        sud.setCoverImage("assets/images/destination/d1-5.webp");
        sud.setLatitude(2.9387);
        sud.setLongitude(9.9307);
        sud.setPublished(true);

        destinationRepository.saveAll(List.of(estCam, nord, littoral, ouest, sud));
        log.info("DataSeeder: 5 destinations créées.");
    }

    // =========================================================================
    // CIRCUITS
    // =========================================================================

    private void seedCircuits() {

        Destination estCam   = destinationRepository.findBySlug("est-cameroun").orElseThrow();
        Destination nord     = destinationRepository.findBySlug("grand-nord").orElseThrow();
        Destination littoral = destinationRepository.findBySlug("littoral-mont-cameroun").orElseThrow();
        Destination ouest    = destinationRepository.findBySlug("grand-ouest").orElseThrow();
        Destination sud      = destinationRepository.findBySlug("sud-cameroun").orElseThrow();

        List<Circuit> circuits = new ArrayList<>();

        // ── CIRCUIT 1 — MONT CAMEROUN ──────────────────────────────────────────
        Circuit c1 = new Circuit();
        c1.setTitle("Trekking au Mont Cameroun — Le Toit de l'Afrique de l'Ouest");
        c1.setSlug("trekking-mont-cameroun");
        c1.setShortDescription("Ascension du plus haut sommet d'Afrique de l'Ouest (4 095m), " +
            "volcan actif entre forêt tropicale, savane d'altitude et désert volcanique.");
        c1.setDescription("Le Mont Cameroun (4 095 m) est le plus haut sommet d'Afrique de l'Ouest " +
            "et le seul volcan actif du pays. Depuis la ville de Buea, notre trek vous emmène " +
            "à la conquête de ce géant endormi. Les guides certifiés de Cameroun Aventure " +
            "connaissent chaque sentier, chaque refuge, chaque secret de la montagne. " +
            "Ce trek est accessible aux randonneurs ayant une bonne condition physique.");
        c1.setPrice(new BigDecimal("180000"));
        c1.setDifficulty(Difficulty.HARD);
        c1.setDaysCount(4);
        c1.setNightsCount(3);
        c1.setMinAge(16);
        c1.setMaxAge(65);
        c1.setMinParticipants(2);
        c1.setMaxParticipants(8);
        c1.setCategory(CircuitCategory.TREKKING);
        c1.setTags(new ArrayList<>(List.of("trekking", "sommet", "volcan", "aventure", "sportif")));
        c1.setIncludes(new ArrayList<>(List.of(
            "Guide certifié de montagne",
            "Transport Yaoundé/Douala → Buea A/R",
            "Hébergement en refuges (3 nuits)",
            "Pension complète pendant le trek",
            "Droits d'accès au parc",
            "Certificat d'ascension")));
        c1.setExcludes(new ArrayList<>(List.of(
            "Équipement trekking personnel",
            "Assurance voyage",
            "Pourboires guides et porteurs")));
        c1.setRegion("Région du Sud-Ouest");
        c1.setCountry("Cameroun");
        c1.setLatitude(4.2035);
        c1.setLongitude(9.1661);
        c1.setDestination(littoral);
        c1.setCoverImage("assets/images/packages/p2-1.webp");
        c1.setImages(new ArrayList<>(List.of(
            "assets/images/packages/sl1.webp",
            "assets/images/packages/sl2.webp",
            "assets/images/packages/sl3.webp",
            "assets/images/packages/sl4.webp",
            "assets/images/packages/sl5.webp")));
        c1.setFeatured(true);
        c1.setPublished(true);

        ItineraryDay j1c1 = new ItineraryDay();
        j1c1.setCircuit(c1);
        j1c1.setDayNumber(1);
        j1c1.setTitle("Arrivée à Buea & Camp de Base (1 800 m)");
        j1c1.setDescription("Départ de Yaoundé ou Douala tôt le matin. Arrivée à Buea. " +
            "Briefing avec votre guide certifié, vérification du matériel. " +
            "Montée jusqu'au camp de base à 1 800 m.");
        j1c1.setAccommodation("Refuge camp de base (1 800m)");
        j1c1.setMeals("Déjeuner, Dîner");

        ItineraryDay j2c1 = new ItineraryDay();
        j2c1.setCircuit(c1);
        j2c1.setDayNumber(2);
        j2c1.setTitle("Ascension vers le Camp Mann (2 848 m)");
        j2c1.setDescription("Réveil à l'aube. Montée à travers la forêt montagnarde " +
            "vers la savane d'altitude. Environ 6h de marche. " +
            "Vue imprenable sur le Golfe de Guinée depuis le Camp Mann.");
        j2c1.setAccommodation("Refuge Mann (2 848m)");
        j2c1.setMeals("Petit-déjeuner, Déjeuner, Dîner");

        ItineraryDay j3c1 = new ItineraryDay();
        j3c1.setCircuit(c1);
        j3c1.setDayNumber(3);
        j3c1.setTitle("Sommet du Mont Cameroun (4 095 m)");
        j3c1.setDescription("Départ à 4h du matin pour atteindre le sommet au lever du soleil. " +
            "Terrain lunaire : lave noire, cratères, fumées volcaniques. " +
            "Par temps clair, vue sur l'île de Bioko.");
        j3c1.setAccommodation("Hut 2 (3 008m)");
        j3c1.setMeals("Petit-déjeuner, Déjeuner, Dîner");

        ItineraryDay j4c1 = new ItineraryDay();
        j4c1.setCircuit(c1);
        j4c1.setDayNumber(4);
        j4c1.setTitle("Descente Finale & Retour");
        j4c1.setDescription("Descente matinale jusqu'à Buea par un itinéraire différent. " +
            "Déjeuner en ville, remise du certificat d'ascension, " +
            "transfert retour vers Yaoundé ou Douala.");
        j4c1.setAccommodation("Retour");
        j4c1.setMeals("Petit-déjeuner, Déjeuner");

        c1.setItinerary(new ArrayList<>(List.of(j1c1, j2c1, j3c1, j4c1)));
        circuits.add(c1);

        // ── CIRCUIT 2 — SAFARI PARC DE WAZA ───────────────────────────────────
        Circuit c2 = new Circuit();
        c2.setTitle("Safari au Parc de Waza — Éléphants & Faune du Grand Nord");
        c2.setSlug("safari-parc-waza-grand-nord");
        c2.setShortDescription("Safari authentique dans le parc national de Waza, " +
            "l'un des plus riches d'Afrique de l'Ouest en faune sauvage.");
        c2.setDescription("Le parc de Waza est le joyau faunique du Grand Nord camerounais. " +
            "Éléphants, lions, guépards, girafes et hippopotames évoluent " +
            "dans une savane soudanienne spectaculaire. " +
            "Ce safari vous offre des sorties au lever du soleil, " +
            "le meilleur moment pour observer la faune à l'abreuvoir.");
        c2.setPrice(new BigDecimal("250000"));
        c2.setDifficulty(Difficulty.EASY);
        c2.setDaysCount(5);
        c2.setNightsCount(4);
        c2.setMinAge(8);
        c2.setMaxAge(75);
        c2.setMinParticipants(2);
        c2.setMaxParticipants(10);
        c2.setCategory(CircuitCategory.SAFARI);
        c2.setTags(new ArrayList<>(List.of("safari", "éléphants", "lions", "faune", "grand-nord")));
        c2.setIncludes(new ArrayList<>(List.of(
            "Transport en 4x4 tout le circuit",
            "Guide safari expert",
            "Hébergement en camp/lodge (4 nuits)",
            "Pension complète",
            "Droits d'entrée parc national",
            "Sorties safari au lever du soleil")));
        c2.setExcludes(new ArrayList<>(List.of(
            "Vol vers Maroua",
            "Assurance voyage",
            "Dépenses personnelles")));
        c2.setRegion("Région de l'Extrême-Nord");
        c2.setCountry("Cameroun");
        c2.setLatitude(11.3501);
        c2.setLongitude(14.4176);
        c2.setDestination(nord);
        c2.setCoverImage("assets/images/packages/p2-3.webp");
        c2.setImages(new ArrayList<>(List.of("assets/images/packages/p1-2.webp")));
        c2.setFeatured(true);
        c2.setPublished(true);
        circuits.add(c2);

        // ── CIRCUIT 3 — KRIBI & CHUTES DE LA LOBÉ ─────────────────────────────
        Circuit c3 = new Circuit();
        c3.setTitle("Kribi & Chutes de la Lobé — La Cascade qui se jette dans l'Océan");
        c3.setSlug("kribi-chutes-lobe-ocean");
        c3.setShortDescription("Plages de sable fin, chutes de la Lobé uniques au monde, " +
            "rencontre avec les pêcheurs Pygmées Bagyeli.");
        c3.setDescription("Kribi est la destination balnéaire la plus prisée du Cameroun. " +
            "Ses plages de sable blanc s'étendent au bord de l'Atlantique. " +
            "La grande curiosité : les chutes de la Lobé, uniques au monde, " +
            "une rivière qui se jette directement dans l'océan en cascade. " +
            "Aux alentours vivent les Pygmées Bagyeli, pêcheurs et chasseurs.");
        c3.setPrice(new BigDecimal("120000"));
        c3.setDifficulty(Difficulty.EASY);
        c3.setDaysCount(4);
        c3.setNightsCount(3);
        c3.setMinAge(3);
        c3.setMaxAge(80);
        c3.setMinParticipants(2);
        c3.setMaxParticipants(12);
        c3.setCategory(CircuitCategory.BEACH);
        c3.setTags(new ArrayList<>(List.of("plage", "balnéaire", "chutes", "famille", "détente", "pygmées")));
        c3.setIncludes(new ArrayList<>(List.of(
            "Transport Yaoundé → Kribi A/R",
            "Hébergement en bungalows bord de mer (3 nuits)",
            "Petit-déjeuner chaque matin",
            "Visite guidée chutes de la Lobé",
            "Pirogue sur la Lobé",
            "Rencontre communauté Bagyeli")));
        c3.setExcludes(new ArrayList<>(List.of(
            "Déjeuners et dîners",
            "Activités nautiques optionnelles",
            "Assurance voyage")));
        c3.setRegion("Région du Sud");
        c3.setCountry("Cameroun");
        c3.setLatitude(2.9387);
        c3.setLongitude(9.9307);
        c3.setDestination(sud);
        c3.setCoverImage("assets/images/packages/p2-2.webp");
        c3.setImages(new ArrayList<>(List.of("assets/images/packages/p1-3.webp")));
        c3.setFeatured(true);
        c3.setPublished(true);
        circuits.add(c3);

        // ── CIRCUIT 4 — FORÊT DU DJA ──────────────────────────────────────────
        Circuit c4 = new Circuit();
        c4.setTitle("Forêt du Dja & Peuples Baka — Immersion en Forêt Équatoriale");
        c4.setSlug("foret-dja-peuples-baka");
        c4.setShortDescription("Plongez au cœur de la réserve UNESCO du Dja, " +
            "l'une des plus grandes forêts préservées d'Afrique centrale, " +
            "à la rencontre des Pygmées Baka.");
        c4.setDescription("La réserve de biosphère du Dja est classée patrimoine mondial de l'UNESCO. " +
            "Ce circuit vous emmène au cœur de cette forêt primaire pour une rencontre " +
            "authentique avec les Pygmées Baka, peuple chasseur-cueilleur " +
            "dont le mode de vie millénaire est intimement lié à la forêt équatoriale. " +
            "Découverte de leurs techniques de survie, leur musique et leur médecine traditionnelle.");
        c4.setPrice(new BigDecimal("200000"));
        c4.setDifficulty(Difficulty.MODERATE);
        c4.setDaysCount(6);
        c4.setNightsCount(5);
        c4.setMinAge(12);
        c4.setMaxAge(70);
        c4.setMinParticipants(2);
        c4.setMaxParticipants(6);
        c4.setCategory(CircuitCategory.ECOTOURISM);
        c4.setTags(new ArrayList<>(List.of("pygmées", "forêt", "UNESCO", "baka", "nature", "ethnologie")));
        c4.setIncludes(new ArrayList<>(List.of(
            "Transport Yaoundé → Dja A/R",
            "Guide local Baka",
            "Hébergement en écolodge (5 nuits)",
            "Pension complète",
            "Permis réserve",
            "Activités culturelles Pygmées")));
        c4.setExcludes(new ArrayList<>(List.of(
            "Vaccin fièvre jaune (obligatoire)",
            "Assurance maladie/rapatriement",
            "Dépenses personnelles")));
        c4.setRegion("Région de l'Est");
        c4.setCountry("Cameroun");
        c4.setLatitude(3.2028);
        c4.setLongitude(13.3167);
        c4.setDestination(estCam);
        c4.setCoverImage("assets/images/packages/p1-4.webp");
        c4.setImages(new ArrayList<>(List.of("assets/images/packages/p1-4.webp")));
        c4.setFeatured(false);
        c4.setPublished(true);
        circuits.add(c4);

        // ── CIRCUIT 5 — GRAND NORD & MONTS MANDARA ────────────────────────────
        Circuit c5 = new Circuit();
        c5.setTitle("Grand Nord & Monts Mandara — Cultures Fulani et Paysages Lunaires");
        c5.setSlug("grand-nord-monts-mandara");
        c5.setShortDescription("Des sultanats arabesques de Maroua aux falaises de Rhumsiki, " +
            "immersion dans les civilisations du Sahel camerounais.");
        c5.setDescription("Ce circuit vous plonge dans la richesse culturelle du Grand Nord. " +
            "Maroua, capitale des artisans, avec ses marchés colorés. " +
            "Mokolo et les montagnes Mandara. Rhumsiki, village perché " +
            "avec ses rochers sculptés par des éruptions volcaniques. " +
            "Rencontre avec les forgerons Kapsiki, gardiens de traditions séculaires.");
        c5.setPrice(new BigDecimal("350000"));
        c5.setDifficulty(Difficulty.EASY);
        c5.setDaysCount(7);
        c5.setNightsCount(6);
        c5.setMinAge(8);
        c5.setMaxAge(75);
        c5.setMinParticipants(2);
        c5.setMaxParticipants(10);
        c5.setCategory(CircuitCategory.CULTURAL);
        c5.setTags(new ArrayList<>(List.of("culture", "sultanat", "fulani", "mandara", "rhumsiki", "artisanat")));
        c5.setIncludes(new ArrayList<>(List.of(
            "Transport en 4x4",
            "Guide culturel local",
            "Hébergement (6 nuits)",
            "Demi-pension",
            "Visites guidées des sites")));
        c5.setExcludes(new ArrayList<>(List.of(
            "Vol Yaoundé-Maroua (recommandé)",
            "Assurance voyage",
            "Achats personnels")));
        c5.setRegion("Grand Nord — Extrême-Nord");
        c5.setCountry("Cameroun");
        c5.setLatitude(10.5904);
        c5.setLongitude(14.3164);
        c5.setDestination(nord);
        c5.setCoverImage("assets/images/packages/p1-5.webp");
        c5.setImages(new ArrayList<>(List.of("assets/images/packages/p1-5.webp")));
        c5.setFeatured(false);
        c5.setPublished(true);
        circuits.add(c5);

        // ── CIRCUIT 6 — PAYS BAMILÉKÉ & FOUMBAN ───────────────────────────────
        Circuit c6 = new Circuit();
        c6.setTitle("Pays Bamiléké & Foumban — Royaumes, Artisanat & Traditions");
        c6.setSlug("pays-bamileke-foumban-royaumes");
        c6.setShortDescription("Bafoussam, Baham, Foumban : les royaumes Bamiléké et Bamoun " +
            "et leurs palais royaux aux richesses artistiques millénaires.");
        c6.setDescription("Le Grand Ouest camerounais est le berceau des peuples Bamiléké et Bamoun " +
            "dont les chefferies royales constituent un patrimoine exceptionnel. " +
            "À Foumban, le palais du Sultan des Bamoun abrite un musée unique en Afrique. " +
            "À Baham et Bafou, les statues royales et les cases sacrées témoignent " +
            "d'une civilisation artistique d'une rare sophistication.");
        c6.setPrice(new BigDecimal("95000"));
        c6.setDifficulty(Difficulty.EASY);
        c6.setDaysCount(4);
        c6.setNightsCount(3);
        c6.setMinAge(5);
        c6.setMaxAge(80);
        c6.setMinParticipants(2);
        c6.setMaxParticipants(10);
        c6.setCategory(CircuitCategory.CULTURAL);
        c6.setTags(new ArrayList<>(List.of("chefferies", "bamiléké", "bamoun", "foumban", "art", "famille")));
        c6.setIncludes(new ArrayList<>(List.of(
            "Transport depuis Bafoussam",
            "Guide culturel",
            "Hébergement (3 nuits)",
            "Visites des chefferies et palais",
            "Petit-déjeuner")));
        c6.setExcludes(new ArrayList<>(List.of(
            "Transport Yaoundé-Bafoussam",
            "Déjeuners et dîners",
            "Droits photo dans les chefferies")));
        c6.setRegion("Région de l'Ouest");
        c6.setCountry("Cameroun");
        c6.setLatitude(5.4764);
        c6.setLongitude(10.4176);
        c6.setDestination(ouest);
        c6.setCoverImage("assets/images/packages/p2-4.webp");
        c6.setImages(new ArrayList<>(List.of("assets/images/packages/p1-6.webp")));
        c6.setFeatured(true);
        c6.setPublished(true);
        circuits.add(c6);

        // ── CIRCUIT 7 — DOUALA & LIMBE ────────────────────────────────────────
        Circuit c7 = new Circuit();
        c7.setTitle("Douala & Limbe — Côte Atlantique & Plages Volcaniques");
        c7.setSlug("douala-limbe-cote-atlantique");
        c7.setShortDescription("De l'effervescence économique de Douala aux plages de sable noir " +
            "de Limbe, au pied du Mont Cameroun.");
        c7.setDescription("Ce circuit combine deux visages du Cameroun côtier. " +
            "Douala, capitale économique et ville de tous les contrastes, " +
            "avec ses marchés animés, sa gastronomie et sa vie nocturne. " +
            "Puis Limbe, station balnéaire aux plages de sable volcanique noir " +
            "face à l'Atlantique, avec sa réserve de faune et son jardin botanique.");
        c7.setPrice(new BigDecimal("75000"));
        c7.setDifficulty(Difficulty.EASY);
        c7.setDaysCount(3);
        c7.setNightsCount(2);
        c7.setMinAge(5);
        c7.setMaxAge(80);
        c7.setMinParticipants(2);
        c7.setMaxParticipants(12);
        c7.setCategory(CircuitCategory.CULTURAL);
        c7.setTags(new ArrayList<>(List.of("douala", "limbe", "plage", "volcanique", "gastronomie", "famille")));
        c7.setIncludes(new ArrayList<>(List.of(
            "Transport Yaoundé → Douala → Limbe A/R",
            "Hébergement (2 nuits)",
            "Guide local",
            "Visite réserve de faune de Limbe",
            "Petit-déjeuner")));
        c7.setExcludes(new ArrayList<>(List.of(
            "Déjeuners et dîners",
            "Entrée jardin botanique",
            "Dépenses personnelles")));
        c7.setRegion("Région du Littoral - Sud-Ouest");
        c7.setCountry("Cameroun");
        c7.setLatitude(4.0162);
        c7.setLongitude(9.2002);
        c7.setDestination(littoral);
        c7.setCoverImage("assets/images/packages/p1-7.webp");
        c7.setImages(new ArrayList<>(List.of("assets/images/packages/p1-7.webp")));
        c7.setFeatured(false);
        c7.setPublished(true);
        circuits.add(c7);

        // ── CIRCUIT 8 — NGAOUNDÉRÉ & HAUTS PLATEAUX ───────────────────────────
        Circuit c8 = new Circuit();
        c8.setTitle("Ngaoundéré & Hauts Plateaux — Train Mythique & Savanes de l'Adamaoua");
        c8.setSlug("ngaoundere-hauts-plateaux-adamaoua");
        c8.setShortDescription("Le train Yaoundé-Ngaoundéré, porte d'entrée vers les hauts plateaux " +
            "de l'Adamaoua et la ville sultanat de Ngaoundéré.");
        c8.setDescription("Ce circuit commence par une expérience unique : le train de nuit " +
            "Yaoundé-Ngaoundéré, un voyage mythique à travers la forêt et la savane. " +
            "À Ngaoundéré, découvrez le lamidat, palais du sultan, " +
            "et les paysages ondulants des hauts plateaux de l'Adamaoua " +
            "avec leurs élevages de zébus et leurs villages peuls traditionnels.");
        c8.setPrice(new BigDecimal("130000"));
        c8.setDifficulty(Difficulty.EASY);
        c8.setDaysCount(5);
        c8.setNightsCount(4);
        c8.setMinAge(5);
        c8.setMaxAge(80);
        c8.setMinParticipants(2);
        c8.setMaxParticipants(8);
        c8.setCategory(CircuitCategory.CULTURAL);
        c8.setTags(new ArrayList<>(List.of("train", "ngaoundéré", "adamaoua", "sultan", "peul", "savane")));
        c8.setIncludes(new ArrayList<>(List.of(
            "Billet train Yaoundé → Ngaoundéré A/R",
            "Hébergement (4 nuits)",
            "Guide culturel local",
            "Visite lamidat",
            "Demi-pension")));
        c8.setExcludes(new ArrayList<>(List.of(
            "Supplément couchette train",
            "Assurance voyage",
            "Dépenses personnelles")));
        c8.setRegion("Région de l'Adamaoua");
        c8.setCountry("Cameroun");
        c8.setLatitude(7.3231);
        c8.setLongitude(13.5839);
        c8.setDestination(nord);
        c8.setCoverImage("assets/images/packages/p1-8.webp");
        c8.setImages(new ArrayList<>(List.of("assets/images/packages/p1-8.webp")));
        c8.setFeatured(false);
        c8.setPublished(true);
        circuits.add(c8);

        // ── CIRCUIT 9 — YAOUNDÉ CULTUREL ──────────────────────────────────────
        Circuit c9 = new Circuit();
        c9.setTitle("Yaoundé Culturel — Musées, Marchés & Gastronomie Camerounaise");
        c9.setSlug("yaounde-culturel-musees-gastronomie");
        c9.setShortDescription("Découvrez la capitale politique du Cameroun : " +
            "ses musées, ses marchés colorés et sa gastronomie exceptionnelle.");
        c9.setDescription("Yaoundé, la ville aux sept collines, est souvent méconnue des touristes. " +
            "Ce circuit vous fait découvrir le vrai visage de la capitale : " +
            "le Musée National, le marché central, les ambassades et les institutions, " +
            "mais aussi les maquis et restaurants où déguster " +
            "le ndolé, le poulet DG et les brochettes de la capitale.");
        c9.setPrice(new BigDecimal("45000"));
        c9.setDifficulty(Difficulty.EASY);
        c9.setDaysCount(2);
        c9.setNightsCount(1);
        c9.setMinAge(5);
        c9.setMaxAge(80);
        c9.setMinParticipants(2);
        c9.setMaxParticipants(15);
        c9.setCategory(CircuitCategory.CULTURAL);
        c9.setTags(new ArrayList<>(List.of("yaoundé", "musée", "gastronomie", "marchés", "capitale", "famille")));
        c9.setIncludes(new ArrayList<>(List.of(
            "Guide culturel urbain",
            "Hébergement (1 nuit)",
            "Déjeuner gastronomique",
            "Entrée Musée National",
            "Transport urbain")));
        c9.setExcludes(new ArrayList<>(List.of(
            "Transport vers Yaoundé",
            "Autres repas",
            "Achats souvenirs")));
        c9.setRegion("Région du Centre");
        c9.setCountry("Cameroun");
        c9.setLatitude(3.8480);
        c9.setLongitude(11.5021);
        c9.setDestination(sud);
        c9.setCoverImage("assets/images/packages/p1-9.webp");
        c9.setImages(new ArrayList<>(List.of("assets/images/packages/p1-9.webp")));
        c9.setFeatured(false);
        c9.setPublished(true);
        circuits.add(c9);

        circuitRepository.saveAll(circuits);
        log.info("DataSeeder: {} circuits créés.", circuits.size());
    }

    // =========================================================================
    // DATES DE DÉPART
    // =========================================================================

    private void seedDepartureDates() {
        List<Circuit> allCircuits = circuitRepository.findAll().stream()
            .filter(c -> c.isPublished() && !c.isDeleted())
            .toList();

        LocalDate base = LocalDate.now().plusMonths(1).withDayOfMonth(1);

        allCircuits.forEach(circuit -> {
            for (int i = 0; i < 3; i++) {
                LocalDate departure = base.plusMonths(i * 2);
                int month = departure.getMonthValue();

                DepartureDate dd = new DepartureDate();
                dd.setCircuit(circuit);
                dd.setDepartureDate(departure);
                dd.setReturnDate(departure.plusDays(circuit.getDaysCount() - 1));
                dd.setRegistrationDeadline(departure.minusDays(15));
                dd.setMinParticipants(circuit.getMinParticipants());
                dd.setMaxParticipants(circuit.getMaxParticipants());
                dd.setAvailableSpots(circuit.getMaxParticipants());
                dd.setStatus(DepartureDateStatus.OPEN);
                dd.setSeason(month >= 11 || month <= 3 ? Season.HIGH : Season.NORMAL);
                departureDateRepository.save(dd);
            }
        });
        log.info("DataSeeder: dates de départ créées.");
    }

    // =========================================================================
    // GUIDE DE DÉMONSTRATION
    // =========================================================================

    private void seedSampleGuide() {
        Role guideRole = roleRepository.findByName(RoleName.GUIDE).orElseThrow();

        if (!userRepository.existsByRoleName(RoleName.GUIDE)) {
            User guide = new User();
            guide.setFirstName("Victor");
            guide.setLastName("Ndongo");
            guide.setEmail("guide@camerounaventure.com");
            guide.setPassword(passwordEncoder.encode("Guide@2026"));
            guide.setPhone("+237 6 70 00 00 00");
            guide.setBio("Guide certifié, 10 ans d'expérience. " +
                "Spécialiste trekking Mont Cameroun et forêts de l'Est.");
            guide.setLanguages("fr,en");
            guide.setSpecialties("Trekking, Safari, Écotourisme");
            guide.setRole(guideRole);
            guide.setEnabled(true);
            guide.setEmailVerified(true);
            userRepository.save(guide);
            log.info("DataSeeder: guide de démonstration créé.");
        }
    }
}
