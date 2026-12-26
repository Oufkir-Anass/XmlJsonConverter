# XML ⇄ JSON Converter

Application web permettant de convertir des données entre les formats
**XML** et **JSON**, avec une validation des documents XML à l'aide d'un
schéma **XSD**.

Le projet est développé avec **Jakarta EE (JAX-RS)** côté serveur et
**HTML, CSS et JavaScript** côté interface web. Le déploiement se fait
sur **WildFly**.

------------------------------------------------------------------------

## 1. Fonctionnalités

-   Conversion XML vers JSON.
-   Conversion JSON vers XML.
-   Validation d'un document XML à partir du schéma `etudiant.xsd`.
-   Interface web permettant de saisir les données, lancer une
    conversion et consulter le résultat.
-   Chargement d'exemples, effacement des champs et copie du résultat.

> **Remarque :** la conversion JSON vers XML est adaptée à la structure
> de données des étudiants utilisée dans ce projet. Il ne s'agit pas
> d'un convertisseur générique pour toutes les structures JSON/XML.

------------------------------------------------------------------------

## 2. Technologies utilisées

  Technologie              Utilisation
  ------------------------ --------------------------------------------
  Java                     Langage du backend
  Jakarta EE / JAX-RS      Création des services REST
  Maven                    Gestion du projet et des dépendances
  Jackson Databind         Lecture et traitement du JSON
  Jackson Dataformat XML   Lecture du XML
  XML Schema (XSD)         Validation de la structure XML
  HTML5                    Structure de l'interface
  CSS3                     Mise en forme et design responsive
  JavaScript               Appels REST avec `fetch()` et interactions
  WildFly                  Serveur d'applications

------------------------------------------------------------------------

## 3. Structure du projet

``` text
src/
└── main/
    ├── java/
    │   └── com/
    │       └── converter/
    │           └── xmljsonconverter/
    │               ├── service/
    │               │   ├── ConversionService.java
    │               │   └── ValidationService.java
    │               ├── ConverterResource.java
    │               ├── HelloApplication.java
    │               └── HelloResource.java
    │
    ├── resources/
    │   └── xsd/
    │       └── etudiant.xsd
    │
    └── webapp/
        ├── css/
        │   └── style.css
        ├── js/
        │   └── app.js
        └── index.html
```

### Rôle des fichiers

  -----------------------------------------------------------------------
  Fichier                             Rôle
  ----------------------------------- -----------------------------------
  `ConversionService.java`            Contient la logique de conversion
                                      XML/JSON.

  `ValidationService.java`            Charge le schéma XSD et vérifie la
                                      conformité du XML.

  `ConverterResource.java`            Expose les endpoints REST du
                                      convertisseur.

  `HelloApplication.java`             Configure l'application JAX-RS avec
                                      le préfixe `/api`.

  `HelloResource.java`                Ressource REST générée initialement
                                      par le projet. Elle peut être
                                      conservée ou supprimée si elle
                                      n'est plus utilisée.

  `etudiant.xsd`                      Définit les règles et la structure
                                      XML acceptée.

  `index.html`                        Structure de la page web.

  `style.css`                         Styles de l'interface et adaptation
                                      aux écrans mobiles.

  `app.js`                            Gère les interactions et les appels
                                      HTTP vers le backend.
  -----------------------------------------------------------------------

------------------------------------------------------------------------

## 4. Structure des données

Le schéma utilisé dans le projet représente une liste d'étudiants. La
racine XML est `etudiants`, qui contient plusieurs éléments `etudiant`.

### Exemple XML

``` xml
<etudiants>
    <etudiant>
        <id>101</id>
        <nom>Anass</nom>
        <age>21</age>
        <filiere>IA</filiere>
    </etudiant>
    <etudiant>
        <id>102</id>
        <nom>Youssef</nom>
        <age>22</age>
        <filiere>Informatique</filiere>
    </etudiant>
</etudiants>
```

### Exemple JSON correspondant

``` json
{
    "etudiants": [
        {
            "id": 101,
            "nom": "Anass",
            "age": 21,
            "filiere": "IA"
        },
        {
            "id": 102,
            "nom": "Youssef",
            "age": 22,
            "filiere": "Informatique"
        }
    ]
}
```

Les noms et les types des champs doivent correspondre à la structure
attendue par le code de conversion et par le schéma XSD.

------------------------------------------------------------------------

## 5. API REST

La classe `HelloApplication` utilise :

``` java
@ApplicationPath("/api")
```

La classe `ConverterResource` utilise :

``` java
@Path("/converter")
```

Les endpoints du convertisseur sont donc exposés sous le chemin :

``` text
/api/converter
```

### 5.1 Vérifier l'état du service

-   **Méthode :** `GET`
-   **Chemin :** `/api/converter/health`
-   **Description :** vérifie que la ressource REST répond.

Exemple de réponse :

``` json
{
    "status": "UP",
    "service": "XML-JSON Converter"
}
```

### 5.2 Valider un document XML

-   **Méthode :** `POST`
-   **Chemin :** `/api/converter/validate`
-   **Content-Type :** `application/xml`
-   **Description :** vérifie que le XML respecte le schéma
    `xsd/etudiant.xsd`.

