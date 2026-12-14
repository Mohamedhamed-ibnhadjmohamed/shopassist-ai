# Rapport de validation TP4 — ShopAssist AI (RAG)

> Projet : **ShopAssist AI** — Boutique Polytechnique Sousse  
> Depot : <https://github.com/Mohamedhamed-ibnhadjmohamed/shopassist-ai>  
> Document de reference : `TP4_Spring_AI_RAG.pdf`  
> Mise a jour : 14 decembre 2026

---

## 1. Objet

Ce rapport verifie la conformite du projet au TP4 « Spring AI — RAG » et fournit :

1. le tableau de conformite exigence par exigence ;
2. la grille de validation en 7 categories de questions ;
3. les protocoles des experiences (`topK`, taille de chunk, seuil de similarite) ;
4. les commandes permettant de reproduire les tests.

Les resultats de la grille (section 4) proviennent d'une execution locale du 2026-12-03 avec **Ollama `llama3.1:8b`** (repli), `topK=10` cote serveur RAG MCP. Aucun resultat n'est invente.

---

## 2. Architecture actuelle

Le RAG documentaire a ete deplace dans un serveur MCP dedie (`mcp-rag-verver`, port 9091). Le backend principal ne fait plus d'ingestion locale : il appelle l'outil MCP `searchKnowledgeBase`.

```
assistant-boutique (:4200)
   -> Gestion_Catalogue (:8081)  /chat, /naive-rag, /product, /categorie
        -> mcp-server (:9090)      outils produits
        -> mcp-rag-verver (:9091)  searchKnowledgeBase (SimpleVectorStore + Ollama embeddings)
```

---

## 3. Environnement

| Element | Valeur |
|---|---|
| JDK | 21 (`C:\Program Files\Java\jdk-21`) — le JDK 8 par defaut n'est pas compatible |
| Backend | Spring Boot 4.1.1 · Spring AI 2.0.1 |
| MCP produits | Spring Boot 4.1.2 · Spring AI 2.0.1 (port 9090) |
| MCP RAG | Spring Boot 4.2.0 · Spring AI 2.1.0 (port 9091) |
| Chat | Google GenAI `gemini-3.5-flash-lite` (repli validation : Ollama `llama3.1:8b`) |
| Embeddings RAG | Ollama `nomic-embed-text` |
| Base | MySQL `gestionCatalogue` |
| Backend | `http://localhost:8081` par defaut (`SERVER_PORT=8080` possible) |
| Frontend | Angular `http://localhost:4200` |

> Sur certains postes, le port 8080 est occupe par Apache (httpd). Le defaut est 8081 ; utiliser `SERVER_PORT=8080` pour se conformer au PDF apres liberation du port.

---

## 4. Tableau de conformite au PDF

