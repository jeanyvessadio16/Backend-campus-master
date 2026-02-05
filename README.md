# CampusMaster - Plateforme Pédagogique Master 2

## 📋 Description

CampusMaster est une application web complète dédiée à la gestion pédagogique pour les étudiants de Master 2. Elle permet la gestion des cours, des devoirs, des évaluations et facilite la communication entre étudiants, enseignants et administrateurs.

## 🏗️ Architecture

Le projet suit les principes de **Clean Architecture** avec une séparation claire des responsabilités :

### Structure des couches

```
campusmaster/
├── domain/                  # Couche Domaine (Entités, Règles métier)
│   ├── entities/           # Entités JPA (User, Student, Teacher, Admin, Role, RefreshToken)
│   ├── enums/              # Énumérations (RoleType)
│   ├── exceptions/         # Exceptions métier personnalisées
│   └── repositories/       # Interfaces des repositories
│
├── application/            # Couche Application (Cas d'usage, Services)
│   ├── dto/               # Data Transfer Objects
│   ├── services/          # Services métier (AuthService)
│   └── usecases/          # Cas d'usage métier
│
├── infrastructure/         # Couche Infrastructure (Implémentation technique)
│   ├── config/            # Configurations Spring
│   ├── persistence/       # Implémentations des repositories
│   └── security/          # Sécurité JWT
│
└── presentation/          # Couche Présentation (API REST)
    └── controllers/       # Contrôleurs REST
```

## 🚀 Technologies Utilisées

### Backend
- **Spring Boot 3.2.1** - Framework principal
- **Spring Security** - Sécurité et authentification
- **Spring Data JPA** - Persistance des données
- **PostgreSQL** - Base de données relationnelle
- **JWT (JSON Web Tokens)** - Authentification stateless
- **Lombok** - Réduction du code boilerplate
- **SpringDoc OpenAPI** - Documentation API (Swagger)
- **BCrypt** - Hashage des mots de passe

### Build
- **Maven** - Gestion des dépendances et build
- **Java 17** - Version du JDK

## 📦 Fonctionnalités Implémentées

### ✅ Authentification & Autorisation
- ✅ Inscription avec différents rôles (Student, Teacher, Admin)
- ✅ Connexion avec email et mot de passe
- ✅ Génération de JWT (Access Token & Refresh Token)
- ✅ Rafraîchissement du token d'accès
- ✅ Déconnexion (révocation du refresh token)
- ✅ Hashage sécurisé des mots de passe avec BCrypt
- ✅ Protection RBAC (Role-Based Access Control)

### ✅ Gestion des Utilisateurs
- ✅ Entités distinctes pour Student, Teacher, Admin (héritage JPA)
- ✅ Profils utilisateurs avec informations spécifiques au rôle
- ✅ Gestion des rôles et permissions
- ✅ Validation des données d'entrée

### ✅ Sécurité
- ✅ Protection CSRF désactivée (API REST stateless)
- ✅ Configuration CORS pour le frontend
- ✅ Filtre JWT pour l'authentification
- ✅ Gestion des erreurs globale avec messages personnalisés
- ✅ Audit log (dates de création, modification, dernière connexion)

## 🔧 Configuration

### Prérequis

- **Java 17+**
- **Maven 3.8+**
- **PostgreSQL 14+**

### Configuration de la base de données

1. Créer une base de données PostgreSQL :

```sql
CREATE DATABASE campusmaster_db;
CREATE USER campusmaster_user WITH PASSWORD 'campusmaster_password';
GRANT ALL PRIVILEGES ON DATABASE campusmaster_db TO campusmaster_user;
```

2. Modifier `src/main/resources/application.properties` si nécessaire :

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/campusmaster_db
spring.datasource.username=campusmaster_user
spring.datasource.password=campusmaster_password
```

### Configuration JWT

La clé secrète JWT est définie dans `application.properties` :

```properties
application.security.jwt.secret-key=404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970
application.security.jwt.access-token-expiration=86400000  # 24 heures
application.security.jwt.refresh-token-expiration=604800000  # 7 jours
```

⚠️ **IMPORTANT** : Changez cette clé en production !

## 🚀 Installation & Démarrage

### 1. Cloner le projet

```bash
cd campusmaster
```

### 2. Installer les dépendances

```bash
mvn clean install
```

### 3. Démarrer l'application

```bash
mvn spring-boot:run
```

L'application sera accessible sur : **http://localhost:8080**

## 📚 Documentation API

### Swagger UI

Accédez à la documentation interactive de l'API :
- **URL** : http://localhost:8080/swagger-ui.html
- **OpenAPI JSON** : http://localhost:8080/api-docs

### Endpoints Principaux

#### Authentification

| Méthode | Endpoint | Description | Authentification |
|---------|----------|-------------|------------------|
| POST | `/api/v1/auth/register` | Inscription | ❌ Non |
| POST | `/api/v1/auth/login` | Connexion | ❌ Non |
| POST | `/api/v1/auth/refresh` | Rafraîchir le token | ❌ Non |
| POST | `/api/v1/auth/logout` | Déconnexion | ❌ Non |

### Exemples de Requêtes

#### 1. Inscription (Étudiant)

```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "etudiant@example.com",
    "password": "password123",
    "firstName": "Jean",
    "lastName": "Dupont",
    "phone": "+33612345678",
    "role": "ROLE_STUDENT",
    "studentNumber": "M2-2024-001",
    "department": "Informatique",
    "level": "Master 2",
    "specialization": "Intelligence Artificielle"
  }'
