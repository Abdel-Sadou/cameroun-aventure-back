# PROMPT 06 — Modules Document (PDF) & Timeline
# Lire MASTER_CONTEXT.md EN ENTIER avant de commencer
# PROMPT_05 doit être complété avant

---

## MISSION
Générer la génération de documents PDF et le module timeline.
Utiliser iText pour la génération PDF.

## ÉTAPE 1 — Entités

Document.java : section 6.10 de MASTER_CONTEXT
TimelineStep.java : section 6.11 de MASTER_CONTEXT

## ÉTAPE 2 — Repositories

DocumentRepository.java :
- findAllByBookingId(String) → List<Document>
- findByBookingIdAndType(String, DocumentType) → Optional<Document>

TimelineStepRepository.java :
- findAllByBookingIdOrderByOrderIndexAsc(String) → List<TimelineStep>
- findAllByBookingIdAndStatus(String, TimelineStatus) → List<TimelineStep>

## ÉTAPE 3 — Service Document (PDF)

PdfGeneratorService.java (service utilitaire) :
Utiliser iText (com.itextpdf:itextpdf).
Couleurs Cameroun Aventure : vert #1B4332, amber #F4A261.

generateBookingConfirmation(Booking) → byte[] :
PDF contenant :
- En-tête : logo texte "Cameroun Aventure", date, référence booking
- Section "Détails de la réservation" : circuit, dates, participants, options
- Section "Récapitulatif financier" : total, acompte, solde restant
- Section "Participants" : tableau avec nom, passeport, nationalité
- Pied de page : contacts agence

generateProgramme(Booking) → byte[] :
PDF contenant :
- En-tête circuit + dates
- Itinéraire jour par jour (depuis Circuit.itinerary)
- Liste équipements recommandés (depuis circuit.category → liste adaptée)
- Contacts utiles et informations pratiques

generateReceipt(Payment) → byte[] :
PDF contenant :
- Reçu numéroté, date, montant, méthode de paiement
- Référence booking, circuit, client
- Montant en FCFA et en lettres
- Cachet "PAYÉ"

generatePackingList(Booking) → byte[] :
PDF avec liste d'équipement adaptée selon circuit.category et circuit.difficulty

DocumentService + DocumentServiceImpl :

generateAndSave(Booking, DocumentType) → Document :
1. Générer le PDF selon le type
2. Sauvegarder dans app.upload.path/documents/{bookingId}/
3. Créer et retourner l'entité Document

getBookingDocuments(String bookingId, String userId) → List<DocumentResponse>

downloadDocument(String documentId, String userId) → Resource :
- Vérifier ownership (ou MANAGER+)
- Incrémenter downloadCount
- Retourner le fichier

## ÉTAPE 4 — DTOs

DocumentResponse :
- id, type, fileName, fileSize, generatedAt, downloadCount

DocumentDownloadResponse :
- resource (Resource Spring)
- contentType, fileName

## ÉTAPE 5 — Service Timeline

TimelineService + TimelineServiceImpl :

getTimeline(String bookingId, String userId) → List<TimelineStepResponse> :
- Vérifier ownership (CLIENT) ou MANAGER+/GUIDE
- Retourner les étapes ordonnées par orderIndex

addStep(String bookingId, TimelineStepCreateRequest, String addedById) → TimelineStepResponse :
[GUIDE, MANAGER+]
- Vérifier que le booking est CONFIRMED ou IN_PROGRESS
- Calculer orderIndex (max actuel + 1)
- Créer TimelineStep avec addedBy = user courant
- Notifier le client (DOCUMENTS_READY ou notification custom)

updateStep(String stepId, TimelineStepUpdateRequest) → TimelineStepResponse [MANAGER+]

addPhotos(String stepId, List<String> photoUrls) → TimelineStepResponse [GUIDE, MANAGER+]

updateStepStatus(String stepId, TimelineStatus) [MANAGER+]

## ÉTAPE 6 — DTOs Timeline

TimelineStepCreateRequest :
- title, description (@NotBlank)
- stepDate (@NotNull)
- status (default UPCOMING)
- orderIndex (optionnel)

TimelineStepUpdateRequest : tous les champs optionnels

TimelineStepResponse :
- id, title, description, stepDate, status
- photos, orderIndex, addedBy (UserSummaryResponse)
- createdAt

## ÉTAPE 7 — Controllers

DocumentController (/api/v1) :
- GET  /bookings/{id}/documents        (CLIENT ownership ou MANAGER+)
- GET  /documents/{id}/download        (CLIENT ownership ou MANAGER+)
- POST /admin/bookings/{id}/documents/generate  (MANAGER+)
  → Paramètre : type (DocumentType)

TimelineController (/api/v1) :
- GET  /bookings/{id}/timeline          (CLIENT ownership ou MANAGER+/GUIDE)
- POST /admin/timeline/{bookingId}      (GUIDE, MANAGER+)
- PUT  /admin/timeline/steps/{stepId}   (MANAGER+)
- POST /admin/timeline/steps/{stepId}/photos (GUIDE, MANAGER+)
- PUT  /admin/timeline/steps/{stepId}/status (MANAGER+)

## VALIDATION
[ ] Génération PDF fonctionne pour chaque type de document
[ ] Fichiers sauvegardés dans le bon répertoire
[ ] Client peut télécharger ses documents
[ ] Guide peut ajouter des étapes et photos à la timeline
[ ] Timeline visible par client ET admin
