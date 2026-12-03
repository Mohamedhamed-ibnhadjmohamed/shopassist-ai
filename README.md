# 🤖 ShopAssist AI

[![GitHub](https://img.shields.io/badge/GitHub-Mohamedhamed--ibnhadjmohamed%2Fshopassist--ai-181717?logo=github)](https://github.com/Mohamedhamed-ibnhadjmohamed/shopassist-ai)

> **Assistant e-commerce intelligent** pour la gestion d'un catalogue et le support client, développé pour la *Boutique Polytechnique Sousse*.

ShopAssist AI combine un **backend IA** (Spring Boot + Spring AI), un **serveur d'outils MCP** et une **interface de chat Angular**. L'assistant répond aux questions sur les produits, calcule des statistiques du catalogue, crée des produits et répond aux questions documentaires (garantie, livraison, retour, CGV) grâce à un pipeline **RAG**.

---

## 🏗️ Architecture

```
┌─────────────────────────┐        HTTP /chat        ┌──────────────────────────────┐
│  assistant-boutique     │ ───────────────────────▶ │  Gestion_Catalogue           │
│  (Angular 17)           │  proxy :8080 → :8081     │  (Spring Boot + Spring AI)   │
│  Chat UI Markdown       │ ◀─────────────────────── │  REST + RAG + Agent IA       │
└─────────────────────────┘                          └──────────────┬───────────────┘
                                                                     │ MCP (HTTP)
                                                                     ▼
                                                     ┌──────────────────────────────┐
                                                     │  mcp-server (:9090)          │
                                                     │  Outils produits (MCP)       │
                                                     └──────────────┬───────────────┘
                                                                    │
                                                     ┌──────────────▼───────────────┐
                                                     │  MySQL  gestionCatalogue     │
                                                     └──────────────────────────────┘
```

---

## 📦 Modules

| Dossier | Technologie | Rôle |
|---|---|---|
| `Gestion_Catalogue/` | Java 17 · Spring Boot 4 · Spring AI · JPA · MySQL | API REST (`/product`, `/categorie`), agent conversationnel (`/chat`), assistant RAG (`/rag-naif`) |
| `Gestion_Catalogue/mcp-server/` | Spring Boot · Spring AI MCP | Serveur MCP (port `9090`) exposant les outils produits au backend |
| `assistant-boutique/` | Angular 17 · Bootstrap 5 · marked · DOMPurify | Interface de chat (rendu Markdown sécurisé) |
| `index.html` | HTML/JS statique | Ancienne démo statique du chat (endpoint historique `/agent`) |

### Fonctionnalités IA

- **Function calling / MCP** : lister les produits, rechercher un produit par id, statistiques du catalogue (total, prix moyen, min/max), créer un produit.
- **Mémoire de conversation** : `MessageChatMemoryAdvisor`.
- **RAG documentaire** : ingestion des fichiers `docs/garantie.txt`, `docs/livraison.txt`, `docs/retour.txt`, `docs/cgv.pdf` dans un `SimpleVectorStore`, puis `QuestionAnswerAdvisor`.
- **Anti-hallucination** : prompts système stricts (réponse « Je ne sais pas » hors catalogue, réponses basées uniquement sur le contexte RAG).

---

## 📥 Clonage

```bash
git clone https://github.com/Mohamedhamed-ibnhadjmohamed/shopassist-ai.git
cd shopassist-ai
```

## ✅ Prérequis

- **Java 17+** et Maven (ou le wrapper `mvnw`)
- **Node.js 18+** et npm (Angular 17)
- **MySQL** (base `gestionCatalogue`, créée automatiquement)
- **Ollama** avec le modèle d'embeddings : `ollama pull nomic-embed-text`
- Une **clé API Google Gemini** ([AI Studio](https://aistudio.google.com/apikey))

---

## ⚙️ Configuration

### 1. Clé API Gemini

La clé n'est **jamais** versionnée. Deux options :

**Option A — variable d'environnement (recommandé)**

```powershell
# PowerShell
$env:GOOGLE_GENAI_API_KEY="votre-cle-gemini"
```

```bash
# Bash
export GOOGLE_GENAI_API_KEY="votre-cle-gemini"
```

**Option B — fichier local ignoré par Git**

Créer `Gestion_Catalogue/src/main/resources/application-local.properties` :

```properties
spring.ai.google.genai.api-key=VOTRE_CLE
```

puis lancer avec le profil `local` :

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

### 2. Base de données

Configurée dans `Gestion_Catalogue/src/main/resources/application.properties` :

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/gestionCatalogue?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=
```

Adaptez l'utilisateur / le mot de passe à votre installation MySQL.

### 3. Modèles

- Chat : **Google Gemini** (`spring.ai.model.chat=google-genai`)
- Embeddings : **Ollama** `nomic-embed-text` (`spring.ai.model.embedding=ollama`)

---

## ▶️ Lancer le projet

### 1) Serveur MCP (port 9090)

```bash
cd Gestion_Catalogue/mcp-server
./mvnw spring-boot:run
```

### 2) Backend principal (port 8081)

```bash
cd Gestion_Catalogue
./mvnw spring-boot:run
# ou avec le profil local :
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

### 3) Frontend Angular (port 4200)

```bash
cd assistant-boutique
npm install
npm start
```

Ouvrir <http://localhost:4200>. Le proxy Angular (`proxy.conf.json`) redirige `/chat`, `/product`, `/categorie` vers `http://localhost:8081`.

---

## 🔌 Endpoints principaux

| Méthode | Endpoint | Description |
|---|---|---|
| `GET` | `/chat?request=...` | Agent conversationnel (outils + mémoire) |
| `GET` | `/rag-naif?question=...` | Assistant RAG basé sur les documents |
| `GET` | `/product/all` | Liste des produits |
| `GET` | `/product/{id}` | Produit par id |
| `GET` | `/product/search?mc=...` | Recherche par mot-clé |
| `POST` | `/product` | Créer un produit |
| `PUT` | `/product/update/{id}` | Modifier un produit |
| `DELETE` | `/product/{id}` | Supprimer un produit |
| `GET/POST/PUT/DELETE` | `/categorie/...` | Gestion des catégories |

Documentation Swagger : <http://localhost:8081/swagger-ui/index.html>

---

## 🔒 Sécurité

- La clé API Gemini est chargée via variable d'environnement ou `application-local.properties` (ignoré par Git).
- Les réponses Markdown du LLM sont nettoyées avec **DOMPurify** avant insertion dans le DOM.
- Ne committez jamais de fichier `.env`, `application-local.properties`, clé privée ou token.

---

## 📝 Notes

- `index.html` à la racine est une **ancienne démo statique** qui appelait `/agent` ; cet endpoint n'existe plus. Utilisez l'application Angular `assistant-boutique`.
- Le RAG utilise un `SimpleVectorStore` en mémoire : les documents sont ré-ingérés à chaque démarrage.
- Projet pédagogique (TP) — Polytechnique Sousse.
