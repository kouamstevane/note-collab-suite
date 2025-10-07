# 🐳 Configuration Docker

Ce dossier contient la configuration Docker pour **Note Collab Suite**.

## 📁 Fichiers

- **`docker-compose.yml`** : Orchestration des services (PostgreSQL, API Spring Boot, Frontend React+Nginx)

## 🚀 Utilisation

**Ne lancez PAS les commandes depuis ce dossier !**

Utilisez les scripts PowerShell à la racine du projet :

```powershell
# À la racine du projet
.\start-prod.ps1    # Mode production
.\start-dev.ps1     # Mode développement
.\stop.ps1          # Arrêter les services
```

## 🏗️ Architecture

```
Services Docker :
┌─────────────────────────────────────────────┐
│ PostgreSQL (db)    → Port 5432              │
│ Spring Boot (api)  → Port 8080              │
│ React+Nginx (web)  → Port 8081              │
└─────────────────────────────────────────────┘
```
