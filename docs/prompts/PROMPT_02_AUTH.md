# PROMPT 02 — Module Auth & User
# Lire MASTER_CONTEXT.md EN ENTIER avant de commencer
# Le PROMPT_01 doit être complété et compilé avant ce prompt

---

## MISSION
Générer le module auth complet et le module user.
Se baser EXACTEMENT sur les entités de la section 6.1 et 6.2 de MASTER_CONTEXT.

## ÉTAPE 1 — Entités

Role.java (module/auth/entity/) :
Copier exactement la section 6.1 de MASTER_CONTEXT.

User.java (module/user/entity/) :
Copier exactement la section 6.2 de MASTER_CONTEXT.
Implémenter UserDetails de Spring Security.
getAuthorities() → retourner le rôle sous forme de GrantedAuthority.

## ÉTAPE 2 — Repositories

RoleRepository.java :
- findByName(RoleName name) → Optional<Role>

UserRepository.java :
- findByEmail(String email) → Optional<User>
- findByEmailVerificationToken(String token) → Optional<User>
- findByResetPasswordToken(String token) → Optional<User>
- existsByEmail(String email) → boolean
- findAllByRoleName(RoleName name, Pageable pageable) → Page<User>

## ÉTAPE 3 — DTOs

RegisterRequest.java :
- firstName, lastName, email, password, phone (tous @NotBlank)
- email : @Email
- password : @Size(min=8)

LoginRequest.java :
- email (@Email @NotBlank), password (@NotBlank)

AuthResponse.java :
- String accessToken, String refreshToken
- String tokenType = "Bearer"
- UserSummaryResponse user

RefreshTokenRequest.java :
- String refreshToken (@NotBlank)

ForgotPasswordRequest.java :
- String email (@Email @NotBlank)

ResetPasswordRequest.java :
- String token, String newPassword (@Size(min=8))

UserSummaryResponse.java :
- id, firstName, lastName, email, phone, profilePhoto, roleName

UserDetailResponse.java (extends UserSummaryResponse) :
- whatsapp, bio, languages, specialties
- enabled, emailVerified, createdAt

UpdateProfileRequest.java :
- firstName, lastName, phone, whatsapp, bio, profilePhoto

## ÉTAPE 4 — Service Auth

AuthService.java (interface) + AuthServiceImpl.java :

register(RegisterRequest) → AuthResponse :
- Vérifier email unique → BusinessException si doublon
- Encoder password (BCrypt)
- Assigner rôle CLIENT par défaut
- Générer emailVerificationToken
- Envoyer email de vérification (via NotificationService — créer interface vide)
- Générer et retourner tokens JWT

login(LoginRequest) → AuthResponse :
- Vérifier que le compte existe et n'est pas verrouillé
- Vérifier password
- En cas d'échec → incrémenter failedLoginAttempts
- Si failedLoginAttempts >= 5 → lockedUntil = now() + 15 minutes
- En cas de succès → reset failedLoginAttempts = 0
- Générer et retourner tokens JWT

refreshToken(RefreshTokenRequest) → AuthResponse :
- Valider le refresh token (JwtConfig)
- Générer nouveaux tokens
- Retourner AuthResponse

logout(String token) :
- Pour l'instant : log de l'action (blacklist token en Phase 2 si nécessaire)

forgotPassword(ForgotPasswordRequest) :
- Générer resetPasswordToken (UUID)
- resetPasswordTokenExpiry = now() + 1 heure
- Sauvegarder sur le User
- Envoyer email avec lien de réinitialisation

resetPassword(ResetPasswordRequest) :
- Vérifier token valide et non expiré
- Encoder et sauvegarder le nouveau password
- Effacer le token

verifyEmail(String token) :
- Trouver user par emailVerificationToken
- emailVerified = true
- Effacer le token

## ÉTAPE 5 — Service User

UserService.java (interface) + UserServiceImpl.java :

getProfile(String userId) → UserDetailResponse
updateProfile(String userId, UpdateProfileRequest) → UserDetailResponse
changePassword(String userId, String oldPassword, String newPassword)
getAllUsers(Pageable pageable) → Page<UserDetailResponse>      [MANAGER+]
getUserById(String id) → UserDetailResponse                    [MANAGER+]
toggleUserEnabled(String id) → UserDetailResponse              [SUPER_ADMIN]
changeUserRole(String id, RoleName newRole)                    [SUPER_ADMIN]
getAllGuides(Pageable pageable) → Page<UserDetailResponse>      [MANAGER+]

## ÉTAPE 6 — Controllers

AuthController.java (/api/v1/auth) :
- POST /register
- POST /login
- POST /refresh
- POST /logout (auth requis)
- POST /forgot-password
- POST /reset-password
- GET  /verify-email/{token}

UserController.java (/api/v1) :
- GET  /profile               (CLIENT+, son propre profil)
- PUT  /profile               (CLIENT+)
- PUT  /profile/password      (CLIENT+)
- GET  /admin/users           (MANAGER+)
- GET  /admin/users/{id}      (MANAGER+)
- PUT  /admin/users/{id}/role (SUPER_ADMIN)
- PUT  /admin/users/{id}/toggle (SUPER_ADMIN)
- GET  /admin/guides          (MANAGER+)

## VALIDATION
[ ] POST /api/v1/auth/register → crée un utilisateur
[ ] POST /api/v1/auth/login → retourne access + refresh token
[ ] POST /api/v1/auth/refresh → retourne nouveaux tokens
[ ] Compte verrouillé après 5 tentatives
[ ] Tous les endpoints testables dans Swagger
