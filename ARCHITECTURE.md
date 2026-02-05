# Architecture Technique - CampusMaster

## 📐 Vue d'ensemble de l'architecture

CampusMaster suit les principes de **Clean Architecture** (Architecture Hexagonale) pour garantir :
- **Indépendance des frameworks** : Le code métier n'est pas couplé à Spring
- **Testabilité** : Chaque couche peut être testée indépendamment
- **Indépendance de la base de données** : Possibilité de changer de SGBD facilement
- **Indépendance de l'UI** : L'API REST peut être consommée par n'importe quel client

## 🏛️ Architecture en Couches

```
┌─────────────────────────────────────────────────────────────┐
│                    Presentation Layer                        │
│  ┌────────────────────────────────────────────────────┐    │
│  │  REST Controllers (AuthController)                 │    │
│  │  - Gestion des requêtes HTTP                       │    │
│  │  - Validation des données                          │    │
│  │  - Transformation DTO ↔ Entities                   │    │
│  └────────────────────────────────────────────────────┘    │
└──────────────────────┬──────────────────────────────────────┘
                       │
┌──────────────────────▼──────────────────────────────────────┐
│                   Application Layer                          │
│  ┌────────────────────────────────────────────────────┐    │
│  │  Use Cases / Services (AuthService)                │    │
│  │  - Logique métier                                  │    │
│  │  - Orchestration des repositories                  │    │
│  │  - Gestion des transactions                        │    │
│  └────────────────────────────────────────────────────┘    │
│  ┌────────────────────────────────────────────────────┐    │
│  │  DTOs (LoginRequest, RegisterRequest, etc.)        │    │
│  └────────────────────────────────────────────────────┘    │
└──────────────────────┬──────────────────────────────────────┘
                       │
┌──────────────────────▼──────────────────────────────────────┐
│                     Domain Layer                             │
│  ┌────────────────────────────────────────────────────┐    │
│  │  Entities (User, Student, Teacher, Admin, Role)    │    │
│  │  - Modèles du domaine                              │    │
│  │  - Règles métier                                   │    │
│  └────────────────────────────────────────────────────┘    │
│  ┌────────────────────────────────────────────────────┐    │
│  │  Repository Interfaces                              │    │
│  │  - Contrats pour l'accès aux données              │    │
│  └────────────────────────────────────────────────────┘    │
│  ┌────────────────────────────────────────────────────┐    │
│  │  Exceptions (BusinessException, etc.)              │    │
│  └────────────────────────────────────────────────────┘    │
└──────────────────────┬──────────────────────────────────────┘
                       │
┌──────────────────────▼──────────────────────────────────────┐
│                 Infrastructure Layer                         │
│  ┌────────────────────────────────────────────────────┐    │
│  │  Repository Implementations (JPA)                   │    │
│  │  - Accès aux données via JPA                       │    │
│  └────────────────────────────────────────────────────┘    │
│  ┌────────────────────────────────────────────────────┐    │
│  │  Security (JWT, Filters, UserDetailsService)       │    │
│  │  - Authentification et autorisation                │    │
│  └────────────────────────────────────────────────────┘    │
│  ┌────────────────────────────────────────────────────┐    │
│  │  Configuration (Spring, Security, OpenAPI)          │    │
│  └────────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────────┘
```

## 📦 Structure des Packages

