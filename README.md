# ShopAssist AI

[![GitHub](https://img.shields.io/badge/GitHub-Mohamedhamed--ibnhadjmohamed%2Fshopassist--ai-181717?logo=github)](https://github.com/Mohamedhamed-ibnhadjmohamed/shopassist-ai)

> **Assistant e-commerce intelligent** pour la gestion d'un catalogue et le support client, developpe pour la *Boutique Polytechnique Sousse*.

ShopAssist AI combine un **backend IA** (Spring Boot + Spring AI), deux **serveurs MCP** (produits + documents RAG) et une **interface Angular**. L'assistant repond aux questions sur les produits, calcule des statistiques, cree des produits et repond aux questions documentaires (garantie, livraison, retour, CGV) via un outil MCP de recherche documentaire.

---

## Architecture

```
┌─────────────────────────┐      HTTP /chat, /naive-rag      ┌──────────────────────────────┐
│  assistant-boutique     │ ───────────────────────────────▶ │  Gestion_Catalogue           │
│  (Angular 17)           │  proxy :4200 -> :8081            │  (Spring Boot + Spring AI)   │
│  Chat UI Markdown       │ ◀─────────────────────────────── │  Agent + client MCP          │
└─────────────────────────┘                                  └───────┬──────────────┬───────┘
                                                                     │ MCP          │ MCP
                                                                     ▼              ▼
                                                    ┌────────────────────┐  ┌────────────────────────┐
                                                    │ mcp-server (:9090) │  │ mcp-rag-verver (:9091) │
                                                    │ Outils produits    │  │ RAG documents (Ollama) │
                                                    └─────────┬──────────┘  └────────────────────────┘
                                                              │
                                                    ┌─────────▼──────────┐
                                                    │ MySQL gestionCatalogue │
                                                    └────────────────────┘
```

---

## Modules

| Dossier | Technologie | Role |
|---|---|---|
| `Gestion_Catalogue/` | Java 17+ · Spring Boot 4.1 · Spring AI · JPA · MySQL | API REST (`/product`, `/categorie`), agent conversationnel (`/chat?request=...&conversationId=...`), assistant documentaire (`/naive-rag`, alias `/rag-naif`) |
| `Gestion_Catalogue/mcp-server/` | Spring Boot · Spring AI MCP | Serveur MCP (port `9090`) exposant les outils produits |
| `Gestion_Catalogue/mcp-rag-verver/` | Spring Boot · Spring AI MCP · Ollama | Serveur MCP RAG (port `9091`) exposant `searchKnowledgeBase` sur les documents de la boutique |
| `assistant-boutique/` | Angular 17 · Bootstrap 5 · marked · DOMPurify | Interface : Assistant (chat MCP/RAG), Produits, Categories |

### Outils MCP exposes

**mcp-server (produits)** : `getProducts`, `getProduct`, `getCatalogueStatistics`, `createProduct`.

**mcp-rag-verver (documents)** : `searchKnowledgeBase` (recherche vectorielle dans `garantie.txt`, `livraison.txt`, `retour.txt`, `cgv.pdf`).

### Pages Angular

| Route | Role |
|---|---|
| `/assistant` | Chat a deux modes : agent catalogue (`/chat`, outils MCP + memoire par conversation) ou documents/RAG (`/naive-rag`) |
| `/produits` | Liste, recherche, creation, modification et suppression des produits (`/product`) |
| `/categories` | Liste, creation, modification et suppression des categories (`/categorie`) |

### Fonctionnalites IA

- **MCP / function calling** : outils produits distants + outil de recherche documentaire distant.
- **Memoire de conversation** : `MessageChatMemoryAdvisor` avec `conversationId` par session cote frontend.
- **RAG documentaire** : ingestion au demarrage dans `mcp-rag-verver` (`SimpleVectorStore` en memoire, chunks 200 tokens, embeddings Ollama `nomic-embed-text`), expose via l'outil MCP `searchKnowledgeBase`.
- **Anti-hallucination** : prompts systeme stricts (reponse "Je ne sais pas" / refus hors documents).

---

## Prerequis

- **Java 17+** (JDK 21 recommande). Le JDK 8 ne compile pas le projet.
- **Node.js 18+** et npm (Angular 17)
- **MySQL** (base `gestionCatalogue`, creee automatiquement)
- **Ollama** avec le modele d'embeddings : `ollama pull nomic-embed-text`
- Une **cle API Google Gemini** ([AI Studio](https://aistudio.google.com/apikey))

---

## Configuration

### 1. Cle API Gemini

La cle n'est **jamais** versionnee. Deux options :

**Option A - variable d'environnement (recommande)**

```powershell
# PowerShell
$env:GEMINI_API_KEY="votre-cle-gemini"
```

```bash
# Bash
export GEMINI_API_KEY="votre-cle-gemini"
```

> `GOOGLE_GENAI_API_KEY` reste accepte en secours.

**Option B - fichier local ignore par Git (hors jar)**

Creer `Gestion_Catalogue/application-local.properties` (a la racine du module backend, **pas** dans `src/main/resources`) :

```properties
spring.ai.google.genai.api-key=VOTRE_CLE
```

Ce fichier est importe automatiquement par `spring.config.import=optional:file:./application-local.properties` et reste hors du jar package.

### 2. Base de donnees

Configuree dans `Gestion_Catalogue/src/main/resources/application.properties` :

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/gestionCatalogue?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=
```

### 3. Modeles

- Chat : **Google Gemini** `gemini-3.5-flash-lite` (`spring.ai.model.chat=google-genai`)
- Embeddings RAG : **Ollama** `nomic-embed-text` (dans `mcp-rag-verver`)

### 4. Ports

| Service | Port par defaut | Variable |
|---|---:|---|
| Backend | 8081 | `SERVER_PORT` |
| MCP produits | 9090 | `server.port` |
| MCP RAG | 9091 | `server.port` |
| Frontend Angular | 4200 | `ng serve` |

> Sur certains postes, le port 8080 est occupe (Apache/httpd). Pour se conformer au PDF : liberer 8080 puis lancer avec `SERVER_PORT=8080`.

---

## Lancer le projet

Lancer les services dans cet ordre :

### 1) MySQL + Ollama

```bash
ollama serve
ollama pull nomic-embed-text
```

### 2) Serveur MCP produits (port 9090)

```bash
cd Gestion_Catalogue/mcp-server
./mvnw spring-boot:run
```

### 3) Serveur MCP RAG (port 9091)

```bash
cd Gestion_Catalogue/mcp-rag-verver
./mvnw spring-boot:run
```

### 4) Backend principal (port 8081 par defaut)

```bash
cd Gestion_Catalogue
./mvnw spring-boot:run
```

> **JDK** : utiliser Java 17+ (JDK 21 recommande). Sous Windows, si `JAVA_HOME` pointe sur JDK 8 :
> ` $env:JAVA_HOME='C:\Program Files\Java\jdk-21' `

### 5) Frontend Angular (port 4200)

```bash
cd assistant-boutique
npm install
npm start
```

Ouvrir <http://localhost:4200>. Le proxy Angular (`proxy.conf.json`) redirige `/chat`, `/naive-rag`, `/rag-naif`, `/product` et `/categorie/**` vers `http://localhost:8081`.

---

## Endpoints principaux

| Methode | Endpoint | Description |
|---|---|---|
| `GET` | `/chat?request=...&conversationId=...` | Agent conversationnel (outils MCP + memoire par conversation) |
| `GET` | `/naive-rag?question=...` | Assistant RAG documentaire (via MCP `searchKnowledgeBase`) |
| `GET` | `/product/all` | Liste des produits |
| `GET` | `/product/{id}` | Produit par id |
| `GET` | `/product/search?mc=...` | Recherche par mot-cle |
| `POST` | `/product` | Creer un produit |
| `PUT` | `/product/update/{id}` | Modifier un produit |
| `DELETE` | `/product/{id}` | Supprimer un produit |
| `GET/POST/PUT/DELETE` | `/categorie/...` | Gestion des categories |

Documentation Swagger : <http://localhost:8081/swagger-ui/index.html>

---

## Validation TP4

Le rapport est disponible dans [`RAPPORT_TP4.md`](RAPPORT_TP4.md).

Pour generer les reponses observees automatiquement :

```powershell
# Services demarres (MySQL, Ollama, mcp-server, mcp-rag-verver, backend)
.\scripts\validation-tp4.ps1 -BaseUrl 'http://localhost:8081'
```

Le script ecrit `RAPPORT_TP4_RESULTATS.md`. Les verdicts de pertinence restent a completer manuellement.

---

## Securite

- La cle API Gemini est chargee via `GEMINI_API_KEY` ou `application-local.properties` (ignore par Git, hors `src/main/resources`).
- Les reponses Markdown du LLM sont nettoyees avec **DOMPurify** avant insertion dans le DOM.
- Ne committez jamais de fichier `.env`, `application-local.properties`, cle privee ou token.

---

## Notes

- Le RAG utilise un `SimpleVectorStore` en memoire dans `mcp-rag-verver` : les documents sont re-ingestes a chaque demarrage.
- Un jeu de donnees de demonstration est insere au premier demarrage si la base est vide (idempotent).
- Projet pedagogique (TP) - Polytechnique Sousse.