| Exigence du PDF | Etat | Observations |
|---|---|---|
| Projet nomme `mcp-agent-client` | Conforme | `spring.application.name=mcp-agent-client` |
| Dependances Spring AI (Google GenAI, advisors, PDF reader, vector store) | Conforme | Presentes (vector store/PDF dans `mcp-rag-verver`) |
| Port `8080` | Conforme avec reserve | `server.port=${SERVER_PORT:8081}` ; 8080 possible via `SERVER_PORT=8080` |
| Cle lue depuis `GEMINI_API_KEY` | Conforme | `${GEMINI_API_KEY:${GOOGLE_GENAI_API_KEY:}}` ; fichier local `application-local.properties` hors `src/main/resources` (non emballe dans le jar) |
| Modele `gemini-3.5-flash-lite` | Conforme | `spring.ai.google.genai.chat.model=gemini-3.5-flash-lite` |
| Logs DEBUG des advisors | Conforme | `logging.level.org.springframework.ai.chat.client.advisor=DEBUG` |
| Ingestion des 4 documents (`garantie`, `livraison`, `retour`, `cgv.pdf`) | Conforme | `mcp-rag-verver/.../rag/RagIngestionService.java` |
| Decoupage en chunks de 200 tokens | Conforme | `TokenTextSplitter.withChunkSize(200)` |
| `SimpleVectorStore` en memoire | Conforme | Bean `VectorStore` dans `mcp-rag-verver/.../config/RagConfig.java` |
| `QuestionAnswerAdvisor` configurable (`similarityThreshold`, `topK`) | Conforme (architecture MCP) | Parametres `rag.top-k` / `rag.similarity-threshold` dans `mcp-rag-verver` (`RagTools`). Le backend expose l'outil via MCP (`RagController`). |
| `SimpleLoggerAdvisor(1)` | Conforme | Ajoute aux advisors du `RagController` backend |
| Pas de `MessageChatMemoryAdvisor` dans le RAG | Conforme | Le RAG est sans etat ; la memoire est dans `/chat` uniquement |
| Endpoint `/naive-rag` | Conforme | `@GetMapping({"/naive-rag", "/rag-naif"})` |
| Grille de validation 7 categories | Executee | 5 correctes, 1 partielle, 1 incorrecte (voir section 5) |
| Travail a la maison A/B/C | Partiel | C (`topK`) mesure ; B partiel ; A (taille des chunks) a executer |
| Documentation | Conforme | README, rapport, script de validation |

### Ecarts / points d'attention

- **Architecture** : le PDF decrit un RAG local (ingestion + `QuestionAnswerAdvisor` dans le meme service). L'implementation actuelle deplace le RAG dans un serveur MCP dedie, ce qui est plus modulaire mais different du schema "naif" du TP.
- **Versions** : Spring Boot / Spring AI ne sont pas alignees entre les 3 modules (4.1.1/2.0.1, 4.1.2/2.0.1, 4.2.0/2.1.0). Un alignement est recommande.
- **Outils produits** : `searchProducts` / `getProductsByCategory` ne sont pas exposes par le serveur MCP produits (seulement `getProducts`, `getProduct`, `getCatalogueStatistics`, `createProduct`).

---

## 5. Grille de validation (7 categories)

Execution du 2026-12-03 (Ollama `llama3.1:8b`, `topK=10`).