```
com.campusmaster/
│
├── domain/                              # Couche Domaine (Core Business)
│   ├── entities/                        # Entités JPA
│   │   ├── User.java                   # Entité parent (héritage JOINED)
│   │   ├── Student.java                # Entité étudiant
│   │   ├── Teacher.java                # Entité enseignant
│   │   ├── Admin.java                  # Entité administrateur
│   │   ├── Role.java                   # Rôles utilisateurs
│   │   └── RefreshToken.java           # Tokens de rafraîchissement
│   │
│   ├── enums/                           # Énumérations
│   │   └── RoleType.java               # Types de rôles
│   │
│   ├── exceptions/                      # Exceptions métier
│   │   ├── ResourceNotFoundException.java
│   │   ├── AuthenticationException.java
│   │   └── BusinessException.java
│   │
│   └── repositories/                    # Interfaces repositories
│       ├── UserRepository.java
│       ├── StudentRepository.java
│       ├── TeacherRepository.java
│       ├── AdminRepository.java
│       ├── RoleRepository.java
│       └── RefreshTokenRepository.java
│
├── application/                         # Couche Application (Use Cases)
│   ├── dto/                            # Data Transfer Objects
│   │   ├── LoginRequest.java
│   │   ├── RegisterRequest.java
│   │   ├── RefreshTokenRequest.java
│   │   ├── AuthResponse.java
│   │   ├── UserResponse.java
│   │   └── ErrorResponse.java
│   │
│   ├── services/                       # Services métier
│   │   └── AuthService.java           # Service d'authentification
│   │
│   └── usecases/                       # Cas d'usage (à venir)
│
├── infrastructure/                      # Couche Infrastructure
│   ├── config/                         # Configurations
│   │   ├── SecurityConfig.java        # Configuration Spring Security
│   │   ├── OpenApiConfig.java         # Configuration Swagger
│   │   ├── DataInitializer.java       # Initialisation des données
│   │   └── GlobalExceptionHandler.java # Gestion globale des erreurs
│   │
│   ├── security/                       # Sécurité
│   │   ├── JwtService.java            # Gestion des JWT
│   │   ├── JwtAuthenticationFilter.java # Filtre d'authentification
│   │   └── CustomUserDetailsService.java # Chargement des utilisateurs
│   │
│   └── persistence/                    # Persistance (à venir)
│
└── presentation/                        # Couche Présentation
    └── controllers/                    # Contrôleurs REST
        └── AuthController.java         # API d'authentification
```

## 🔐 Flux d'Authentification JWT

### 1. Inscription (Register)

```
┌──────────┐         ┌──────────────┐         ┌─────────────┐         ┌──────────┐
│  Client  │         │ AuthController│         │ AuthService │         │ Database │
└────┬─────┘         └──────┬───────┘         └──────┬──────┘         └────┬─────┘
     │                      │                        │                      │
     │  POST /register      │                        │                      │
     ├─────────────────────>│                        │                      │
     │  RegisterRequest     │                        │                      │
     │                      │  register(request)     │                      │
     │                      ├───────────────────────>│                      │
     │                      │                        │  Check email exists  │
     │                      │                        ├─────────────────────>│
     │                      │                        │<─────────────────────┤
     │                      │                        │  Hash password       │
     │                      │                        │  (BCrypt)            │
     │                      │                        │                      │
     │                      │                        │  Save user           │
     │                      │                        ├─────────────────────>│
     │                      │                        │<─────────────────────┤
     │                      │                        │  Generate JWT        │
     │                      │                        │  (JwtService)        │
     │                      │                        │                      │
     │                      │                        │  Save refresh token  │
     │                      │                        ├─────────────────────>│
     │                      │                        │<─────────────────────┤
     │                      │  AuthResponse          │                      │
     │                      │<───────────────────────┤                      │
     │  201 Created         │                        │                      │
     │<─────────────────────┤                        │                      │
     │  AuthResponse        │                        │                      │
     │  (tokens + user)     │                        │                      │
```

### 2. Connexion (Login)

