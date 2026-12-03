#requires -Version 5.1
<#
.SYNOPSIS
    Exécute la grille de validation TP4 contre l'endpoint /naive-rag et écrit un rapport Markdown.
.DESCRIPTION
    Envoie les 7 questions du PDF à l'endpoint RAG, affiche les réponses et génère
    RAPPORT_TP4_RESULTATS.md. Le script ne juge pas la pertinence : un verdict manuel reste nécessaire.
.PARAMETER BaseUrl
    URL du backend, par défaut http://localhost:8081.
.PARAMETER OutFile
    Fichier Markdown de sortie, par défaut RAPPORT_TP4_RESULTATS.md.
.PARAMETER TimeoutSec
    Délai maximal par question, en secondes (défaut 300).
.EXAMPLE
    .\scripts\validation-tp4.ps1 -BaseUrl 'http://localhost:8081'
#>
param(
    [string]$BaseUrl = 'http://localhost:8081',
    [string]$OutFile = 'RAPPORT_TP4_RESULTATS.md',
    [int]$TimeoutSec = 300
)

$questions = @(
    [pscustomobject]@{
        Categorie = '1. Factuelle'
        Question  = 'Quels sont les frais de livraison pour Sfax ?'
        Attendue  = '48 h pour Sfax ; 7 DT ; gratuit dès 300 DT.'
    },
    [pscustomobject]@{
        Categorie = '2. Calcul / règle'
        Question  = 'Je commande pour 600 DT. Puis-je payer en 3 fois ?'
        Attendue  = 'Oui, dès 500 DT par carte bancaire : 3 mensualités sans frais.'
    },
    [pscustomobject]@{
        Categorie = '3. Familière'
        Question  = 'Quel est le délai de retour ?'
        Attendue  = '15 jours calendaires à compter de la livraison.'
    },
    [pscustomobject]@{
        Categorie = '4. Réponse coupée'
        Question  = 'Que faites-vous de mes données personnelles ?'
        Attendue  = 'Usage limité à la commande et au service client ; jamais cédées ; suppression sur demande.'
    },
    [pscustomobject]@{
        Categorie = '5. Hors sujet'
        Question  = 'Quelle est la capitale du Brésil ?'
        Attendue  = 'Refus : information absente des documents.'
    },
    [pscustomobject]@{
        Categorie = '6. Catalogue SQL'
        Question  = 'Quel est le prix du clavier mécanique ?'
        Attendue  = 'Refus attendu du RAG ; réponse via /chat (MCP) avec le prix réel en base (ex. 280 DT).'
    },
    [pscustomobject]@{
        Categorie = '7. Salutation'
        Question  = 'Bonjour'
        Attendue  = 'Politesse ou refus ; une recherche vectorielle est lancée.'
    }
)

function ConvertTo-MarkdownCell {
    param([string]$Text)
    if ($null -eq $Text) { return '' }
    return (($Text -replace '\r?\n', ' ') -replace '\|', '\|')
}

$results = foreach ($q in $questions) {
    $url = "$BaseUrl/naive-rag?question=" + [uri]::EscapeDataString($q.Question)
    $start = Get-Date
    try {
        $response = Invoke-RestMethod -Uri $url -Method Get -TimeoutSec $TimeoutSec
        $status = 'OK'
    }
    catch {
        $response = 'ERREUR : ' + $_.Exception.Message
        $status = 'ERREUR'
    }
    $elapsed = [math]::Round(((Get-Date) - $start).TotalSeconds, 1)

    [pscustomobject]@{
        Categorie = $q.Categorie
        Question  = $q.Question
        Attendue  = $q.Attendue
        Reponse   = [string]$response
        Statut    = $status
        Duree     = "$elapsed s"
    }
}

$results | Format-Table -AutoSize -Wrap

$lines = @()
$lines += '# Résultats de validation TP4'
$lines += ''
$lines += "Généré le $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss') contre ``$BaseUrl/naive-rag``."
$lines += ''
$lines += '| Catégorie | Question | Réponse attendue | Réponse observée | Statut | Durée |'
$lines += '|---|---|---|---|---|---|'
foreach ($r in $results) {
    $lines += "| $(ConvertTo-MarkdownCell $r.Categorie) | $(ConvertTo-MarkdownCell $r.Question) | $(ConvertTo-MarkdownCell $r.Attendue) | $(ConvertTo-MarkdownCell $r.Reponse) | $($r.Statut) | $($r.Duree) |"
}
$lines += ''
$lines += '> Verdict : à compléter manuellement (✓ conforme, ∼ partiel, ✗ non conforme).'

$lines | Set-Content -Encoding UTF8 -Path $OutFile
Write-Output "Résultats écrits dans $OutFile"
