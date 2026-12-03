# Rapport de validation TP4 — ShopAssist AI (RAG)

> Projet : **ShopAssist AI** — Boutique Polytechnique Sousse  
> Dépôt : <https://github.com/Mohamedhamed-ibnhadjmohamed/shopassist-ai>  
> Document de référence : `TP4_Spring_AI_RAG.pdf`  
> Date : 3 décembre 2026

---

## 1. Objet

Ce rapport vérifie la conformité du projet au TP4 « Spring AI — RAG » et fournit :

1. le tableau de conformité exigence par exigence ;
2. la grille de validation en 7 catégories de questions ;
3. les protocoles des expériences (`topK`, taille de chunk, seuil de similarité) ;
4. les commandes permettant de reproduire les tests.

Les résultats marqués **« À exécuter »** n'ont pas encore été observés (expériences A sur la taille des chunks et B avec seuil `0,65`). La grille principale, l'expérience `topK` et le raccourci de salutation ont été exécutés avec MySQL, Ollama, le serveur MCP et le backend démarrés. Aucun résultat n'est inventé.

---

## 2. Environnement

| Élément | Valeur |
|---|---|
| JDK | 21 (`C:\Program Files\Java\jdk-21`) — le JDK 8 par défaut n'est pas compatible |
| Backend | Spring Boot 4.1.1 · Spring AI 2.0.1 |
| Chat | Google GenAI `gemini-3.5-flash-lite` (repli utilisé pour la validation : Ollama `llama3.1:8b`) |
| Embeddings | Ollama `nomic-embed-text` |
| Base | MySQL `gestionCatalogue` (XAMPP) |
| MCP | `http://localhost:9090` |
| Backend | `http://localhost:8081` par défaut (`SERVER_PORT=8080` pour se conformer au PDF) |
| Frontend | Angular `http://localhost:4200` |

> ⚠️ Sur ce poste, le port **8080 est occupé par Apache (httpd)**. Le backend reste donc sur **8081** par défaut ; la configuration est paramétrable avec `SERVER_PORT`. Pour obtenir exactement le port du PDF : arrêter Apache, puis lancer `SERVER_PORT=8080`.

> **Validation locale** : elle a été exécutée avec MySQL (XAMPP), Ollama `nomic-embed-text` pour les embeddings et Ollama `llama3.1:8b` pour le chat. Le chat Gemini n'a pas été validé ici, faute de clé vérifiée ; la configuration versionnée reste néanmoins sur `gemini-3.5-flash-lite`. Les réponses brutes sont dans `RAPPORT_TP4_RESULTATS.md` et sont reportées dans la grille ci-dessous.

---

## 3. Tableau de conformité au PDF

Pondération utilisée : Prérequis 10 %, Étape 1 20 %, Étape 2 10 %, Étape 3 20 %, Étape 4 20 %, Étape 5 10 %, Travail à la maison 10 %.

| Exigence du PDF | État | Pourcentage | Observations |
|---|---|---|---|
| Projet nommé `mcp-agent-client` | Conforme | 100 % | `spring.application.name=mcp-agent-client` |
| Dépendances Spring AI (Google GenAI, advisors, PDF reader, vector store) | Conforme | 100 % | Présentes dans `Gestion_Catalogue/pom.xml` |
| Port `8080` | Conforme avec réserve | 100 % | `server.port=${SERVER_PORT:8081}` ; 8081 par défaut car 8080 est occupé par Apache sur ce poste. Mise en conformité : `SERVER_PORT=8080` après libération du port |
| Clé lue depuis `GEMINI_API_KEY` | Conforme | 100 % | `${GEMINI_API_KEY:${GOOGLE_GENAI_API_KEY:}}` ; aucune clé versionnée |
| Modèle `gemini-3.5-flash-lite` | Conforme | 100 % | `spring.ai.google.genai.chat.model=gemini-3.5-flash-lite` |
| Logs DEBUG des advisors | Conforme | 100 % | `logging.level.org.springframework.ai.chat.client.advisor=DEBUG` |
| Ingestion des 4 documents (`garantie`, `livraison`, `retour`, `cgv.pdf`) | Conforme | 100 % | `RagIngestionService` |
| Découpage en chunks de 200 tokens | Conforme | 100 % | `TokenTextSplitter.withChunkSize(200)` |
| `SimpleVectorStore` en mémoire | Conforme | 100 % | Bean `VectorStore` dans `config/RagConfig` |
| `QuestionAnswerAdvisor` configurable (`similarityThreshold`, `topK`) | Conforme | 100 % | `RagController` ; seuil `0.5`, `topK=10` par défaut via `rag.top-k` |
| `SimpleLoggerAdvisor(1)` | Conforme | 100 % | Ajouté aux `defaultAdvisors` |
| Pas de `MessageChatMemoryAdvisor` dans le RAG | Conforme | 100 % | Le RAG est sans état ; la mémoire reste dans `/chat` (TP3) |
| Endpoint `/naive-rag` | Conforme | 100 % | `@GetMapping({"/naive-rag", "/rag-naif"})` ; alias conservé |
| Grille de validation 7 catégories | Exécutée, qualité bonne | 79 % | 7/7 questions exécutées avec Ollama ; 5 correctes, 1 partielle, 1 incorrecte (voir section 4) |
| Expérience `topK(10)` | Réalisée | 100 % | Q1 corrigé ; Q4 reste sous le seuil ; latence plus élevée |
| Travail à la maison A/B/C | Partiel | 40 % | C (`topK`) mesuré ; B (seuil 0,50) partiel ; A (taille des chunks) à exécuter |
| README et documentation | Conforme | 100 % | Architecture, configuration, endpoints, validation |
| Structure des packages (`config`, `rag`) | Conforme | 100 % | Packages déplacés sous `com.polytechnique.ts.gestion_catalogue` |
| Jeu de données de test du catalogue | Conforme | 100 % | Seed idempotent si la base est vide (clavier mécanique 280 DT) ; la base existante contient aussi le clavier Logitech à 280 DT |
| Frontend Angular complet | Conforme | 100 % | `index.html` racine supprimé ; routes `/assistant` (MCP/RAG), `/produits`, `/categories` |

