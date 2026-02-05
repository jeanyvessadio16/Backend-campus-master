# Guide de Déploiement - CampusMaster

## 📋 Table des matières
1. [Déploiement Local](#déploiement-local)
2. [Déploiement sur VPS](#déploiement-sur-vps)
3. [Déploiement avec Docker](#déploiement-avec-docker)
4. [Déploiement sur Cloud](#déploiement-sur-cloud)

---

## 🏠 Déploiement Local

### Prérequis
- Java 17+
- Maven 3.8+
- PostgreSQL 14+

### Étapes

#### 1. Installer PostgreSQL

**Sur Ubuntu/Debian :**
```bash
sudo apt update
sudo apt install postgresql postgresql-contrib
sudo systemctl start postgresql
sudo systemctl enable postgresql
```

**Sur macOS (avec Homebrew) :**
```bash
brew install postgresql@14
brew services start postgresql@14
```

**Sur Windows :**
Télécharger et installer depuis : https://www.postgresql.org/download/windows/

#### 2. Créer la base de données

```bash
sudo -u postgres psql

# Dans le shell PostgreSQL
CREATE DATABASE campusmaster_db;
CREATE USER campusmaster_user WITH PASSWORD 'campusmaster_password';
GRANT ALL PRIVILEGES ON DATABASE campusmaster_db TO campusmaster_user;
\q
```

#### 3. Configurer l'application

Modifier `src/main/resources/application.properties` :

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/campusmaster_db
spring.datasource.username=campusmaster_user
spring.datasource.password=campusmaster_password
```

#### 4. Compiler et lancer

```bash
cd campusmaster
mvn clean install
mvn spring-boot:run
```

L'application sera accessible sur : **http://localhost:8080**

---

## 🖥️ Déploiement sur VPS (Ubuntu 22.04)

### Prérequis
- VPS avec Ubuntu 22.04
- Accès root ou sudo
- Nom de domaine (optionnel)

### Étape 1 : Connexion et mise à jour

```bash
ssh root@votre-ip

apt update && apt upgrade -y
```

### Étape 2 : Installer Java 17

```bash
apt install openjdk-17-jdk -y
java -version
```

### Étape 3 : Installer PostgreSQL

```bash
apt install postgresql postgresql-contrib -y
systemctl start postgresql
systemctl enable postgresql
```

### Étape 4 : Configurer PostgreSQL

```bash
sudo -u postgres psql

# Créer la base de données
CREATE DATABASE campusmaster_db;
CREATE USER campusmaster_user WITH PASSWORD 'VotreMotDePasseSecurise';
GRANT ALL PRIVILEGES ON DATABASE campusmaster_db TO campusmaster_user;
\q
```

### Étape 5 : Transférer le projet

**Option A : Avec Git**
```bash
cd /opt
git clone https://github.com/votre-repo/campusmaster.git
cd campusmaster
```

**Option B : Avec SCP**
```bash
# Sur votre machine locale
scp campusmaster-1.0.0.jar root@votre-ip:/opt/campusmaster/
```

### Étape 6 : Configurer l'application

```bash
cd /opt/campusmaster
nano src/main/resources/application.properties
```

Modifier :
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/campusmaster_db
spring.datasource.username=campusmaster_user
spring.datasource.password=VotreMotDePasseSecurise
server.port=8080
```

### Étape 7 : Compiler (si nécessaire)

```bash
apt install maven -y
mvn clean package -DskipTests
```

### Étape 8 : Créer un service systemd

```bash
nano /etc/systemd/system/campusmaster.service
```

Contenu :
```ini
[Unit]
Description=CampusMaster Application
After=network.target postgresql.service

[Service]
Type=simple
User=root
WorkingDirectory=/opt/campusmaster
ExecStart=/usr/bin/java -jar /opt/campusmaster/target/campusmaster-1.0.0.jar
Restart=on-failure
RestartSec=10

[Install]
WantedBy=multi-user.target
```

### Étape 9 : Démarrer le service

```bash
systemctl daemon-reload
systemctl start campusmaster
systemctl enable campusmaster
systemctl status campusmaster
```

### Étape 10 : Configurer le pare-feu

```bash
ufw allow 8080/tcp
ufw allow 80/tcp
ufw allow 443/tcp
ufw enable
```

### Étape 11 : Installer Nginx (Reverse Proxy)

```bash
apt install nginx -y
nano /etc/nginx/sites-available/campusmaster
```

Contenu :
```nginx
server {
    listen 80;
    server_name votre-domaine.com;

    location / {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

Activer le site :
```bash
ln -s /etc/nginx/sites-available/campusmaster /etc/nginx/sites-enabled/
nginx -t
systemctl restart nginx
```

### Étape 12 : SSL avec Let's Encrypt (Optionnel)

```bash
apt install certbot python3-certbot-nginx -y
certbot --nginx -d votre-domaine.com
```

---

## 🐳 Déploiement avec Docker

### Prérequis
- Docker installé
- Docker Compose installé

### Étape 1 : Créer le Dockerfile

```dockerfile
FROM openjdk:17-jdk-slim
WORKDIR /app
COPY target/campusmaster-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

### Étape 2 : Créer docker-compose.yml

```yaml
version: '3.8'

services:
  postgres:
    image: postgres:14
    container_name: campusmaster-db
    environment:
      POSTGRES_DB: campusmaster_db
      POSTGRES_USER: campusmaster_user
      POSTGRES_PASSWORD: campusmaster_password
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data
    networks:
      - campusmaster-network
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U campusmaster_user -d campusmaster_db"]
      interval: 10s
      timeout: 5s
      retries: 5

  backend:
    build: .
    container_name: campusmaster-backend
    ports:
      - "8080:8080"
    depends_on:
      postgres:
        condition: service_healthy
    environment:
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/campusmaster_db
      SPRING_DATASOURCE_USERNAME: campusmaster_user
      SPRING_DATASOURCE_PASSWORD: campusmaster_password
    networks:
      - campusmaster-network
    restart: unless-stopped

volumes:
  postgres_data:

networks:
  campusmaster-network:
    driver: bridge
```

### Étape 3 : Construire et lancer

```bash
# Compiler le projet
mvn clean package -DskipTests

# Lancer avec Docker Compose
docker-compose up -d

# Voir les logs
docker-compose logs -f backend

# Arrêter
docker-compose down
```

---

## ☁️ Déploiement sur Cloud

### Option A : Railway

1. Créer un compte sur https://railway.app
2. Connecter votre repository GitHub
3. Créer un nouveau projet
4. Ajouter PostgreSQL depuis le catalogue
5. Ajouter votre service backend
6. Configurer les variables d'environnement :
   ```
   SPRING_DATASOURCE_URL=postgresql://...
   SPRING_DATASOURCE_USERNAME=...
   SPRING_DATASOURCE_PASSWORD=...
   ```
7. Déployer

### Option B : Render

1. Créer un compte sur https://render.com
2. Créer une base PostgreSQL
3. Créer un Web Service
4. Configurer :
   - Build Command : `mvn clean package -DskipTests`
   - Start Command : `java -jar target/campusmaster-1.0.0.jar`
5. Ajouter les variables d'environnement
6. Déployer

### Option C : Heroku

```bash
# Installer Heroku CLI
curl https://cli-assets.heroku.com/install.sh | sh

# Login
heroku login

# Créer l'application
heroku create campusmaster-app

# Ajouter PostgreSQL
heroku addons:create heroku-postgresql:hobby-dev

# Déployer
git push heroku main

# Voir les logs
heroku logs --tail
```

---

## 🔍 Vérification du Déploiement

### Tester l'API

```bash
# Health check
curl http://votre-domaine.com:8080/actuator/health

# Test inscription
curl -X POST http://votre-domaine.com:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "password": "password123",
    "firstName": "Test",
    "lastName": "User",
    "role": "ROLE_STUDENT",
    "studentNumber": "M2-2024-001",
    "department": "Informatique",
    "level": "Master 2"
  }'

# Swagger UI
http://votre-domaine.com:8080/swagger-ui.html
```

---

## 🛠️ Maintenance

### Mise à jour de l'application

```bash
# Arrêter le service
systemctl stop campusmaster

# Mise à jour du code
cd /opt/campusmaster
git pull
mvn clean package -DskipTests

# Redémarrer
systemctl start campusmaster
```

### Sauvegarde de la base de données

```bash
# Backup
pg_dump -U campusmaster_user -d campusmaster_db > backup_$(date +%Y%m%d).sql

# Restore
psql -U campusmaster_user -d campusmaster_db < backup_20240115.sql
```

### Logs

```bash
# Voir les logs du service
journalctl -u campusmaster -f

# Logs de l'application
tail -f /opt/campusmaster/logs/spring.log
```

---

## 🔐 Sécurité Production

### Checklist

- [ ] Changer la clé JWT secrète
- [ ] Utiliser des mots de passe forts pour PostgreSQL
- [ ] Activer SSL/HTTPS avec Let's Encrypt
- [ ] Configurer le pare-feu (UFW)
- [ ] Désactiver l'accès root SSH
- [ ] Configurer fail2ban
- [ ] Mettre à jour régulièrement le système
- [ ] Sauvegarder la base de données régulièrement
- [ ] Limiter les connexions PostgreSQL
- [ ] Utiliser des variables d'environnement pour les secrets

### Variables d'environnement (Production)

```bash
export JWT_SECRET_KEY=VotreCleSecreteTresLongueEtSecurisee
export DB_PASSWORD=MotDePasseTresSecurise
export SPRING_PROFILES_ACTIVE=production
```

---

## 📞 Support

En cas de problème :
1. Vérifier les logs : `journalctl -u campusmaster -n 100`
2. Vérifier PostgreSQL : `systemctl status postgresql`
3. Tester la connexion DB : `psql -U campusmaster_user -d campusmaster_db`
4. Vérifier le port : `netstat -tuln | grep 8080`

Pour plus d'aide, consultez la documentation complète dans le README.md
