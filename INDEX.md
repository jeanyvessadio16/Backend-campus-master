# 📖 Index de la Documentation - CampusMaster

Bienvenue dans le projet **CampusMaster** ! Cette page vous guide vers tous les documents disponibles.

## 🎯 Par où commencer ?

### 👋 Nouveau sur le projet ?
1. **Lisez d'abord** : [PROJECT_SUMMARY.md](PROJECT_SUMMARY.md) - Vue d'ensemble du projet
2. **Démarrage rapide** : [QUICKSTART.md](QUICKSTART.md) - Installation en 5 minutes
3. **Documentation complète** : [README.md](README.md) - Tous les détails

### 🏗️ Vous voulez comprendre l'architecture ?
- [ARCHITECTURE.md](ARCHITECTURE.md) - Architecture technique détaillée avec diagrammes

### 🚀 Prêt à déployer ?
- [DEPLOYMENT.md](DEPLOYMENT.md) - Guide de déploiement (local, VPS, Docker, Cloud)

### 📊 Vous voulez des statistiques ?
- [PROJECT_STATS.md](PROJECT_STATS.md) - Métriques et statistiques détaillées

---

## 📚 Tous les Documents

### 1️⃣ Documentation Principale

#### 📖 README.md
**Description** : Documentation complète du projet  
**Contenu** :
- Description du projet
- Technologies utilisées
- Fonctionnalités implémentées
- Configuration et installation
- Documentation API avec exemples
- Modèle de données
- Tests et build
- Roadmap

**Quand le lire** : Pour une compréhension complète du projet

---

#### ⚡ QUICKSTART.md
**Description** : Guide de démarrage rapide  
**Contenu** :
- Installation en 5 minutes
- Prérequis
- Configuration PostgreSQL
- Commandes de lancement
- Tests de l'API
- Exemples de données
- Résolution de problèmes

**Quand le lire** : Quand vous voulez démarrer rapidement

---

#### 🏗️ ARCHITECTURE.md
**Description** : Architecture technique détaillée  
**Contenu** :
- Clean Architecture expliquée
- Structure des couches
- Flux d'authentification avec diagrammes
- Modèle de données avec schémas ER
- Stratégies de sécurité
- Stratégie de tests
- Performance et optimisations
- Extensions futures

**Quand le lire** : Pour comprendre l'architecture et les choix techniques

---

#### 🚀 DEPLOYMENT.md
**Description** : Guide de déploiement complet  
**Contenu** :
- Déploiement local (Windows, Linux, macOS)
- Déploiement sur VPS (Ubuntu 22.04)
- Déploiement avec Docker et Docker Compose
- Déploiement Cloud (Railway, Render, Heroku)
- Configuration Nginx
- SSL avec Let's Encrypt
- Maintenance et sauvegarde
- Sécurité production

**Quand le lire** : Avant de déployer en production

---

#### 📦 PROJECT_SUMMARY.md
**Description** : Résumé complet du projet  
**Contenu** :
- Vue d'ensemble
- Contenu du package
- Fonctionnalités implémentées
- Technologies utilisées
- Architecture résumée
- Sécurité
- Évolutions futures
- Checklist de production
- Instructions de support

**Quand le lire** : Pour une vue d'ensemble rapide et complète

---

#### 📊 PROJECT_STATS.md
**Description** : Statistiques et métriques du projet  
**Contenu** :
- Statistiques du code (fichiers, lignes)
- Répartition par couche
- Détail de tous les composants
- Technologies et dépendances
- Fonctionnalités complètes
- Livrables
- Conformité cahier des charges
- Métriques de qualité

**Quand le lire** : Pour connaître les métriques et l'état du projet

---

### 2️⃣ Configuration

#### 📄 pom.xml
**Description** : Configuration Maven et dépendances  
**Contenu** :
- Informations du projet
- Dépendances Spring Boot
- Configuration build
- Plugins Maven

**Quand le consulter** : Pour gérer les dépendances ou le build

---

#### ⚙️ application.properties
**Description** : Configuration de l'application  
**Contenu** :
- Configuration serveur
- Configuration base de données PostgreSQL
- Configuration JPA/Hibernate
- Configuration JWT
- Configuration logging
- Configuration Swagger

**Quand le modifier** : Pour adapter la configuration à votre environnement

---

### 3️⃣ Code Source

#### 📂 Structure du Code

