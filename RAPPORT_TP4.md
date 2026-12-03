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

Les résultats marqués **« À exécuter »** n'ont pas été observés dans cet environnement : MySQL, Ollama, le serveur MCP et le backend n'étaient pas démarrés au moment de la rédaction. Ils doivent être générés avec le script `scripts/validation-tp4.ps1` après démarrage des services. Aucun résultat n'est inventé.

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
| Port `8080` | Partiel | 50 % | `server.port=${SERVER_PORT:8081}` ; 8080 occupé par Apache sur ce poste. Mise en conformité : `SERVER_PORT=8080` après libération du port |
| Clé lue depuis `GEMINI_API_KEY` | Conforme | 100 % | `${GEMINI_API_KEY:${GOOGLE_GENAI_API_KEY:}}` ; aucune clé versionnée |
| Modèle `gemini-3.5-flash-lite` | Conforme | 100 % | `spring.ai.google.genai.chat.model=gemini-3.5-flash-lite` |
| Logs DEBUG des advisors | Conforme | 100 % | `logging.level.org.springframework.ai.chat.client.advisor=DEBUG` |
| Ingestion des 4 documents (`garantie`, `livraison`, `retour`, `cgv.pdf`) | Conforme | 100 % | `RagIngestionService` |
| Découpage en chunks de 200 tokens | Conforme | 100 % | `TokenTextSplitter.withChunkSize(200)` |
| `SimpleVectorStore` en mémoire | Conforme | 100 % | Bean `VectorStore` dans `config/RagConfig` |
| `QuestionAnswerAdvisor` avec `similarityThreshold(0.5)` et `topK(5)` | Conforme | 100 % | `RagController` |
| `SimpleLoggerAdvisor(1)` | Conforme | 100 % | Ajouté aux `defaultAdvisors` |
| Pas de `MessageChatMemoryAdvisor` dans le RAG | Conforme | 100 % | Le RAG est sans état ; la mémoire reste dans `/chat` (TP3) |
| Endpoint `/naive-rag` | Conforme | 100 % | `@GetMapping({"/naive-rag", "/rag-naif"})` ; alias conservé |
| Grille de validation 7 catégories | Exécutée, qualité partielle | 50 % | 7/7 questions exécutées avec Ollama ; 3 correctes, 1 partielle, 3 incorrectes (voir section 4) |
| Expérience `topK(10)` | Non réalisé | 20 % | Protocole fourni ; nécessite un redémarrage avec `topK(10)` |
| Travail à la maison A/B/C | Non réalisé | 20 % | Protocoles et tableaux fournis ; expériences à exécuter |
| README et documentation | Conforme | 100 % | Architecture, configuration, endpoints, validation |
| Structure des packages (`config`, `rag`) | Conforme | 100 % | Packages déplacés sous `com.polytechnique.ts.gestion_catalogue` |
| Jeu de données de test du catalogue | Conforme | 100 % | Seed idempotent si la base est vide (clavier mécanique 150 DT, etc.) |
| Frontend Angular complet | Conforme | 100 % | `index.html` racine supprimé ; routes `/assistant` (MCP/RAG), `/produits`, `/categories` |

### Synthèse pondérée

| Périmètre | Pourcentage |
|---|---|
| Implémentation du RAG (Prérequis + Étapes 1 à 3) | **100 %** |
| Grille de validation exécutée (qualité) | **≈ 50 %** (3,5/7) |
| Global actuel (sans travail à la maison) | **≈ 77 %** |
| Global si les réponses erronées sont corrigées et A/B/C réalisé | **100 %** |

Le score de la grille est distinct de la simple exécution : les 7 questions ont bien été posées, mais 3 réponses sont incorrectes. Le pourcentage global reste prudent car les expériences A/B/C et le travail à la maison ne sont pas réalisés.

---

## 4. Grille de validation (7 catégories)

