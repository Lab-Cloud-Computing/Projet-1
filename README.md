<p align="center">
  <img src="assets/campus-cloud-banner.png" alt="Campus Cloud Lab — Java, JADE et Docker" width="100%">
</p>

<h1 align="center">Campus Cloud Lab</h1>

<p align="center">
  <strong>Une plateforme distribuée pour la gestion intelligente des ressources d'un campus.</strong><br>
  Du premier agent autonome au déploiement conteneurisé et extensible.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 17">
  <img src="https://img.shields.io/badge/JADE-4.5.0-2F81F7?style=for-the-badge" alt="JADE 4.5.0">
  <img src="https://img.shields.io/badge/Maven-Build-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white" alt="Maven">
  <img src="https://img.shields.io/badge/Docker-Compose-2496ED?style=for-the-badge&logo=docker&logoColor=white" alt="Docker Compose">
</p>

<p align="center">
  <a href="#-objectif">Objectif</a> ·
  <a href="#-architecture">Architecture</a> ·
  <a href="#-les-projets">Projets</a> ·
  <a href="#-démarrage-rapide">Démarrage</a> ·
  <a href="#-tests-et-démonstrations">Tests</a>
</p>

---

## 🎯 Objectif

**TP 5 — Les systèmes multi-agents (SMA) sous le Cloud avec JADE**

Le campus partage des salles, des services pédagogiques et des ressources informatiques. Le laboratoire simule leur réservation grâce à plusieurs agents autonomes qui communiquent par messages ACL.

L'objectif est de comprendre comment des processus indépendants peuvent coopérer, ordonner leurs demandes, élire un coordinateur, détecter une panne et se déployer dans plusieurs conteneurs.

<p align="center">
  <img src="assets/campus-workflow.gif" width="100%" alt="Animation conceptuelle des projets 3 à 8 : réservation, FIFO, Lamport, élection, failover et scalabilité">
</p>

> L'animation est une illustration pédagogique du fonctionnement attendu, et non une capture d'un test réel.

## 🌐 Architecture

```mermaid
flowchart TB
    subgraph NET["Réseau Docker Compose · campus-platform"]
        direction TB
        MAIN["jade-main<br/>JADE Main Container · 1099"]
        C["coordinators<br/>Coordinator 1 · 2 · 3"]
        R["primary-resource<br/>ResourceAgent : resource"]
        B["backup-agent<br/>BackupAgent : backup"]
        S["student-agent<br/>StudentAgent (profil test)"]
        W["resource-agent<br/>Workers (profil scaling)"]
        MAIN --- C
        MAIN --- R
        MAIN --- B
        MAIN --- S
        MAIN --- W
        S -->|RESERVE| R
        R -->|ACCEPTED / REFUSED| S
        C -->|PING| R
        R -->|PONG| C
        C -->|ACTIVATE| B
        B -->|ACTIVE| C
    end
    classDef main fill:#183A64,color:#fff,stroke:#60A5FA
    classDef service fill:#143B3E,color:#fff,stroke:#2DD4BF
    classDef standby fill:#432E18,color:#fff,stroke:#FBBF24
    class MAIN,C main
    class R,S,W service
    class B standby
```

Les traits représentent les connexions à la plateforme JADE ; les flèches nommées représentent les messages applicatifs.

| Composant | Responsabilité |
|---|---|
| `StudentAgent` | Envoie une demande de réservation à un agent choisi. |
| `ResourceAgent` | Gère l'état local d'une ressource et ordonne les demandes. |
| `CoordinatorAgent` | Échange les identifiants, élit un leader et surveille la ressource principale. |
| `BackupAgent` | Démarre en veille et peut être activé par le leader. |
| `JADE Main Container` | Héberge la plateforme et permet le rattachement des conteneurs JADE. |
| `Docker Compose` | Démarre les rôles dans des conteneurs Docker distincts et permet la réplication des workers. |

## 📚 Les projets