```
src/main/java/com/campusmaster/
│
├── 🏢 CampusMasterApplication.java
│   └─ Classe principale Spring Boot
│
├── 📦 domain/
│   ├── entities/ (6 fichiers)
│   │   ├── User.java - Entité parent
│   │   ├── Student.java - Étudiant
│   │   ├── Teacher.java - Enseignant
│   │   ├── Admin.java - Administrateur
│   │   ├── Role.java - Rôles
│   │   └── RefreshToken.java - Tokens
│   │
│   ├── enums/ (1 fichier)
│   │   └── RoleType.java - Types de rôles
│   │
│   ├── exceptions/ (3 fichiers)
│   │   ├── ResourceNotFoundException.java
│   │   ├── AuthenticationException.java
│   │   └── BusinessException.java
│   │
│   └── repositories/ (6 fichiers)
│       ├── UserRepository.java
│       ├── StudentRepository.java
│       ├── TeacherRepository.java
│       ├── AdminRepository.java
│       ├── RoleRepository.java
│       └── RefreshTokenRepository.java
│
├── 📱 application/
│   ├── dto/ (6 fichiers)
│   │   ├── LoginRequest.java
│   │   ├── RegisterRequest.java
│   │   ├── RefreshTokenRequest.java
│   │   ├── AuthResponse.java
│   │   ├── UserResponse.java
│   │   └── ErrorResponse.java
│   │
│   └── services/ (1 fichier)
│       └── AuthService.java - Service principal
│
├── 🏗️ infrastructure/
│   ├── config/ (4 fichiers)
│   │   ├── SecurityConfig.java
│   │   ├── OpenApiConfig.java
│   │   ├── DataInitializer.java
│   │   └── GlobalExceptionHandler.java
│   │
│   └── security/ (3 fichiers)
│       ├── JwtService.java
│       ├── JwtAuthenticationFilter.java
│       └── CustomUserDetailsService.java
│
└── 🎨 presentation/
    └── controllers/ (1 fichier)
        └── AuthController.java - API REST
```

---

## 🔍 Recherche Rapide

### Par Fonctionnalité

| Fonctionnalité | Documents à consulter |
|----------------|----------------------|
| Installation rapide | QUICKSTART.md |
| Exemples d'API | README.md (section API) |
| Architecture détaillée | ARCHITECTURE.md |
| Déploiement production | DEPLOYMENT.md |
| Statistiques projet | PROJECT_STATS.md |
| Sécurité | ARCHITECTURE.md + README.md |
| Configuration DB | README.md + application.properties |
| Endpoints API | README.md + Swagger UI |
| Docker | DEPLOYMENT.md |

### Par Rôle

| Rôle | Documents recommandés |
|------|----------------------|
| **Développeur débutant** | QUICKSTART.md → README.md |
| **Développeur expérimenté** | README.md → ARCHITECTURE.md |
| **DevOps** | DEPLOYMENT.md → PROJECT_SUMMARY.md |
| **Product Owner** | PROJECT_SUMMARY.md → PROJECT_STATS.md |
| **Architecte** | ARCHITECTURE.md → README.md |
| **Testeur** | README.md (section Tests) → Swagger UI |

---

## 🎯 Parcours de Lecture Suggérés

### 🚀 Parcours "Démarrage Rapide"
1. PROJECT_SUMMARY.md (5 min)
2. QUICKSTART.md (10 min)
3. Tester l'API avec Swagger (15 min)
4. **Total** : 30 minutes pour être opérationnel

### 📚 Parcours "Compréhension Complète"
1. PROJECT_SUMMARY.md (5 min)
2. README.md (20 min)
3. ARCHITECTURE.md (30 min)
4. DEPLOYMENT.md (20 min)
5. Explorer le code source (60 min)
6. **Total** : 2h15 pour une compréhension approfondie

### 🏗️ Parcours "Architecture et Sécurité"
1. ARCHITECTURE.md (30 min)
2. SecurityConfig.java (10 min)
3. JwtService.java (10 min)
4. AuthService.java (15 min)
5. **Total** : 65 minutes pour comprendre la sécurité

### 🚀 Parcours "Déploiement Production"
1. DEPLOYMENT.md (20 min)
2. PROJECT_SUMMARY.md (section Sécurité) (5 min)
3. application.properties (5 min)
4. Checklist de production (10 min)
5. **Total** : 40 minutes pour déployer

---

## 📞 Support et Ressources

### Documentation en Ligne
- **Swagger UI** : http://localhost:8080/swagger-ui.html
- **API Docs JSON** : http://localhost:8080/api-docs

### Fichiers Importants
- **Configuration** : `src/main/resources/application.properties`
- **Build** : `pom.xml`
- **Git** : `.git/` (historique des commits)
- **Ignore** : `.gitignore`

### Ressources Externes
- [Spring Boot Docs](https://spring.io/projects/spring-boot)
- [Spring Security](https://spring.io/projects/spring-security)
- [JWT.io](https://jwt.io/)
- [PostgreSQL Docs](https://www.postgresql.org/docs/)

---

## ✅ Checklist de Documentation

Avant de commencer le développement :
- [ ] Lire PROJECT_SUMMARY.md
- [ ] Lire QUICKSTART.md
- [ ] Installer et tester localement
- [ ] Tester les endpoints avec Swagger

Pour contribuer au projet :
- [ ] Lire ARCHITECTURE.md
- [ ] Comprendre Clean Architecture
- [ ] Respecter la structure des couches
- [ ] Suivre les conventions de nommage

Pour déployer en production :
- [ ] Lire DEPLOYMENT.md
- [ ] Vérifier la checklist de sécurité
- [ ] Configurer PostgreSQL
- [ ] Changer les clés secrètes
- [ ] Tester tous les endpoints

---

## 🎓 À Propos

**Projet** : CampusMaster  
**Version** : 1.0.0  
**Type** : Application Spring Boot avec Clean Architecture  
**Objectif** : Plateforme pédagogique pour Master 2  
**Statut** : ✅ Production Ready

**Documentation créée avec ❤️ par l'équipe CampusMaster**

---

**Prêt à commencer ?** Consultez [QUICKSTART.md](QUICKSTART.md) ! 🚀