```

#### 2. Inscription (Enseignant)

```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "prof@example.com",
    "password": "password123",
    "firstName": "Marie",
    "lastName": "Martin",
    "phone": "+33612345679",
    "role": "ROLE_TEACHER",
    "title": "Professeur",
    "department": "Informatique",
    "specialization": "Machine Learning",
    "bio": "Expert en IA avec 15 ans d'\''expérience"
  }'
```

#### 3. Connexion

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "etudiant@example.com",
    "password": "password123"
  }'
```

**Réponse** :
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "Bearer",
  "expiresIn": 86400000,
  "user": {
    "id": 1,
    "email": "etudiant@example.com",
    "firstName": "Jean",
    "lastName": "Dupont",
    "roles": ["ROLE_STUDENT"],
    "studentNumber": "M2-2024-001",
    "department": "Informatique"
  }
}
```

#### 4. Utiliser le Token

```bash
curl -X GET http://localhost:8080/api/v1/student/profile \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
```

#### 5. Rafraîchir le Token

```bash
curl -X POST http://localhost:8080/api/v1/auth/refresh \
  -H "Content-Type: application/json" \
  -d '{
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
  }'
```

## 🔐 Sécurité

### Rôles et Permissions

- **ROLE_STUDENT** : Accès aux fonctionnalités étudiants
- **ROLE_TEACHER** : Accès aux fonctionnalités enseignants + étudiants
- **ROLE_ADMIN** : Accès complet à toutes les fonctionnalités

### Endpoints Protégés

```
/api/v1/student/**  → Accessible par STUDENT, TEACHER, ADMIN
/api/v1/teacher/**  → Accessible par TEACHER, ADMIN
/api/v1/admin/**    → Accessible par ADMIN uniquement
```

## 📊 Modèle de Données

### Tables Principales

- **users** : Table parent pour tous les utilisateurs
- **students** : Données spécifiques aux étudiants
- **teachers** : Données spécifiques aux enseignants
- **admins** : Données spécifiques aux administrateurs
- **roles** : Rôles disponibles dans le système
- **user_roles** : Table de liaison utilisateurs-rôles
- **refresh_tokens** : Tokens de rafraîchissement

### Relations

- Un utilisateur peut avoir plusieurs rôles (Many-to-Many)
- Un refresh token appartient à un utilisateur (Many-to-One)
- Héritage JOINED entre User et ses sous-classes

## 🧪 Tests

### Lancer les tests

```bash
mvn test
```

## 📦 Build Production

### Créer le JAR exécutable

```bash
mvn clean package -DskipTests
```

Le JAR sera généré dans `target/campusmaster-1.0.0.jar`

### Exécuter le JAR

```bash
java -jar target/campusmaster-1.0.0.jar
```

## 🐳 Docker (Optionnel)

### Dockerfile

```dockerfile
FROM openjdk:17-jdk-slim
WORKDIR /app
COPY target/campusmaster-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

### docker-compose.yml

```yaml
version: '3.8'
services:
  postgres:
    image: postgres:14
    environment:
      POSTGRES_DB: campusmaster_db
      POSTGRES_USER: campusmaster_user
      POSTGRES_PASSWORD: campusmaster_password
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data

  backend:
    build: .
    ports:
      - "8080:8080"
    depends_on:
      - postgres
    environment:
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/campusmaster_db

volumes:
  postgres_data:
```

## 🛣️ Roadmap

### Phase 2 (À venir)
- [ ] Gestion des cours et modules
- [ ] Upload et gestion des supports pédagogiques
- [ ] Système de devoirs (création, soumission, correction)
- [ ] Gestion des notes et feedback
- [ ] Forum de discussion par matière
- [ ] Système de notifications (email + WebSocket)

### Phase 3 (À venir)
- [ ] Tableau de bord analytique
- [ ] Graphiques de performance
- [ ] Statistiques avancées
- [ ] Messagerie interne
- [ ] Système de notifications push
- [ ] Export de données (PDF, Excel)

## 👥 Équipe

Projet réalisé dans le cadre du module "Projet Opérationnel" - Master 2

## 📄 Licence

Ce projet est sous licence MIT.

## 📞 Support

Pour toute question ou problème :
- Email : contact@campusmaster.com
- Documentation : http://localhost:8080/swagger-ui.html
