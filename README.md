# README - TP4 Services gRPC

Université de Montpellier • M1 Informatique, parcours ICo  
HAI704I - Architectures logicielles distribuées  
Omar RHANBOURI | Année universitaire 2026-2027

Guide de reconstruction, de configuration et d’exécution de l’application de réservation hôtelière. Le projet est réalisé en Java, avec Maven et gRPC. Les commandes s’exécutent dans PowerShell à partir du dossier **source/** de l’archive extraite, après s’y être placé.

## 1. Architecture et modules

| Module | Rôle |
| --- | --- |
| contrat-hotel | Contrat Protobuf partagé entre les hôtels et les agences : messages et stubs HotelService. |
| contrat-agence | Contrat Protobuf partagé entre les agences et le comparateur : messages et stubs AgenceService. |
| hotel | Serveur gRPC : recherche, consultation, photo, réservation, tarifs partenaires, stockage JPA/H2. |
| agence | Client des hôtels et serveur du comparateur ; agrégation parallèle et publication progressive des offres. |
| comparateur | Client des agences : classement par prix, opérations sur les offres et interface console. |

Comparateur → agences : recherche en flux serveur ; autres opérations unaires.  
Agences → hôtels : appels unaires. Chaque instance tourne dans son propre processus et réutilise ses canaux gRPC. Les modules ne partagent que leurs contrats.

### Organisation du code

Les sources Java sont dans **src/main/java**, les ressources dans **src/main/resources** et les tests du comparateur dans **src/test/java**. Les packages séparent configuration, domaine, service et grpc ; le module hôtel contient aussi persistence, le comparateur cli. La CLI appelle les services du comparateur, sans construire directement les messages gRPC.

> Les deux contrats se trouvent dans **contrat-hotel/src/main/proto/** et **contrat-agence/src/main/proto/**. Le contrat hôtel est dans hai704i/hotel/v1/hotel.proto. Les fichiers Java générés par Maven se trouvent dans target/generated-sources/protobuf ; ils ne doivent ni être modifiés à la main ni être livrés.

## 2. Prérequis et construction

| Outil / dépendance | Version ou utilisation |
| --- | --- |
| Java (JDK) | 21.0.10 (Oracle), compilation Java 21 |
| Apache Maven | 3.10.3 |
| Spring Boot | 4.1.3 ; démarreurs gRPC serveur/client selon le module |
| gRPC Java / Protobuf | 1.84.1 / 4.36.2 (versions gérées par Spring Boot) |
| Génération Protobuf | io.github.ascopes:protobuf-maven-plugin 5.1.12 |
| Persistance / tests | Spring Data JPA, H2, JUnit 5 ; versions gérées par le parent Maven |
| Développement | Windows 11 ; IntelliJ IDEA 2025.3 (build IU-253.28294.334) |
| Appels de test | Postman (requêtes gRPC) ; grpcurl 1.9.4 en complément |

### Vérifier les outils

```powershell
java -version
mvn -version
```

Le JDK doit être dans PATH et Maven doit utiliser Java 21. Une connexion réseau est nécessaire au premier build pour télécharger les dépendances et les outils Protobuf.

### Construire tout le projet

Depuis le dossier racine de l’archive (celui contenant source/), exécuter :

```powershell
Set-Location .\source
mvn clean verify
```

Maven construit le parent, les deux contrats, puis les trois applications selon leurs dépendances. La commande génère les messages et stubs, compile le code, exécute les tests et crée les JAR exécutables.

```text
hotel\target\hotel-1.0.0.jar
agence\target\agence-1.0.0.jar
comparateur\target\comparateur-1.0.0.jar
```

**Résultat vérifié :** construction de la copie de remise avec 25 tests exécutés, 0 échec, 0 erreur, 0 test ignoré et BUILD SUCCESS. Les tests portent notamment sur les séjours, le classement, les validations de demandes et les appels gRPC via un canal en mémoire.

> Pour reconstruire, arrêter les processus Java du projet avant mvn clean : sous Windows, un JAR en cours d’utilisation peut empêcher sa suppression.

## 3. Configuration et données

| Fichier dans config/ | Instance / port |
| --- | --- |
| hotel-h1.properties | H1 - Hotel Mediterranee - 9091 |
| hotel-h2.properties | H2 - Hotel Royal - 9092 |
| hotel-h3.properties | H3 - Hotel Central - 9093 |
| agence-a1.properties | A1 - 9191 |
| agence-a2.properties | A2 - 9192 |
| agence-a1-test-auth.properties | Configuration de test avec authentification refusée |
| comparateur.properties | Adresses des agences A1 et A2 ; délai des appels |

### Hôtels et partenaires

Dans hotel-h*.properties : spring.grpc.server.port, hotel.id, nom, adresse, étoiles, hotel.chambres[i] (type, lits, prix par nuit en centimes, fichier photo) et hotel.agences[i] (id, secret, reduction-pourcentage, reservation-autorisee). Le paramètre hotel.delai-ms simule une latence de traitement.

| Hôtel | Simple · 1 lit | Double · 2 lits | Familiale · 4 lits | A1 / A2 |
| --- | --- | --- | --- | --- |
| H1 | 60 € | 90 € | 150 € | -10 % / -20 % |
| H2 | 50 € | 80 € | 130 € | -15 % / -5 % |

Exemple : 4 nuits pour 2 personnes ; la chambre double H1 coûte 324 € via A1 et 288 € via A2. Le tarif de base reste à l’hôtel. Les secrets fictifs de test sont secret-a1 et secret-a2 ; A3 (secret-a3) est partenaire mais non autorisée à réserver chez H1/H2. Les images JPEG se trouvent dans photos/.

### Agences et comparateur

Dans agence-a*.properties : agence.id, agence.hotels[i] (identifiant, adresse/port, secret partenaire) et agence.deadline-ms. Dans comparateur.properties : liste des agences et délai d’appel. Ajouter une instance ou modifier une adresse se fait par configuration, sans recompilation.

### Base de données

Chaque hôtel utilise un fichier H2 indépendant : par exemple **jdbc:h2:file:./donnees/hotel-h1** ; H2 et H3 utilisent leurs propres fichiers. Les réservations et clés d’idempotence survivent au redémarrage. Pour une démonstration à neuf, arrêter les hôtels puis supprimer uniquement les bases de test (voir section 5).

## 4. Démarrer les processus

Ouvrir un terminal PowerShell distinct pour chaque instance, toujours depuis source/. Démarrer d’abord les hôtels, puis les agences, puis le comparateur. Attendre le journal Started Application avant de passer à l’étape suivante. Les commandes sont présentées sur deux ou trois lignes avec le caractère PowerShell de continuation (accent grave).

### Hôtels : scénario nominal

```powershell
New-Item -ItemType Directory -Force .\donnees
```

```powershell
java -jar .\hotel\target\hotel-1.0.0.jar `
  --spring.config.additional-location=file:./config/hotel-h1.properties
```

```powershell
java -jar .\hotel\target\hotel-1.0.0.jar `
  --spring.config.additional-location=file:./config/hotel-h2.properties `
  --hotel.delai-ms=0
```

```powershell
java -jar .\hotel\target\hotel-1.0.0.jar `
  --spring.config.additional-location=file:./config/hotel-h3.properties
```

### Agences

```powershell
java -jar .\agence\target\agence-1.0.0.jar `
  --spring.config.additional-location=file:./config/agence-a1.properties
```

```powershell
java -jar .\agence\target\agence-1.0.0.jar `
  --spring.config.additional-location=file:./config/agence-a2.properties
```

### Comparateur interactif

```powershell
java -jar .\comparateur\target\comparateur-1.0.0.jar `
  --spring.config.additional-location=file:./config/comparateur.properties `
  --comparateur.cli=true
```

### Contrôler les ports et la réflexion

```powershell
9091,9092,9093,9191,9192 | ForEach-Object {
  Test-NetConnection localhost -Port $_ |
    Select-Object RemotePort,TcpTestSucceeded
}
grpcurl -plaintext localhost:9091 list
grpcurl -plaintext localhost:9191 list
```

> Les cinq ports doivent répondre si les trois hôtels et les deux agences sont démarrés. grpcurl est facultatif ; la réflexion permet aussi de découvrir les méthodes dans Postman.

## 5. Utilisation de la CLI et scénarios

| Choix | Utilisation |
| --- | --- |
| 1 | Rechercher : dates AAAA-MM-JJ, nombre de personnes, budget maximal en euros (vide = aucun). |
| 2 | Réafficher le classement final par prix. |
| 3 | Consulter une offre par son numéro dans le classement. |
| 4 | Récupérer la photo ; un fichier JPEG est enregistré dans photos-reçues/. |
| 5 | Sélectionner une offre, saisir nom et prénom, confirmer par o ou annuler par n. |
| 6 | Rejouer la dernière réservation avec la même clé d’idempotence. |
| 0 | Quitter et fermer les canaux. |

### Parcours de démonstration

Rechercher du 2027-12-10 au 2027-12-14 pour 2 personnes sans budget ; les offres et échecs arrivent progressivement, puis le classement s’affiche. Avec un budget de 300 €, H1/A2 (288 €) et H2/A1 (272 €) satisfont le filtre si les chambres sont libres. Choisir une offre H1/A2, consulter, télécharger la photo, réserver puis rejouer : la référence doit rester identique. Une nouvelle réservation des mêmes nuits doit être refusée ; une nouvelle recherche ne doit plus proposer la chambre occupée.

### Défaillance partielle

Arrêter H3 avec Ctrl+C ; arrêter puis relancer H2 avec le même fichier de configuration et **--hotel.delai-ms=3000**. Si nécessaire, relancer A1 avec **--agence.deadline-ms=2000**. Relancer une recherche : H1 fournit ses offres ; H2 est trop lent pour A1 (HOTEL_TROP_LENT), H3 injoignable (HOTEL_INJOIGNABLE). A2 peut encore recevoir H2 si son délai est suffisant. Arrêter A2 pour observer AGENCE_INJOIGNABLE tout en conservant les offres d’A1. Pour tester un secret erroné via l’agence, arrêter A1 puis la relancer avec agence-a1-test-auth.properties.

### Persistance, arrêt et réinitialisation

Garder le comparateur ouvert, arrêter et relancer H1 avec sa configuration inchangée, puis choisir 6 : la référence reste identique. Une nouvelle recherche confirme l’indisponibilité de la chambre. Quitter le comparateur par 0, puis arrêter les agences et hôtels avec Ctrl+C. Pour repartir volontairement sans réservations, arrêter les hôtels et exécuter :

```powershell
Remove-Item .\donnees\*.mv.db -ErrorAction SilentlyContinue
```

> Attention : cette commande efface définitivement les réservations de test. Ne pas la lancer pour démontrer la persistance.

## 6. Tester les services avec Postman

Créer une requête de type gRPC (et non HTTP), saisir localhost:9091 pour H1, localhost:9092 pour H2 ou localhost:9093 pour H3. Laisser TLS désactivé (canaux locaux en clair). Utiliser la réflexion serveur pour sélectionner **hai704i.hotel.v1.HotelService**. Si nécessaire, importer le contrat hotel.proto du module contrat-hotel.

### Appels directs à un hôtel

Dans Metadata, renseigner x-agency-id = A1 et x-agency-secret = secret-a1. Pour RechercherOffres, saisir par exemple :

```json
{
  "sejour": {
    "date_arrivee": "2027-12-10",
    "date_depart": "2027-12-14",
    "nombre_personnes": 2
  }
}
```

| Méthode | Requête et résultat attendu |
| --- | --- |
| RechercherOffres | Séjour, éventuellement prix_max_centimes. Liste d’offres ou liste vide ; prix en centimes. |
| ConsulterOffre | id_offre copié du résultat (ex. C2:2027-12-10:2027-12-14:2) ; détail ou NOT_FOUND. |
| ObtenirPhoto | Même id_offre ; contenu binaire affiché en base64 par Postman et type_media image/jpeg. |
| Reserver | id_offre, sejour, nom_client, prenom_client, cle_idempotence (chaîne unique). Rejouer le corps identique ; même reference_reservation. |

Remplacer le secret par secret-incorrect : UNAUTHENTICATED. Appeler Reserver avec A3 / secret-a3 : PERMISSION_DENIED. Réserver une chambre déjà réservée avec une nouvelle clé : FAILED_PRECONDITION. Un séjour incohérent : INVALID_ARGUMENT.

### Appels à une agence

Créer une autre requête gRPC vers localhost:9191 (A1) ou localhost:9192 (A2). Sélectionner **hai704i.agence.v1.AgenceService** par réflexion ou importer le .proto de contrat-agence. Ne pas envoyer les secrets de l’hôtel : l’agence ajoute ses propres métadonnées.

RechercherOffres reprend le séjour ci-dessus et renvoie un flux d’événements offre ou echec. Pour ConsulterOffre, ObtenirPhoto et Reserver, utiliser les champs proposés par Postman et l’identifiant composite fourni par l’agence (ex. H1:C2:2027-12-10:2027-12-14:2). Pour réserver, conserver la même clé et le même contenu lors du rejeu. Observer les statuts et la fin du flux.

> Les relevés A0, A3, A4 et A7 sont joints dans releves/. Le TP couvre la partie A ; aucun bonus B à E n’est revendiqué. Vidéo : [Voir la démonstration sur YouTube](https://youtu.be/G5yAfBlqnBA).
