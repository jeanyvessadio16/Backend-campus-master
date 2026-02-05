# Guide de Démarrage Rapide - CampusMaster

## ⚡ Démarrage en 5 minutes

Ce guide vous permet de démarrer rapidement avec CampusMaster.

## 📋 Prérequis

Avant de commencer, assurez-vous d'avoir installé :

- ✅ **Java 17 ou supérieur**
  ```bash
  java -version
  # Doit afficher : java version "17" ou supérieur
  ```

- ✅ **Maven 3.8+**
  ```bash
  mvn -version
  # Doit afficher : Apache Maven 3.8.x
  ```

- ✅ **PostgreSQL 14+**
  ```bash
  psql --version
  # Doit afficher : psql (PostgreSQL) 14.x
  ```

## 🚀 Installation

### Étape 1 : Configuration de PostgreSQL

#### Sur Ubuntu/Debian
```bash
# Installer PostgreSQL
sudo apt update
sudo apt install postgresql postgresql-contrib

# Démarrer PostgreSQL
sudo systemctl start postgresql
sudo systemctl enable postgresql
```

#### Sur macOS (Homebrew)
```bash
brew install postgresql@14
brew services start postgresql@14
```

#### Sur Windows
Télécharger l'installateur depuis : https://www.postgresql.org/download/windows/

### Étape 2 : Créer la base de données

```bash
# Se connecter à PostgreSQL
sudo -u postgres psql

# Exécuter les commandes suivantes dans le shell PostgreSQL
CREATE DATABASE campusmaster_db;
CREATE USER campusmaster_user WITH PASSWORD 'campusmaster_password';
GRANT ALL PRIVILEGES ON DATABASE campusmaster_db TO campusmaster_user;

# Quitter
\q
```

### Étape 3 : Extraire le projet

```bash
# Extraire l'archive
tar -xzf campusmaster-complete-project.tar.gz

# Aller dans le répertoire
cd campusmaster
```

### Étape 4 : Lancer l'application

```bash
# Installer les dépendances et compiler
mvn clean install

# Lancer l'application
mvn spring-boot:run
```

**L'application sera accessible sur : http://localhost:8080** 🎉

## 📝 Tester l'API

### Option 1 : Swagger UI (Recommandé)

1. Ouvrir votre navigateur
2. Aller sur : **http://localhost:8080/swagger-ui.html**
3. Tester directement les endpoints via l'interface

### Option 2 : cURL

#### 1️⃣ Inscription d'un étudiant

```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "etudiant@test.com",
    "password": "password123",
    "firstName": "Jean",
    "lastName": "Dupont",
    "role": "ROLE_STUDENT",
    "studentNumber": "M2-2024-001",
    "department": "Informatique",
    "level": "Master 2"
  }'
```

#### 2️⃣ Connexion

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "etudiant@test.com",
    "password": "password123"
  }'
```

**Réponse** (copier le accessToken) :
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "Bearer",
  "expiresIn": 86400000,
  "user": {
    "id": 1,
    "email": "etudiant@test.com",
    ...
  }
}
```

#### 3️⃣ Utiliser le token

```bash
# Remplacer YOUR_TOKEN par le accessToken obtenu
curl -X GET http://localhost:8080/api/v1/student/profile \
  -H "Authorization: Bearer YOUR_TOKEN"
```

### Option 3 : Postman

1. Importer la collection Postman (si disponible)
2. Créer une nouvelle requête POST vers `/api/v1/auth/register`
3. Ajouter le body JSON
4. Envoyer la requête

## 🎯 Endpoints Disponibles

| Méthode | Endpoint | Description | Auth requise |
|---------|----------|-------------|--------------|
| POST | `/api/v1/auth/register` | Inscription | ❌ |
| POST | `/api/v1/auth/login` | Connexion | ❌ |
| POST | `/api/v1/auth/refresh` | Rafraîchir le token | ❌ |
| POST | `/api/v1/auth/logout` | Déconnexion | ❌ |
| GET | `/swagger-ui.html` | Documentation API | ❌ |

## 🔧 Configuration Personnalisée

### Changer le port

Modifier `src/main/resources/application.properties` :

```properties
server.port=9090
```

### Changer les credentials PostgreSQL

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/votre_db
spring.datasource.username=votre_user
spring.datasource.password=votre_password
```

### Changer la clé JWT (IMPORTANT en production)

```properties
application.security.jwt.secret-key=VotreCleSecreteTresLongue
```

## 📊 Vérifier que tout fonctionne

### Vérifier PostgreSQL

```bash
sudo systemctl status postgresql
# Doit afficher : active (running)
```

### Vérifier l'application

```bash
# Dans un autre terminal
curl http://localhost:8080/actuator/health
# Doit afficher : {"status":"UP"}
```

### Vérifier les logs

```bash
# Dans le terminal où l'app tourne
# Vous devriez voir :
# ✅ Rôles initialisés avec succès
# Started CampusMasterApplication in X seconds
```

## ❓ Problèmes Courants

### Problème : Port 8080 déjà utilisé

**Solution** :
```bash
# Trouver le processus
lsof -i :8080

# Tuer le processus
kill -9 <PID>
```

### Problème : Connexion PostgreSQL refusée

**Solution** :
```bash
# Vérifier que PostgreSQL est démarré
sudo systemctl start postgresql

# Vérifier la connexion
psql -U campusmaster_user -d campusmaster_db -h localhost
```

### Problème : Java version incorrecte

**Solution** :
```bash
# Vérifier la version
java -version

# Installer Java 17 (Ubuntu)
sudo apt install openjdk-17-jdk
```

### Problème : Maven non trouvé

**Solution** :
```bash
# Installer Maven (Ubuntu)
sudo apt install maven

# Vérifier
mvn -version
```

## 🎓 Exemples de Données de Test

### Créer un étudiant
```json
{
  "email": "alice@test.com",
  "password": "password123",
  "firstName": "Alice",
  "lastName": "Martin",
  "role": "ROLE_STUDENT",
  "studentNumber": "M2-2024-002",
  "department": "Informatique",
  "level": "Master 2",
  "specialization": "Intelligence Artificielle"
}
```

### Créer un enseignant
```json
{
  "email": "prof@test.com",
  "password": "password123",
  "firstName": "Marie",
  "lastName": "Dubois",
  "role": "ROLE_TEACHER",
  "title": "Professeur",
  "department": "Informatique",
  "specialization": "Machine Learning",
  "bio": "Expert en IA avec 15 ans d'expérience"
}
```

### Créer un administrateur
```json
{
  "email": "admin@test.com",
  "password": "password123",
  "firstName": "Pierre",
  "lastName": "Leroy",
  "role": "ROLE_ADMIN",
  "position": "Directeur pédagogique",
  "department": "Administration"
}
```

## 📚 Documentation Complète

Pour plus de détails, consultez :

- 📖 **README.md** - Documentation complète du projet
- 🏗️ **ARCHITECTURE.md** - Architecture technique détaillée
- 🚀 **DEPLOYMENT.md** - Guide de déploiement complet
- 🌐 **Swagger UI** - http://localhost:8080/swagger-ui.html

## 🆘 Support

Pour toute question :
- Consulter la documentation dans le projet
- Vérifier les logs de l'application
- Tester avec Swagger UI pour un feedback immédiat

---

**Prêt à coder ?** 🚀

```bash
# Lancer l'application
mvn spring-boot:run

# Ouvrir Swagger UI
# http://localhost:8080/swagger-ui.html

# Et commencez à tester ! 🎉
```