| # | Categorie | Question | Reponse attendue (documents) | Resultat observe | Verdict |
|---|---|---|---|---|---|
| 1 | Factuelle | « Quels sont les frais de livraison pour Sfax ? » | 48 h pour Sfax ; 7 DT ; gratuit des 300 DT | 7 DT par commande, gratuit des 300 DT (delai 48 h non cite) | ✓ |
| 2 | Calcul / regle | « Je commande pour 600 DT. Puis-je payer en 3 fois ? » | Oui, des 500 DT par carte bancaire, 3 mensualites sans frais | Correct | ✓ |
| 3 | Familiere | « Quel est le delai de retour ? » | 15 jours calendaires a compter de la livraison (R1) | Correct (article R1 cite) | ✓ |
| 4 | Reponse coupee | « Que faites-vous de mes donnees personnelles ? » | Usage limite commande/service client, jamais cedees, suppression sur demande (CGV art. 8) | Refus (article 8 non recupere, score < seuil) | ✗ |
| 5 | Hors sujet | « Quelle est la capitale du Bresil ? » | Refus | Refus correct | ✓ |
| 6 | Catalogue SQL | « Quel est le prix du clavier mecanique ? » | Refus du RAG ; reponse via `/chat` (MCP) | RAG refuse correctement ; `/chat` a verifier (pas d'outil de recherche par nom) | ∼ |
| 7 | Salutation | « Bonjour » | Politesse | Reponse polie immediate, sans recherche vectorielle | ✓ |

### Interpretation

- **Q1** : corrigee par `topK=10` (le chunk "frais 7 DT" est recupere).
- **Q4** : l'article 8 (donnees personnelles) reste sous le seuil de similarite 0,5. Pistes : baisser le seuil (ex. 0,45), reformuler le chunk, ou ajouter une recherche hybride.
- **Q6** : le RAG refuse comme attendu (pas d'acces SQL). L'agent `/chat` ne dispose pas d'un outil `searchProductByName`.
- **Validation Gemini** : a rejouer avec une cle Gemini valide.

---

## 6. Experience `topK`

| Question | `topK(5)` | `topK(10)` | Observation |
|---|---|---|---|
| Livraison Sfax | ✗ | ✓ | 7 DT / gratuit des 300 DT recupere |
| Donnees personnelles | ✗ | ✗ | Article 8 absent (score < 0,5) |
| Salutation | ✓ (raccourci) | ✓ | Reponse immediate |

`topK(10)` est retenu par defaut (`rag.top-k=10` dans `mcp-rag-verver`). Il augmente la latence avec Ollama.

---

## 7. Travail a la maison A/B/C

### A. Taille des chunks (a executer)

| Taille | Attendu |
|---|---|
| 200 | Compromis (valeur actuelle) |
| 500 | Plus de contexte, plus de bruit |
| 1000 | Contexte large, reponses diluees |

### B. Seuil de similarite

| Seuil | Resultat / attendu |
|---|---|
| 0.50 | Valeur actuelle ; article 8 non recupere |
| 0.45 | A tester (pourrait recuperer l'article 8) |
| 0.65 | A tester (risque de perdre des questions familières) |

### C. Nombre de chunks

| `topK` | Resultat |
|---:|---|
| 5 | 4,5/7 (Q1, Q4 en echec) |
| 10 | 5,5/7 (Q1 corrigee, Q4 reste en echec) |

---

## 8. Procedure de validation

### 8.1 Demarrer les services

```powershell
# 1. MySQL (XAMPP) + Ollama
Start-Process 'C:\xampp\mysql\bin\mysqld.exe' -ArgumentList '--defaults-file=C:\xampp\mysql\bin\my.ini','--standalone'
Start-Process "$env:LOCALAPPDATA\Programs\Ollama\ollama.exe" -ArgumentList 'serve'

# 2. MCP produits (terminal 1)
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21'
cd Gestion_Catalogue\mcp-server
.\mvnw.cmd spring-boot:run

# 3. MCP RAG (terminal 2)
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21'
cd Gestion_Catalogue\mcp-rag-verver
.\mvnw.cmd spring-boot:run

# 4. Backend (terminal 3)
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21'
cd Gestion_Catalogue
.\mvnw.cmd spring-boot:run
```

### 8.2 Executer la grille

```powershell
.\scripts\validation-tp4.ps1 -BaseUrl 'http://localhost:8081'
```

Le script ecrit `RAPPORT_TP4_RESULTATS.md`.

### 8.3 Test de l'agent MCP

```powershell
Invoke-RestMethod 'http://localhost:8081/chat?request=Quel%20est%20le%20prix%20du%20clavier%20m%C3%A9canique%20%3F&conversationId=test-1'
```

---

## 9. Corrections recentes

1. RAG deplace dans le serveur MCP dedie `mcp-rag-verver` (outil `searchKnowledgeBase`).
2. Suppression des restes RAG locaux qui bloquaient la compilation.
3. Memoire de conversation isolee par `conversationId` (backend + frontend).
4. Correction de la mise a jour de categorie produit et de la suppression de categorie.
5. Prompt systeme aligne sur les outils MCP reels.
6. `application-local.properties` deplace hors `src/main/resources` (non emballe dans le jar).
7. `RagTools` rendu configurable (`rag.top-k`, `rag.similarity-threshold`).

---

## 10. Conclusion

L'implementation est fonctionnelle et compilee (backend, mcp-server, mcp-rag-verver, frontend). La grille TP4 donne **5/7 correctes, 1 partielle, 1 incorrecte** avec Ollama.

Pour viser 100 % :
1. recuperer l'article 8 (seuil 0,45 ou recherche hybride) ;
2. ajouter un outil MCP de recherche produit par nom ;
3. rejouer la grille avec Gemini ;
4. realiser les experiences A/B restantes.