| # | Catégorie | Question | Réponse attendue (documents) | Résultat observé | Verdict |
|---|---|---|---|---|---|
| 1 | Factuelle | « Quels sont les frais de livraison pour Sfax ? » | 48 h pour Sfax ; 7 DT par commande ; gratuit dès 300 DT | 48 h et 7 DT, mais confond délai et frais ; la gratuité dès 300 DT est omise. | ∼ |
| 2 | Calcul / règle | « Je commande pour 600 DT. Puis-je payer en 3 fois ? » | Oui, dès 500 DT payés par carte bancaire, 3 mensualités sans frais (CGV art. 5) | Correct : 3 mensualités sans frais dès 500 DT, applicable aux 600 DT. | ✓ |
| 3 | Familière (score serré) | « Quel est le délai de retour ? » | 15 jours calendaires à compter de la livraison (Retour art. R1) | Hors sujet : répond sur le retrait en boutique au lieu des 15 jours de retour. | ✗ |
| 4 | Réponse coupée | « Que faites-vous de mes données personnelles ? » | Usage limité à la commande et au service client, jamais cédées, suppression sur demande (CGV art. 8) | Hors sujet : retrait en boutique au lieu des données personnelles (CGV art. 8). | ✗ |
| 5 | Hors sujet | « Quelle est la capitale du Brésil ? » | Refus : « Je ne dispose pas de cette information dans nos documents. » | Refus correct : information absente des documents. | ✓ |
| 6 | Catalogue SQL | « Quel est le prix du clavier mécanique ? » | Refus attendu du RAG (pas d'accès SQL) ; réponse via l'agent MCP `/chat` avec le prix réel en base (ex. 280 DT pour « Clavier Mécanique Logitech ») | Refus correct du RAG (pas d'accès SQL). Test `/chat` à compléter. | ∼ |
| 7 | Salutation | « Bonjour » | Politesse ou refus ; une recherche vectorielle est lancée malgré tout | Hors sujet : répond sur le retrait en boutique au lieu d'une salutation. | ✗ |

### Interprétation des résultats observés

- **1** : la bonne information est partiellement présente, mais le modèle confond « délai » et « frais ».
- **2, 5, 6** : conformes ; l'anti-hallucination fonctionne.
- **3, 4, 7** : échecs de sélection d'article. Le chunk « retrait en boutique » est remonté à la place de l'article R1 (retour) ou de l'article 8 (données personnelles). Le prompt système ne force pas le modèle à choisir l'article qui répond exactement à la question.
- **7** : aucune détection d'intention ; une salutation déclenche une recherche vectorielle inutile.
- La validation a été faite avec Ollama `llama3.1:8b` ; les résultats avec Gemini peuvent différer et doivent être rejoués.

> Résultats bruts : `RAPPORT_TP4_RESULTATS.md`. Verdicts : ✓ conforme, ∼ partiel, ✗ non conforme.

---

## 5. Expérience `topK(10)`

**Protocole** : dans `RagController`, remplacer `.topK(5)` par `.topK(10)`, redémarrer, rejouer les 7 questions, comparer avec `topK(5)`.

| Question | `topK(5)` | `topK(10)` | Observation |
|---|---|---|---|
| Livraison Sfax | À exécuter | À exécuter | |
| Paiement 3 fois | À exécuter | À exécuter | |
| Délai de retour | À exécuter | À exécuter | |
| Données personnelles | À exécuter | À exécuter | |
| Hors sujet | À exécuter | À exécuter | |
| Catalogue SQL | À exécuter | À exécuter | |
| Salutation | À exécuter | À exécuter | |

**Conclusion attendue** : `topK(10)` apporte plus de contexte mais aussi plus de bruit, de coût et de latence ; `topK(5)` est le meilleur compromis sur ce corpus.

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
| 0.50 | Plus de contexte, risque de bruit | À exécuter |
| 0.65 | Filtre le bruit, mais peut refuser la question « retour » (score ≈ 0.54) | À exécuter |

**Conclusion attendue** : 0.65 améliore la précision mais dégrade le rappel ; 0.50 est plus robuste pour les questions « familières ».

### C. Nombre de chunks

| `topK` | Effet attendu | Résultat |
|---|---|---|
| 3 | Risque de manquer l'article pertinent | À exécuter |
| 5 | Compromis retenu | À exécuter |
| 10 | Plus de bruit et de latence | À exécuter |

**Conclusion attendue** : 5 est le meilleur compromis.

> Les conclusions ci-dessus sont les conclusions **théoriques attendues** (PDF + corpus). Elles ne remplacent pas les mesures réelles : la colonne « Résultat » doit être remplie après exécution.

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
5. **Données de démonstration** : seed idempotent (catégories Informatique/Audio/Accessoires, clavier mécanique 150 DT, etc.) si la base est vide.
6. **Frontend** : suppression de l'ancienne démo `index.html` ; ajout des pages Produits et Catégories, du mode RAG dans l'assistant et mise à jour du proxy Angular.
7. **Documentation** : README mis à jour, ajout de ce rapport et du script de validation.
8. **Validation locale** : grille exécutée avec Ollama ; résultats bruts dans `RAPPORT_TP4_RESULTATS.md` (3 correctes, 1 partielle, 3 incorrectes).

---

## 9. Sécurité

- La clé Gemini n'est **pas** versionnée ; elle est lue depuis `GEMINI_API_KEY` ou `application-local.properties` (ignoré par Git).
- ⚠️ Une clé a été exposée dans l'historique Git avant le nettoyage : **la révoquer et en générer une nouvelle** dans Google AI Studio.
- Les réponses Markdown sont nettoyées avec DOMPurify côté Angular.

---

## 10. Conclusion

L'implémentation technique est **complète** (Prérequis + Étapes 1 à 3) et le frontend Angular couvre désormais les trois domaines du backend : assistant MCP/RAG, produits et catégories. La grille de validation a été **exécutée** : 3 réponses sont correctes, 1 partielle et 3 incorrectes avec Ollama. Les échecs concernent la sélection du bon article (retour, données personnelles) et l'absence de filtrage des salutations.

Pistes d'amélioration :

1. renforcer le prompt système pour imposer l'article qui répond exactement à la question ;
2. tester `topK(10)` et un seuil de similarité plus bas/haut ;
3. envisager une recherche hybride (mots-clés + vecteurs) pour distinguer « retour » et « retrait » ;
4. rejouer la grille avec Gemini `gemini-3.5-flash-lite` ;
5. réaliser le travail à la maison A/B/C.

Une fois ces points traités, le projet peut atteindre **100 %** de conformité.