```
┌──────────┐         ┌──────────────┐         ┌─────────────┐         ┌──────────┐
│  Client  │         │ AuthController│         │ AuthService │         │ Database │
└────┬─────┘         └──────┬───────┘         └──────┬──────┘         └────┬─────┘
     │                      │                        │                      │
     │  POST /login         │                        │                      │
     ├─────────────────────>│                        │                      │
     │  LoginRequest        │                        │                      │
     │                      │  login(request)        │                      │
     │                      ├───────────────────────>│                      │
     │                      │                        │  Authenticate        │
     │                      │                        │  (AuthenticationMgr) │
     │                      │                        │                      │
     │                      │                        │  Load user           │
     │                      │                        ├─────────────────────>│
     │                      │                        │<─────────────────────┤
     │                      │                        │  Verify password     │
     │                      │                        │  (BCrypt)            │
     │                      │                        │                      │
     │                      │                        │  Update lastLoginAt  │
     │                      │                        ├─────────────────────>│
     │                      │                        │                      │
     │                      │                        │  Generate JWT        │
     │                      │                        │  (JwtService)        │
     │                      │                        │                      │
     │                      │                        │  Revoke old tokens   │
     │                      │                        ├─────────────────────>│
     │                      │                        │                      │
     │                      │                        │  Save new token      │
     │                      │                        ├─────────────────────>│
     │                      │                        │<─────────────────────┤
     │                      │  AuthResponse          │                      │
     │                      │<───────────────────────┤                      │
     │  200 OK              │                        │                      │
     │<─────────────────────┤                        │                      │
     │  AuthResponse        │                        │                      │
```

### 3. Requête Authentifiée

```
┌──────────┐         ┌───────────────┐         ┌──────────────┐         ┌──────────┐
│  Client  │         │ JwtAuthFilter │         │ UserDetails  │         │ Endpoint │
└────┬─────┘         └───────┬───────┘         │   Service    │         └────┬─────┘
     │                       │                 └──────┬───────┘              │
     │  GET /api/...         │                        │                      │
     ├──────────────────────>│                        │                      │
     │  Authorization:       │                        │                      │
     │  Bearer <token>       │                        │                      │
     │                       │  Extract token         │                      │
     │                       │  from header           │                      │
     │                       │                        │                      │
     │                       │  Validate JWT          │                      │
     │                       │  (JwtService)          │                      │
     │                       │                        │                      │
     │                       │  loadByUsername()      │                      │
     │                       ├───────────────────────>│                      │
     │                       │                        │  Query DB            │
     │                       │<───────────────────────┤                      │
     │                       │                        │                      │
     │                       │  Set Authentication    │                      │
     │                       │  in SecurityContext    │                      │
     │                       │                        │                      │
     │                       │  Forward request       │                      │
     │                       ├──────────────────────────────────────────────>│
     │                       │                        │                      │
     │                       │                        │  Process request     │
     │                       │<──────────────────────────────────────────────┤
     │  200 OK               │                        │                      │
     │<──────────────────────┤                        │                      │
```

## 🗃️ Modèle de Données

### Diagramme ER

```
┌─────────────────────────┐
│         users           │
├─────────────────────────┤
│ id (PK)                 │
│ email (UNIQUE)          │
│ password                │
│ first_name              │
│ last_name               │
│ phone                   │
│ avatar                  │
│ enabled                 │
│ account_non_locked      │
│ created_at              │
│ updated_at              │
│ last_login_at           │
└───────────┬─────────────┘
            │
            │ (JOINED Inheritance)
            │
    ┌───────┴─────────┬─────────────┐
    │                 │             │
┌───▼──────────┐  ┌───▼─────────┐  ┌──▼────────────┐
│   students   │  │  teachers   │  │    admins     │
├──────────────┤  ├─────────────┤  ├───────────────┤
│ user_id (PK) │  │ user_id(PK) │  │ user_id (PK)  │
│ student_num  │  │ title       │  │ position      │
│ department   │  │ department  │  │ department    │
│ level        │  │ special...  │  └───────────────┘
│ special...   │  │ bio         │
└──────────────┘  └─────────────┘

┌─────────────────────────┐       ┌──────────────────┐
│       user_roles        │       │      roles       │
├─────────────────────────┤       ├──────────────────┤
│ user_id (FK)            │───────│ id (PK)          │
│ role_id (FK)            │       │ name (ENUM)      │
└─────────────────────────┘       │ description      │
                                  └──────────────────┘

┌─────────────────────────┐
│    refresh_tokens       │
├─────────────────────────┤
│ id (PK)                 │
│ token (UNIQUE)          │
│ user_id (FK)            │───┐
│ expiry_date             │   │
│ created_at              │   │
│ revoked                 │   │
└─────────────────────────┘   │
                              │
                              └──> users.id
```

