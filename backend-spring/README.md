# Note Collab Suite - Backend API

API REST pour la gestion de notes collaboratives avec Spring Boot 3.

## 🛠️ Stack Technique

- **Java 17+**
- **Spring Boot 3.2.0**
- **Spring Security** (JWT)
- **Spring Data JPA**
- **PostgreSQL**
- **Lombok**
- **MapStruct**
- **OpenAPI/Swagger**
- **Maven**

## 📋 Prérequis

Avant de démarrer, assurez-vous d'avoir :

- ✅ Java 17 ou supérieur installé
- ✅ Maven 3.6+ installé
- ✅ PostgreSQL 12+ installé et en cours d'exécution
- ✅ Une base de données `notes_db` créée

### Créer la base de données

```sql
CREATE DATABASE notes_db;
```

## 🚀 Démarrage du projet

### 1. Installer les dépendances

```bash
mvn clean install
```

### 2. Configurer la base de données

Modifiez `src/main/resources/application.properties` si nécessaire :

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/notes_db
spring.datasource.username=postgres
spring.datasource.password=postgres
```

### 3. Lancer l'application

```bash
mvn spring-boot:run
```

L'API sera accessible sur : **http://localhost:8080**


## 🏗️ Structure du projet

```
backend-spring/
├── src/
│   ├── main/
│   │   ├── java/com/cbxgroup/notecollab/
│   │   │   ├── config/          # Configurations (Security, JWT, Swagger)
│   │   │   ├── controller/      # Controllers REST (API endpoints)
│   │   │   ├── dto/             # Data Transfer Objects
│   │   │   ├── entity/          # Entités JPA (modèles de données)
│   │   │   ├── exception/       # Gestion des exceptions personnalisées
│   │   │   ├── repository/      # Repositories JPA (accès BDD)
│   │   │   ├── security/        # JWT, filters, UserDetailsService
│   │   │   ├── service/         # Services métier (logique applicative)
│   │   │   ├── specification/   # Spécifications JPA (requêtes dynamiques)
│   │   │   └── NoteCollabSuiteApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/                    # Tests unitaires et d'intégration
│       └── java/com/cbxgroup/notecollab/
│           ├── controller/      # Tests des controllers
│           └── service/         # Tests des services
└── pom.xml
```

## 🔧 Commandes utiles

```bash
# Compiler le projet
mvn compile

# Lancer les tests
mvn test

# Créer un package JAR
mvn package

# Nettoyer et installer
mvn clean install
```

## 📝 Notes

- Les tables de la base de données sont créées automatiquement grâce à `spring.jpa.hibernate.ddl-auto=update`
- La clé secrète JWT dans `application.properties` doit être changée en production
- Les logs SQL sont activés pour le développement (`spring.jpa.show-sql=true`)
