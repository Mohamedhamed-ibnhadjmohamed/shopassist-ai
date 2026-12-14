#requires -Version 5.1
<#
.SYNOPSIS
    Execute la grille de validation TP4 contre l'endpoint /naive-rag et ecrit un rapport Markdown.
.DESCRIPTION
    Envoie les 7 questions du PDF a l'endpoint RAG, affiche les reponses et genere
    RAPPORT_TP4_RESULTATS.md. Le script ne juge pas la pertinence : un verdict manuel reste necessaire.
.PARAMETER BaseUrl
    URL du backend, par defaut http://localhost:8081.
.PARAMETER OutFile
    Fichier Markdown de sortie, par defaut RAPPORT_TP4_RESULTATS.md.
.PARAMETER TimeoutSec
    Delai maximal par question, en secondes (defaut 300).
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
        Attendue  = '48 h pour Sfax ; 7 DT ; gratuit des 300 DT.'
    },
    [pscustomobject]@{
        Categorie = '2. Calcul / regle'
        Question  = 'Je commande pour 600 DT. Puis-je payer en 3 fois ?'
        Attendue  = 'Oui, des 500 DT par carte bancaire : 3 mensualites sans frais.'
    },
    [pscustomobject]@{
        Categorie = '3. Familiere'
        Question  = 'Quel est le delai de retour ?'
        Attendue  = '15 jours calendaires a compter de la livraison.'
    },
    [pscustomobject]@{
        Categorie = '4. Reponse coupee'
        Question  = 'Que faites-vous de mes donnees personnelles ?'
        Attendue  = 'Usage limite a la commande et au service client ; jamais cedees ; suppression sur demande.'
    },
    [pscustomobject]@{
        Categorie = '5. Hors sujet'
        Question  = 'Quelle est la capitale du Bresil ?'
        Attendue  = 'Refus : information absente des documents.'
    },
    [pscustomobject]@{
        Categorie = '6. Catalogue SQL'
        Question  = 'Quel est le prix du clavier mecanique ?'
        Attendue  = 'Refus attendu du RAG ; reponse via /chat (MCP).'
    },
    [pscustomobject]@{
        Categorie = '7. Salutation'
        Question  = 'Bonjour'
        Attendue  = 'Politesse, sans recherche documentaire inutile.'
    }
)

function ConvertTo-MarkdownCell {
    param([string]$Text)
    if ($null -eq $Text) { return '' }
    return (($Text -replace "\r?\n", ' ') -replace '\|', '\|')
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
$lines += '# Resultats de validation TP4'
$lines += ''
$lines += "Genere le $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss') contre ``$BaseUrl/naive-rag``."
$lines += ''
$lines += '> `Statut = OK` signifie qu''une reponse HTTP a ete recue ; la pertinence semantique doit etre evaluee manuellement (voir `RAPPORT_TP4.md`).'
$lines += ''
$lines += '| Categorie | Question | Reponse attendue | Reponse observee | Statut | Duree |'
$lines += '|---|---|---|---|---|---|'
foreach ($r in $results) {
    $lines += "| $(ConvertTo-MarkdownCell $r.Categorie) | $(ConvertTo-MarkdownCell $r.Question) | $(ConvertTo-MarkdownCell $r.Attendue) | $(ConvertTo-MarkdownCell $r.Reponse) | $($r.Statut) | $($r.Duree) |"
}
$lines += ''
$lines += '> Verdict : a completer manuellement (V conforme, ~ partiel, X non conforme).'

$lines | Set-Content -Encoding UTF8 -Path $OutFile
Write-Output "Resultats ecrits dans $OutFile"