### Relations

- **User → Role** : Many-to-Many (user_roles)
- **Student extends User** : Héritage JOINED
- **Teacher extends User** : Héritage JOINED
- **Admin extends User** : Héritage JOINED
- **RefreshToken → User** : Many-to-One

## 🔒 Sécurité

### Stratégies de Sécurité

1. **Authentification Stateless**
   - Utilisation de JWT pour l'authentification
   - Pas de session côté serveur
   - Token dans le header Authorization

2. **Hashage des Mots de Passe**
   - BCrypt avec salt automatique
   - Coût de 10 rounds par défaut

3. **RBAC (Role-Based Access Control)**
   - Contrôle d'accès basé sur les rôles
   - Permissions granulaires par endpoint

4. **Protection CSRF**
   - Désactivée (API REST stateless)
   - Protection par JWT

5. **CORS**
   - Configuration pour autoriser les origines frontend
   - Headers et méthodes HTTP autorisés

### JWT Structure

**Access Token (24h)**
```json
{
  "sub": "user@example.com",
  "iat": 1704196800,
  "exp": 1704283200
}
```

**Refresh Token (7 jours)**
```json
{
  "sub": "user@example.com",
  "iat": 1704196800,
  "exp": 1704801600
}
```

## 🧪 Tests

### Stratégie de Tests

```
┌─────────────────────────────────────┐
│        Tests Unitaires              │
│  - Services (AuthService)           │
│  - Utilities (JwtService)           │
│  - Couverture : 70%+                │
└─────────────────────────────────────┘
┌─────────────────────────────────────┐
│      Tests d'Intégration            │
│  - Controllers avec MockMvc         │
│  - Repositories avec H2             │
│  - Security filters                 │
└─────────────────────────────────────┘
┌─────────────────────────────────────┐
│         Tests E2E                   │
│  - Scénarios complets               │
│  - Base de données de test          │
└─────────────────────────────────────┘
```

## 🚀 Déploiement

### Environnements

```
Development  ──>  Staging  ──>  Production
(localhost)      (VPS test)    (VPS prod)
```

### Pipeline CI/CD (Recommandé)

```yaml
# .github/workflows/ci-cd.yml
name: CI/CD Pipeline
on: [push]
jobs:
  build:
    - Checkout code
    - Setup Java 17
    - Run tests
    - Build JAR
    - Deploy to staging/production
```

## 📊 Performance

### Optimisations

1. **Base de Données**
   - Index sur email, student_number
   - Fetch EAGER pour les rôles (évite N+1)
   - Connection pooling (HikariCP)

2. **Caching** (À venir)
   - Redis pour les sessions
   - Cache des rôles
   - Cache des configurations

3. **Pagination** (À venir)
   - Liste des utilisateurs paginée
   - Limite de résultats par défaut

## 📈 Évolutivité

### Extensions Futures

1. **Cours et Modules**
   - Entités Course, Module, Content
   - Relations avec Teacher et Student

2. **Devoirs**
   - Entités Assignment, Submission
   - Upload de fichiers
   - Système de notation

3. **Notifications**
   - WebSocket pour temps réel
   - Email avec Spring Mail
   - Notifications push

4. **Messagerie**
   - Messages privés
   - Forums par matière
   - Système de tags

5. **Analytics**
   - Dashboard avec statistiques
   - Graphiques de performance
   - Export de données

---

## 📚 Références

- [Clean Architecture - Robert C. Martin](https://blog.cleancoder.com/)
- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Spring Security](https://spring.io/projects/spring-security)
- [JWT.io](https://jwt.io/)
- [PostgreSQL Documentation](https://www.postgresql.org/docs/)

---

**Version**: 1.0.0  
**Dernière mise à jour**: Février 2024  
**Équipe**: CampusMaster Development Team
