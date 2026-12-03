# 🤖 ShopAssist AI

[![GitHub](https://img.shields.io/badge/GitHub-Mohamedhamed--ibnhadjmohamed%2Fshopassist--ai-181717?logo=github)](https://github.com/Mohamedhamed-ibnhadjmohamed/shopassist-ai)

> **Assistant e-commerce intelligent** pour la gestion d'un catalogue et le support client, développé pour la *Boutique Polytechnique Sousse*.

ShopAssist AI combine un **backend IA** (Spring Boot + Spring AI), un **serveur d'outils MCP** et une **interface de chat Angular**. L'assistant répond aux questions sur les produits, calcule des statistiques du catalogue, crée des produits et répond aux questions documentaires (garantie, livraison, retour, CGV) grâce à un pipeline **RAG**.

---

## 🏗️ Architecture

```
┌─────────────────────────┐        HTTP /chat        ┌──────────────────────────────┐
│  assistant-boutique     │ ───────────────────────▶ │  Gestion_Catalogue           │
│  (Angular 17)           │  proxy :4200 → :8081     │  (Spring Boot + Spring AI)   │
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
| `Gestion_Catalogue/` | Java 17+ · Spring Boot 4 · Spring AI · JPA · MySQL | API REST (`/product`, `/categorie`), agent conversationnel (`/chat`), assistant RAG (`/naive-rag`, alias `/rag-naif`) |
| `Gestion_Catalogue/mcp-server/` | Spring Boot · Spring AI MCP | Serveur MCP (port `9090`) exposant les outils produits au backend |
| `assistant-boutique/` | Angular 17 · Bootstrap 5 · marked · DOMPurify | Interface complète : Assistant (chat MCP/RAG), Produits, Catégories |

### Pages Angular

| Route | Rôle |
|---|---|
| `/assistant` | Chat à deux modes : agent catalogue (`/chat`, MCP) ou documents/RAG (`/naive-rag`) |
| `/produits` | Liste, recherche, création, modification et suppression des produits (`/product`) |
| `/categories` | Liste, création, modification et suppression des catégories (`/categorie`) |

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
$env:GEMINI_API_KEY="votre-cle-gemini"
```

```bash
# Bash
export GEMINI_API_KEY="votre-cle-gemini"
```

> `GOOGLE_GENAI_API_KEY` reste accepté en secours, mais le nom attendu par le TP4 est `GEMINI_API_KEY`.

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

- Chat : **Google Gemini** `gemini-3.5-flash-lite` (`spring.ai.model.chat=google-genai`)
- Embeddings : **Ollama** `nomic-embed-text` (`spring.ai.model.embedding=ollama`)

Pour un fonctionnement 100 % local (sans clé Gemini), il est possible de basculer le chat sur Ollama :

```powershell
# PowerShell
$env:SPRING_AI_MODEL_CHAT = "ollama"
$env:SPRING_AI_OLLAMA_CHAT_OPTIONS_MODEL = "llama3.1:8b"
.\mvnw.cmd spring-boot:run
```

```bash
# Bash
export SPRING_AI_MODEL_CHAT=ollama
export SPRING_AI_OLLAMA_CHAT_OPTIONS_MODEL=llama3.1:8b
./mvnw spring-boot:run
```

> Utiliser le tag exact installé (`llama3.1:8b`, pas `llama3.1`).

---

## ▶️ Lancer le projet

### 1) Serveur MCP (port 9090)

```bash
cd Gestion_Catalogue/mcp-server
./mvnw spring-boot:run
```

### 2) Backend principal (port 8081 par défaut)

```bash
cd Gestion_Catalogue
./mvnw spring-boot:run
# ou avec le profil local :
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

Le port est paramétrable avec `SERVER_PORT`. Le PDF attend `8080` ; sur ce poste, `8080` est occupé par Apache/httpd, d'où le défaut `8081`.

```powershell
# Se conformer au PDF après avoir libéré le port 8080
$env:SERVER_PORT = "8080"
```

> **JDK** : utiliser Java 17+ (JDK 21 recommandé). Le JDK 8 installé par défaut ne compile pas le projet.

### 3) Frontend Angular (port 4200)

```bash
cd assistant-boutique
npm install
npm start
```

Ouvrir <http://localhost:4200>. Le proxy Angular (`proxy.conf.json`) redirige `/chat`, `/naive-rag`, `/rag-naif`, `/product` et `/categorie/**` vers `http://localhost:8081`. Le motif `/categorie/**` évite de confondre la route frontend `/categories` avec l'API `/categorie`.

---

## 🔌 Endpoints principaux

| Méthode | Endpoint | Description |
|---|---|---|
| `GET` | `/chat?request=...` | Agent conversationnel (outils + mémoire) |
| `GET` | `/naive-rag?question=...` | Assistant RAG basé sur les documents (alias `/rag-naif`) |
| `GET` | `/product/all` | Liste des produits |
| `GET` | `/product/{id}` | Produit par id |
| `GET` | `/product/search?mc=...` | Recherche par mot-clé |
| `POST` | `/product` | Créer un produit |
| `PUT` | `/product/update/{id}` | Modifier un produit |
| `DELETE` | `/product/{id}` | Supprimer un produit |
| `GET/POST/PUT/DELETE` | `/categorie/...` | Gestion des catégories |

Documentation Swagger : <http://localhost:8081/swagger-ui/index.html>

---

## 🧪 Validation TP4

Le rapport complet est disponible dans [`RAPPORT_TP4.md`](RAPPORT_TP4.md). Il contient la grille des 7 catégories de questions, les protocoles des expériences et les commandes de reproduction.

Pour générer les réponses observées automatiquement :

```powershell
# Services démarrés (MySQL, Ollama, MCP, backend)
.\scripts\validation-tp4.ps1 -BaseUrl 'http://localhost:8081'
```

Le script écrit `RAPPORT_TP4_RESULTATS.md`. Les colonnes « Verdict » restent à compléter manuellement.

Une première exécution locale (Ollama `llama3.1:8b`, sans clé Gemini, `topK=5`) a donné 3 réponses pleinement correctes, 1 partielle et 3 incorrectes. Après renforcement du prompt, raccourci de salutation et passage à `topK=10`, le résultat est **5 correctes, 1 partielle et 1 incorrecte** (données personnelles : article 8 sous le seuil de similarité). L'analyse détaillée et les pistes d'amélioration sont dans [`RAPPORT_TP4.md`](RAPPORT_TP4.md).

---

## 🔒 Sécurité

- La clé API Gemini est chargée via `GEMINI_API_KEY` ou `application-local.properties` (ignoré par Git).
- Les réponses Markdown du LLM sont nettoyées avec **DOMPurify** avant insertion dans le DOM.
- Ne committez jamais de fichier `.env`, `application-local.properties`, clé privée ou token.
- ⚠️ Une clé a été exposée dans l'historique Git avant nettoyage : la révoquer et en générer une nouvelle dans Google AI Studio.

---

## 📝 Notes

- L'ancienne démo statique `index.html` a été supprimée : l'application Angular `assistant-boutique` est l'unique frontend.
- Le RAG utilise un `SimpleVectorStore` en mémoire : les documents sont ré-ingérés à chaque démarrage.
- Un **jeu de données de démonstration** est inséré au premier démarrage si la base est vide (catégories Informatique/Audio/Accessoires, clavier mécanique Logitech 280 DT, etc.). Il est idempotent.
- Projet pédagogique (TP) — Polytechnique Sousse.
