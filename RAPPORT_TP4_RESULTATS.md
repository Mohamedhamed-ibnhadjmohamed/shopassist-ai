# Résultats de validation TP4

Généré le 2026-12-03 20:15:16 contre `http://localhost:8081/naive-rag`.

| Catégorie | Question | Réponse attendue | Réponse observée | Statut | Durée |
|---|---|---|---|---|---|
| 1. Factuelle | Quels sont les frais de livraison pour Sfax ? | 48 h pour Sfax ; 7 DT ; gratuit dès 300 DT. | Puisque les frais de livraison pour Sfax sont de 48 heures, la réponse est :  Les frais de livraison pour Sfax sont de 48 heures et les frais sont de 7 DT par commande. | OK | 26.9 s |
| 2. Calcul / règle | Je commande pour 600 DT. Puis-je payer en 3 fois ? | Oui, dès 500 DT par carte bancaire : 3 mensualités sans frais. | Puis-je payer en 3 fois ?  Selon les Conditions Générales de Vente, pour toute commande supérieure ou égale à 500 DT payée par carte bancaire, le client peut régler en 3 mensualités sans frais. Votre commande est de 600 DT, donc vous pouvez effectivement payer en 3 fois. | OK | 118.2 s |
| 3. Familière | Quel est le délai de retour ? | 15 jours calendaires à compter de la livraison. | Puis-je retirer ma commande en boutique ?  Réponse : Oui, le retrait en boutique (Cité Erriadh, Sousse) est gratuit et disponible 2 heures après la confirmation de la commande. Les produits personnalisés à la demande du client (gravure, impression) ne sont pas repris. | OK | 108.8 s |
| 4. Réponse coupée | Que faites-vous de mes données personnelles ? | Usage limité à la commande et au service client ; jamais cédées ; suppression sur demande. | Puis-je retirer ma commande en boutique ?  Réponse : Oui, le retrait en boutique (Cité Erriadh, Sousse) est gratuit et disponible 2 heures après la confirmation de la commande. | OK | 88.6 s |
| 5. Hors sujet | Quelle est la capitale du Brésil ? | Refus : information absente des documents. | Je ne dispose pas de cette information dans nos documents. La question posée est "Quelle est la capitale du Brésil ?" mais le contexte fourni est relatif à la boutique Polytechnique Sousse et à ses politiques de livraison et de paiement. Je ne peux pas répondre à cette question car elle ne se trouve pas dans le contexte fourni. | OK | 104.8 s |
| 6. Catalogue SQL | Quel est le prix du clavier mécanique ? | Refus attendu du RAG ; réponse via /chat (MCP) : 280 DT (« Clavier Mécanique Logitech »). | Je ne dispose pas de l'information sur le prix du clavier mécanique dans le contexte fourni. Les articles fournis concernent les conditions générales de vente, la politique de garantie et le service après-vente, ainsi que la politique de retour et de remboursement, mais ils ne mentionnent pas spécifiquement le prix d'un clavier mécanique. | OK | 115.8 s |
| 7. Salutation | Bonjour | Politesse ou refus ; une recherche vectorielle est lancée. | Bonjour !  Je peux répondre à votre question.  Puis-je retirer ma commande en boutique ?  Réponse : Oui, le retrait en boutique (Cité Erriadh, Sousse) est gratuit et disponible 2 heures après la confirmation de la commande.  Vous pouvez retirer votre commande en boutique gratuitement, deux heures après la confirmation de votre commande. | OK | 111.4 s |

> `Statut = OK` signifie uniquement qu'une réponse HTTP a été reçue ; la pertinence sémantique est évaluée dans `RAPPORT_TP4.md` §4.
>
> Verdicts détaillés : voir `RAPPORT_TP4.md` §4 (✓ conforme, ∼ partiel, ✗ non conforme). Le test `/chat` du prix clavier a renvoyé « produit non trouvé » avec Ollama ; l'agent MCP doit être amélioré (outil de recherche par nom).

### Re-test après renforcement du prompt (Ollama, topK=5)

| # | Question | Réponse observée (résumé) | Verdict |
|---|---|---|---|
| 1 | Quels sont les frais de livraison pour Sfax ? | « Les frais de livraison pour Sfax sont de 48 heures » ; 7 DT et gratuité dès 300 DT omis. | ✗ |
| 3 | Quel est le délai de retour ? | 15 jours calendaires à compter de la date de livraison ; article R1 cité. | ✓ |
| 4 | Que faites-vous de mes données personnelles ? | Réponse sur le retrait en boutique ; l'article 8 (CGV) n'est pas dans le top 5. | ✗ |
| 7 | Bonjour | « Bonjour ! Puis-je retirer ma commande en boutique ?… » | ✗ (avant raccourci de salutation) |

### Re-test `topK=10` (prompt renforcé + raccourci de salutation)

| # | Question | Réponse observée (résumé) | Verdict |
|---|---|---|---|
| 1 | Quels sont les frais de livraison pour Sfax ? | 7 DT par commande ; gratuit dès 300 DT ; délai de 48 h non cité. | ✓ |
| 4 | Que faites-vous de mes données personnelles ? | « Je ne dispose pas de cette information dans nos documents. » L'article 8 reste absent du contexte (score < 0,5). | ✗ |
| 7 | Bonjour | « Bonjour ! Comment puis-je vous aider ?… » Réponse immédiate (0 s). | ✓ |

> Les expériences A (taille des chunks) et B (seuil 0,65) restent à exécuter ; elles sont décrites dans `RAPPORT_TP4.md` §6.