Exemple de requête : envoyer le document XML présenté dans la section
précédente.

Exemple de réponse en cas de succès :

``` json
{
    "valid": true,
    "message": "XML is valid"
}
```

Exemple de réponse en cas d'échec :

``` json
{
    "valid": false,
    "message": "XML validation failed"
}
```

### 5.3 Convertir XML vers JSON

-   **Méthode :** `POST`
-   **Chemin :** `/api/converter/xml-to-json`
-   **Content-Type :** `application/xml`
-   **Description :** valide le XML avec le XSD, puis le convertit en
    JSON.

Exemple de réponse :

``` json
{
    "etudiants": [
        {
            "id": "101",
            "nom": "Anass",
            "age": "21",
            "filiere": "IA"
        }
    ]
}
```

Selon la configuration de Jackson, les valeurs XML peuvent être
représentées sous forme de chaînes de caractères dans le JSON.

### 5.4 Convertir JSON vers XML

-   **Méthode :** `POST`
-   **Chemin :** `/api/converter/json-to-xml`
-   **Content-Type :** `application/json`
-   **Description :** convertit le tableau `etudiants` en éléments XML
    `etudiant`.

Exemple de réponse :

``` xml
<etudiants>
    <etudiant>
        <id>101</id>
        <nom>Anass</nom>
        <age>21</age>
        <filiere>IA</filiere>
    </etudiant>
</etudiants>
```

------------------------------------------------------------------------

## 6. Tester les endpoints avec Postman

1.  Démarrer le serveur WildFly et déployer le fichier WAR.
2.  Vérifier le chemin de contexte (*context root*) configuré pour
    l'application.
3.  Créer une requête Postman avec la méthode et le chemin de
    l'endpoint.
4.  Pour les requêtes `POST`, choisir **Body → raw**, puis le type
    correspondant : XML ou JSON.
5.  Envoyer la requête et vérifier le code HTTP ainsi que le corps de la
    réponse.

### Tableau récapitulatif

  ---------------------------------------------------------------------------------------
  Fonction          Méthode           Chemin                         Content-Type
  ----------------- ----------------- ------------------------------ --------------------
  Health check      GET               `/api/converter/health`        ---

  Validation XML    POST              `/api/converter/validate`      `application/xml`

  XML vers JSON     POST              `/api/converter/xml-to-json`   `application/xml`

  JSON vers XML     POST              `/api/converter/json-to-xml`   `application/json`
  ---------------------------------------------------------------------------------------

------------------------------------------------------------------------

## 7. Lancer l'application

### Prérequis

-   JDK installé.
-   Maven installé et configuré.
-   WildFly installé.
-   IntelliJ IDEA ou un autre IDE compatible Maven.

### Étapes

1.  Ouvrir le projet dans IntelliJ IDEA.
2.  Vérifier les dépendances dans `pom.xml`.
3.  Recharger le projet Maven.
4.  Configurer WildFly comme serveur d'application dans l'IDE.
5.  Construire le projet au format WAR.
6.  Déployer le WAR sur WildFly.
7.  Ouvrir l'interface web avec l'URL de l'application.

L'URL exacte dépend du `context root` configuré dans le déploiement. Par
exemple, si le contexte est `XmlJsonConverter`, l'interface peut être
accessible à :

``` text
http://localhost:8080/XmlJsonConverter/
```

L'endpoint de vérification sera alors :

``` text
http://localhost:8080/XmlJsonConverter/api/converter/health
```

Adaptez `XmlJsonConverter` si votre contexte de déploiement porte un
autre nom.

------------------------------------------------------------------------

## 8. Communication entre le frontend et le backend

Le fichier `app.js` utilise l'API Fetch du navigateur pour envoyer les
données au backend.

La configuration du frontend utilise un chemin relatif :

``` javascript
const API_BASE = "api/converter";
```

Ce chemin permet à l'interface et à l'API de fonctionner sous le même
contexte de déploiement. Si le frontend est hébergé séparément,
l'adresse de l'API et la configuration CORS devront être adaptées.

------------------------------------------------------------------------

## 9. Gestion des erreurs

Quelques situations possibles :

-   XML mal formé.
-   XML qui ne respecte pas le schéma XSD.
-   JSON invalide.
-   Structure JSON différente de celle attendue par le convertisseur.
-   Endpoint inaccessible ou erreur de déploiement.

En cas d'erreur, vérifier d'abord le contenu envoyé, puis la réponse
HTTP, les logs du serveur WildFly et le chemin de contexte de
l'application.

------------------------------------------------------------------------

## 10. Améliorations possibles

-   Prise en charge des attributs XML et des namespaces.
-   Support de structures XML/JSON plus générales.
-   Affichage détaillé des erreurs de validation XSD.
-   Ajout de fichiers à importer et exporter.
-   Historique des conversions.
-   Tests unitaires des services.

------------------------------------------------------------------------

## Auteur

**Projet académique : XML ⇄ JSON Converter avec validation XSD**

Backend : Jakarta EE / JAX-RS\
Frontend : HTML, CSS et JavaScript\
Serveur : WildFly