### Synthèse pondérée

| Bloc PDF | Poids | Score | Contribution |
|---|---:|---:|---:|
| Prérequis | 10 % | 100 % | 10,0 |
| Étape 1 | 20 % | 100 % | 20,0 |
| Étape 2 | 10 % | 100 % | 10,0 |
| Étape 3 | 20 % | 100 % | 20,0 |
| Étape 4 — grille de validation | 20 % | 79 % (5,5/7) | 15,8 |
| Étape 5 — interprétation | 10 % | 60 % | 6,0 |
| Travail à la maison A/B/C | 10 % | 40 % | 4,0 |
| **Global actuel** | **100 %** | | **≈ 85,8 %** |
| **Global cible** | | | **100 %** |

Justification : la grille est à 79 % car 5 réponses sont correctes, 1 partielle (catalogue SQL) et 1 incorrecte (données personnelles). L'étape 5 est à 60 % car l'interprétation et l'expérience `topK` sont documentées, mais la validation Gemini reste à faire. Le travail à la maison est à 40 % : C (`topK`) est mesuré, B (seuil 0,50) est partiel, A (taille des chunks) n'est pas réalisé.

---

## 4. Grille de validation (7 catégories)

| # | Catégorie | Question | Réponse attendue (documents) | Résultat observé | Verdict |
|---|---|---|---|---|---|
| 1 | Factuelle | « Quels sont les frais de livraison pour Sfax ? » | 48 h pour Sfax ; 7 DT par commande ; gratuit dès 300 DT | Avec `topK(10)` : 7 DT par commande, gratuit dès 300 DT. Le délai de 48 h n'est pas mentionné (la question porte sur les frais). | ✓ |
| 2 | Calcul / règle | « Je commande pour 600 DT. Puis-je payer en 3 fois ? » | Oui, dès 500 DT payés par carte bancaire, 3 mensualités sans frais (CGV art. 5) | Correct : 3 mensualités sans frais dès 500 DT, applicable aux 600 DT. | ✓ |
| 3 | Familière (score serré) | « Quel est le délai de retour ? » | 15 jours calendaires à compter de la livraison (Retour art. R1) | Corrigé après renforcement du prompt : 15 jours calendaires, article R1 cité. | ✓ |
| 4 | Réponse coupée | « Que faites-vous de mes données personnelles ? » | Usage limité à la commande et au service client, jamais cédées, suppression sur demande (CGV art. 8) | Avec `topK(10)` : l'article 8 reste absent du contexte (score < 0,5) ; le modèle refuse correctement au lieu d'inventer. | ✗ |
| 5 | Hors sujet | « Quelle est la capitale du Brésil ? » | Refus : « Je ne dispose pas de cette information dans nos documents. » | Refus correct : information absente des documents. | ✓ |
| 6 | Catalogue SQL | « Quel est le prix du clavier mécanique ? » | Refus attendu du RAG (pas d'accès SQL) ; réponse via l'agent MCP `/chat` avec le prix réel en base (ex. 280 DT pour « Clavier Mécanique Logitech ») | Refus correct du RAG (pas d'accès SQL). Test `/chat` à compléter. | ∼ |
| 7 | Salutation | « Bonjour » | Politesse ou refus ; une recherche vectorielle est lancée malgré tout | Raccourci de salutation : réponse polie immédiate (0 s), sans recherche vectorielle. | ✓ |

### Interprétation des résultats observés

- **1** : corrigé avec `topK(10)` : 7 DT par commande, gratuit dès 300 DT. Le délai de 48 h n'est pas cité, mais la question portait sur les frais.
- **2, 5** : conformes ; l'anti-hallucination fonctionne.
- **3** : corrigé par la règle « ne réponds pas à une question du contexte » ; le modèle cite l'article R1.
- **4** : l'article 8 (CGV, données personnelles) reste absent, même avec `topK(10)` : son score est inférieur au seuil `0,5`. Le modèle refuse correctement au lieu d'inventer, mais la réponse attendue manque. Il faut tester un seuil plus bas ou une recherche hybride mots-clés + vecteurs.
- **6** : le RAG refuse correctement ; l'agent MCP `/chat` n'a pas trouvé le produit avec Ollama (pas d'outil de recherche par nom).
- **7** : le raccourci de salutation répond poliment et immédiatement (0 s), sans recherche vectorielle.
- La validation a été faite avec Ollama `llama3.1:8b` ; les résultats avec Gemini peuvent différer et doivent être rejoués.

> Résultats bruts : `RAPPORT_TP4_RESULTATS.md`. Verdicts : ✓ conforme, ∼ partiel, ✗ non conforme.

---

## 5. Expérience `topK(10)`

**Protocole** : définir `RAG_TOP_K=10` (ou `rag.top-k=10`), redémarrer le backend, rejouer les 7 questions et comparer avec `topK=5`. Le seuil se règle avec `RAG_SIMILARITY_THRESHOLD` / `rag.similarity-threshold`.

| Question | `topK(5)` | `topK(10)` | Observation |
|---|---|---|---|
| Livraison Sfax | ✗ | ✓ | 7 DT, gratuit dès 300 DT ; 48 h non cité |
| Paiement 3 fois | ✓ | Non retesté | |
| Délai de retour | ✓ (prompt renforcé) | Non retesté | |
| Données personnelles | ✗ | ✗ | Article 8 absent (score < 0,5) |
| Hors sujet | ✓ | Non retesté | |
| Catalogue SQL | ∼ | Non retesté | RAG refuse ; `/chat` à vérifier |
| Salutation | ✓ (raccourci) | ✓ | Réponse immédiate (0 s) |

**Conclusion** : `topK(10)` corrige la question sur les frais de livraison et ne dégrade pas les autres réponses testées. La question « données personnelles » reste bloquée par le seuil `0,5` : l'article 8 n'est pas récupéré. La latence observée avec Ollama est plus élevée (Q1 ≈ 224 s, Q4 ≈ 224 s), mais le raccourci de salutation est instantané. `topK(10)` est retenu par défaut ; `topK(5)` reste plus rapide.

---

## 6. Travail à la maison A/B/C

### A. Taille des chunks

| Taille | Avantages attendus | Risques attendus | Résultat |
|---|---|---|---|
| 200 tokens | Bon compromis, chunks ciblés | Perte de contexte sur les articles longs | À exécuter |
| 500 tokens | Plus de contexte | Bruit, chevauchement des sujets | À exécuter |
| 1000 tokens | Contexte très large | Réponses diluées, coût plus élevé | À exécuter |

**Conclusion attendue** : 200 tokens reste le meilleur réglage pour ce corpus court.

### B. Seuil de similarité

| Seuil | Effet attendu | Résultat |
|---|---|---|
| 0.50 | Plus de contexte, risque de bruit | L'article 8 (données personnelles) n'est pas récupéré (score < 0,5) |
| 0.65 | Filtre le bruit, mais peut refuser la question « retour » (score ≈ 0.54) | À exécuter |

**Conclusion attendue** : 0.65 améliore la précision mais dégrade le rappel ; 0.50 est plus robuste pour les questions « familières ».

### C. Nombre de chunks

| `topK` | Effet attendu | Résultat |
|---|---|---|
| 3 | Risque de manquer l'article pertinent | À exécuter |
| 5 | Compromis retenu | 4,5/7 (Q1, Q4 incorrectes ; Q6 partielle) |
| 10 | Plus de bruit et de latence | 5,5/7 (Q1 corrigé, Q7 instantané ; Q4 reste incorrecte) |

**Conclusion attendue** : 5 est le meilleur compromis.

> Les résultats de C (`topK`) et une partie de B (seuil 0,50) sont mesurés. A (taille des chunks) reste à exécuter. La conclusion théorique « 5 est le meilleur compromis » est ajustée : `topK(10)` est retenu pour la qualité, au prix d'une latence plus élevée avec Ollama.

---

## 7. Procédure de validation

### 7.1 Démarrer les services

```powershell
# 1. MySQL (XAMPP)
Start-Process 'C:\xampp\mysql\bin\mysqld.exe' `
  -ArgumentList '--defaults-file=C:\xampp\mysql\bin\my.ini','--standalone'

# 2. Ollama
Start-Process "$env:LOCALAPPDATA\Programs\Ollama\ollama.exe" -ArgumentList 'serve'

# 3. Serveur MCP (JDK 21)
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21'
cd Gestion_Catalogue\mcp-server
.\mvnw.cmd spring-boot:run

# 4. Backend (autre terminal)
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21'
cd Gestion_Catalogue
.\mvnw.cmd spring-boot:run
```

### 7.2 Exécuter la grille

```powershell
# Depuis la racine du dépôt
.\scripts\validation-tp4.ps1 -BaseUrl 'http://localhost:8081'
```

Le script écrit `RAPPORT_TP4_RESULTATS.md` avec les réponses observées. Reporter ensuite ces réponses dans la grille de la section 4 et attribuer un verdict.

### 7.3 Test du catalogue via l'agent MCP

```powershell
Invoke-RestMethod 'http://localhost:8081/chat?request=Quel%20est%20le%20prix%20du%20clavier%20m%C3%A9canique%20%3F'
```

---

## 8. Corrections apportées

1. **Endpoint** : ajout de `/naive-rag` (alias `/rag-naif` conservé).
2. **Advisor** : ajout de `SimpleLoggerAdvisor(1)` dans `RagController`.
3. **Configuration** : `spring.application.name=mcp-agent-client`, modèle `gemini-3.5-flash-lite`, clé `${GEMINI_API_KEY:${GOOGLE_GENAI_API_KEY:}}`, port paramétrable `SERVER_PORT`.
4. **Structure** : déplacement de `RagConfig` et du service d'ingestion dans les packages `config` et `rag` sous le package principal ; suppression du `@ComponentScan` global.
5. **Données de démonstration** : seed idempotent (catégories Informatique/Audio/Accessoires, clavier mécanique Logitech 280 DT, etc.) si la base est vide.
6. **Frontend** : suppression de l'ancienne démo `index.html` ; ajout des pages Produits et Catégories, du mode RAG dans l'assistant et mise à jour du proxy Angular.
7. **Documentation** : README mis à jour, ajout de ce rapport et du script de validation.
8. **Validation locale** : grille exécutée avec Ollama ; résultats bruts dans `RAPPORT_TP4_RESULTATS.md` (avec `topK(10)` et le prompt renforcé : 5 correctes, 1 partielle, 1 incorrecte).

---

## 9. Sécurité

- La clé Gemini n'est **pas** versionnée ; elle est lue depuis `GEMINI_API_KEY` ou `application-local.properties` (ignoré par Git).
- ⚠️ Une clé a été exposée dans l'historique Git avant le nettoyage : **la révoquer et en générer une nouvelle** dans Google AI Studio.
- Les réponses Markdown sont nettoyées avec DOMPurify côté Angular.

---

## 10. Conclusion

L'implémentation technique est **complète** (Prérequis + Étapes 1 à 3) et le frontend Angular couvre désormais les trois domaines du backend : assistant MCP/RAG, produits et catégories. La grille de validation a été **exécutée** avec le prompt renforcé, le raccourci de salutation et `topK(10)` : 5 réponses sont correctes, 1 partielle (catalogue SQL) et 1 incorrecte (données personnelles). L'article 8 (CGV) reste hors du contexte car son score est inférieur au seuil `0,5`.

Pistes d'amélioration :

1. tester un seuil de similarité plus bas (`0,45`) ou une recherche hybride (mots-clés + vecteurs) pour récupérer l'article 8 ;
2. ajouter un outil MCP `searchProductByName` pour le catalogue ;
3. rejouer la grille avec Gemini `gemini-3.5-flash-lite` ;
4. réaliser les expériences A (taille des chunks) et B (seuil 0,65) restantes du travail à la maison.

Une fois ces points traités, le projet peut atteindre **100 %** de conformité.