Le chapitre 10 propose huit projets d'application. **Ce dépôt contient la progression du TP JADE, des projets 3 à 8**, dont les versions sont accessibles dans l'historique Git. Les projets 1 et 2 sont des exercices préparatoires du cours ; leur implémentation complète dans ce dépôt n'est pas confirmée.

| Projet | Concept | Description | Version |
|:--|:--|:--|:--|
| **01** | Docker simple | Construire et exécuter une image Hello World. | Préparatoire |
| **02** | Image applicative | Conteneuriser une API REST et la connecter à MySQL. | Préparatoire |
| **03** | Agent ressource | Réserver une ressource critique via ACL. | [Code](https://github.com/Lab-Cloud-Computing/Projet-1/tree/0dd1743) |
| **04** | Concurrence | Traiter plusieurs demandes à l'aide d'une file FIFO. | [Code](https://github.com/Lab-Cloud-Computing/Projet-1/tree/47f6683) |
| **05** | Horloge de Lamport | Ordonner logiquement les événements distribués. | [Code](https://github.com/Lab-Cloud-Computing/Projet-1/tree/05e6531) |
| **06** | Consensus distribué | Élire un leader selon l'identifiant le plus élevé. | [Code](https://github.com/Lab-Cloud-Computing/Projet-1/tree/da35828) |
| **07** | Tolérance aux pannes | Détecter l'absence de PONG et activer un agent de secours. | [Code](https://github.com/Lab-Cloud-Computing/Projet-1/tree/9034ba0) |
| **08** | Cloud et déploiement | Conteneuriser les différents rôles et lancer plusieurs workers. | [Code](https://github.com/Lab-Cloud-Computing/Projet-1/tree/d57761d) |

<details>
<summary><strong>Projet 01 · Création et exécution d'un conteneur Docker simple</strong></summary>

**Objectif :** transformer une application Hello World en image Docker portable.

```mermaid
flowchart LR
    A[Code] --> B[Dockerfile] --> C[Image Docker] --> D[Conteneur actif]
```

- Créer une application simple (Java, Python ou Node.js).
- Écrire un Dockerfile, construire l'image et démarrer un conteneur.
- Observer la sortie et comprendre la différence entre une image et un conteneur.

</details>

<details>
<summary><strong>Projet 02 · Construction d'une image applicative complète</strong></summary>

**Objectif :** préparer une API REST conteneurisée avec une base MySQL.

```mermaid
flowchart LR
    U[Client] --> API["API REST · /students"]
    API --> DB[(MySQL)]
```

- Générer le JAR ou le package applicatif.
- Définir l'image Docker et le port de l'API.
- Tester la communication entre l'API et la base de données.

</details>

### Projet 03 — Déploiement d'un processus distribué

Un agent ressource conserve un état local et reçoit les requêtes d'un ou plusieurs étudiants.

```mermaid
sequenceDiagram
    participant S as StudentAgent
    participant R as ResourceAgent
    S->>R: REQUEST · RESERVE
    alt Ressource disponible
        R-->>S: INFORM · ACCEPTED
    else Ressource occupée
        R-->>S: REFUSE · REFUSED
    end
```

**À retenir :** un agent autonome remplace ici un service distribué qui communique par messages asynchrones.

### Projet 04 — Concurrence et synchronisation

Plusieurs étudiants souhaitent réserver la même ressource. Une file FIFO permet de traiter les demandes dans l'ordre de leur arrivée à cette étape du projet.

```mermaid
flowchart LR
    S1[Étudiant 1] --> Q["File FIFO · 1 → 2 → 3"]
    S2[Étudiant 2] --> Q
    S3[Étudiant 3] --> Q
    Q --> R[ResourceAgent]
    R --> A[Une réservation acceptée]
    R --> B[Autres demandes refusées]
```

**À retenir :** gérer l'accès concurrent empêche deux demandes d'obtenir la même ressource locale.

### Projet 05 — Horloges logiques et cohérence

Chaque agent maintient un compteur logique. À la réception d'un événement, l'horloge est mise à jour selon `max(clockLocal, clockReçu) + 1`. Dans la version finale, les demandes sont ordonnées par horloge, puis par nom d'agent en cas d'égalité.

| Demande | Horloge logique | Ordre de traitement illustratif |
|---|:---:|:---:|
| Student B | 1 | 1 |
| Student C | 2 | 2 |
| Student A | 4 | 3 |

**À retenir :** une horloge logique ordonne causalement des événements sans supposer que les machines partagent une heure physique exacte. Elle ne garantit pas à elle seule une cohérence globale.

### Projet 06 — Consensus distribué

Les trois coordinateurs partagent leurs identifiants. Dans le scénario prévu par le TP, l'identifiant le plus élevé devient leader.

```mermaid
flowchart LR
    C1["Coordinator 1 · ID 1"] --> E["Échange des identifiants"]
    C2["Coordinator 2 · ID 2"] --> E
    C3["Coordinator 3 · ID 3"] --> E
    E --> L["Leader · Coordinator 3"]
    classDef leader fill:#14532D,color:#fff,stroke:#22C55E
    class L leader
```

**À retenir :** l'élection simplifiée de type Bully attribue la coordination à un seul agent dans les conditions prévues. Ce n'est pas un protocole de consensus complet tolérant toutes les partitions réseau.

### Projet 07 — Tolérance aux pannes

Le leader envoie un PING toutes les **2 secondes**. En l'absence de PONG pendant au moins **6 secondes**, il suspecte une panne et demande l'activation du backup. La demande est répétée aux ticks suivants jusqu'à confirmation.

```mermaid
sequenceDiagram
    participant C as Leader
    participant R as ResourceAgent
    participant B as BackupAgent
    C->>R: PING
    R-->>C: PONG
    C->>R: PING
    Note over R: Ressource arrêtée
    Note over C: ≥ 6 s sans PONG
    C->>B: ACTIVATE
    B-->>C: ACTIVE
```

**À retenir :** le backup devient actif ; dans cette implémentation pédagogique, il ne récupère pas automatiquement l'état de la ressource principale et les étudiants ne sont pas automatiquement redirigés.

### Projet 08 — Cloud, Docker et scalabilité

Le système devient déployable par Docker Compose. Une même image Java/JADE lance différents rôles selon les arguments reçus par le script `entrypoint.sh`.

```mermaid
flowchart LR
    SRC[Sources Java] --> MVN[Maven]
    MVN --> IMG["Image campus-jade:1.0"]
    IMG --> MAIN[jade-main]
    IMG --> R[primary-resource]
    IMG --> B[backup-agent]
    IMG --> C[coordinators]
    IMG --> W1[resource worker 1]
    IMG --> W2[resource worker 2]
    IMG --> W3[resource worker 3]
```

**À retenir :** la réplication des workers démontre la scalabilité horizontale. Chaque worker maintient néanmoins son propre état local ; aucun rééquilibrage automatique des demandes ou partage d'état n'est implémenté.

---

## 🛠️ Démarrage rapide

### Prérequis

- Java **17** et Maven.
- JADE **4.5.0** (`jade.jar`).
- Docker Desktop avec Docker Compose pour le projet 8.

### 1. Cloner le dépôt

```powershell
git clone https://github.com/Lab-Cloud-Computing/Projet-1.git
cd Projet-1
```

### 2. Installer JADE dans Maven (si nécessaire)

Si JADE n'est pas encore dans ton dépôt Maven local, télécharge JADE auprès de son éditeur, puis indique le chemin de ton fichier `jade.jar` :

```powershell
mvn install:install-file `
  "-Dfile=C:\chemin\vers\jade.jar" `
  "-DgroupId=com.tilab.jade" `
  "-DartifactId=jade" `
  "-Dversion=4.5.0" `
  "-Dpackaging=jar" `
  "-DgeneratePom=true"
```

### 3. Compiler

```powershell
mvn clean package dependency:copy-dependencies
```

> Ferme les processus JADE qui utilisent les fichiers du dossier `target` avant de lancer `mvn clean` sous Windows.

### 4. Mode local avec interface JADE

```powershell
java -cp "target/classes;target/dependency/*" jade.Boot -gui -agents "resource:com.campus.agents.ResourceAgent;backup:com.campus.agents.BackupAgent;coordinator1:com.campus.agents.CoordinatorAgent(1);coordinator2:com.campus.agents.CoordinatorAgent(2);coordinator3:com.campus.agents.CoordinatorAgent(3)"
```

Dans un second terminal, lance un étudiant dans un conteneur JADE secondaire :

```powershell
java -cp "target/classes;target/dependency/*" jade.Boot -container -host localhost -port 1099 -agents "student1:com.campus.agents.StudentAgent(0,resource)"
```

### 5. Mode Docker Compose

```powershell
docker compose up -d --build
docker compose ps
docker compose logs -f coordinators primary-resource backup-agent
```

Attends que la plateforme et les agents soient prêts avant de lancer les démonstrations.

## 🧪 Tests et démonstrations

Les commandes suivantes sont des scénarios de vérification reproductibles sur la version actuelle. Les résultats indiqués sont **attendus** ; ils ne sont pas présentés comme des captures de tests réalisées pour ce README.

| Scénario | Action | Résultat attendu |
|---|---|---|
| Réservation | Lancer un StudentAgent sur `resource` neuve | `ACCEPTED` |
| Concurrence | Envoyer plusieurs demandes à la même ressource | Une acceptée, les autres refusées |
| Lamport | Utiliser plusieurs valeurs d'horloge | Priorité selon l'horloge, puis le nom |
| Élection | Démarrer les trois coordinateurs | ID 3 élu leader si tous les IDs arrivent à temps |
| Failover | Arrêter `primary-resource` | `ACTIVATE` puis `ACTIVE` |
| Scalabilité | Démarrer 3 workers | Trois agents ressource distincts |

**Réservation**

```powershell
docker compose --profile test run --rm student-agent
```

Interromps la commande avec Ctrl+C après avoir observé la réponse : le StudentAgent conserve son comportement de réception.

**Simulation de panne**

```powershell
docker compose stop primary-resource
docker compose logs -f coordinators backup-agent
```

Une fois le backup confirmé actif, le tester explicitement :

```powershell
docker compose --profile test run --rm student-agent student backup
```

**Scalabilité horizontale**

```powershell
docker compose --profile scaling up -d --scale resource-agent=3
docker compose ps
docker compose logs resource-agent
```

Pour arrêter l'environnement de démonstration :

```powershell
docker compose --profile scaling --profile test down
```

## 📂 Structure du dépôt

```text
Projet-1/
├── src/
│   └── main/java/com/campus/agents/
│       ├── ResourceAgent.java
│       ├── StudentAgent.java
│       ├── CoordinatorAgent.java
│       └── BackupAgent.java
├── assets/                      # visuels de ce README
│   ├── campus-cloud-banner.png
│   └── campus-workflow.gif
├── pom.xml
├── Dockerfile
├── compose.yaml
├── entrypoint.sh
└── README.md
```

## 🔗 Quel rapport avec le Cloud ?

| Système distribué | Mise en pratique dans le TP |
|---|---|
| Processus autonomes | Agents Java/JADE |
| Communication réseau | Messages ACL |
| Exécution asynchrone | Behaviours JADE |
| Synchronisation | FIFO et horloges logiques |
| Coordination | Élection d'un leader |
| Résilience | Heartbeat et backup |
| Portabilité / déploiement | Image Docker et Compose |
| Scalabilité | Réplication horizontale des agents |

Les conteneurs constituent une étape vers un déploiement Cloud. Ce dépôt montre un environnement local conteneurisé, et non un déploiement attesté sur un fournisseur Cloud public.

---

<p align="center">
  <strong>Lab Cloud Computing</strong><br>
  TP 5 · Architectures distribuées · Systèmes multi-agents<br>
  <a href="https://github.com/Lab-Cloud-Computing">Organisation GitHub</a> ·
  <a href="https://github.com/Lab-Cloud-Computing/Projet-1">Dépôt du TP</a>
</p>

