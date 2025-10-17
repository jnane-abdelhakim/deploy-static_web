# Guess de Word - Serveur de Jeu Réseau

Un jeu de devinette de mots en réseau inspiré de Wordle, développé en Java avec support multi-clients.

## 📋 Description

Le serveur choisit un mot secret aléatoire (par défaut 5 lettres) et les clients tentent de le deviner. À chaque essai, le serveur indique :
- **OK_POS** : lettres correctes à la bonne position
- **OK_MIS** : lettres correctes à la mauvaise position  
- **WRONG** : lettres absentes du mot

Le premier client qui trouve le mot gagne la manche, et une nouvelle manche démarre automatiquement.

## 🚀 Compilation et Exécution

### Compiler les fichiers

```bash
javac GuessDeWordServer.java
javac TestClient.java
```

### Démarrer le serveur

```bash
# Port par défaut (8888) et longueur de mot par défaut (5)
java GuessDeWordServer

# Personnaliser le port et la longueur des mots
java GuessDeWordServer --port 9999 --wordlength 6
```

### Démarrer des clients

Dans des terminaux séparés :

```bash
# Client 1
java TestClient

# Client 2  
java TestClient

# Client avec paramètres personnalisés
java TestClient --host localhost --port 9999
```

## 📡 Protocole de Communication

### Messages Serveur → Client

| Message | Description |
|---------|-------------|
| `WELCOME <clientId>` | Message de bienvenue avec ID unique |
| `WORDLEN <n>` | Annonce la longueur du mot secret |
| `FEEDBACK OK_POS=<x> OK_MIS=<y> WRONG=<z>` | Résultat d'une tentative |
| `INVALID <raison>` | Tentative invalide (wrong_length, bad_chars, etc.) |
| `VICTORY <clientId> ANSWER <mot>` | Annonce le gagnant et révèle le mot |
| `BROADCAST <text>` | Message d'information général |
| `NEWROUND WORDLEN <n>` | Nouvelle manche commencée |
| `BYE` | Confirmation de déconnexion |

### Messages Client → Serveur

| Message | Description |
|---------|-------------|
| `TRY <mot>` | Proposer un mot |
| `QUIT` | Se déconnecter |

## 🎮 Exemple de Session

```
← Serveur: WELCOME 1
← Serveur: WORDLEN 5
→ Client: TRY ARBRE
← Serveur: FEEDBACK OK_POS=2 OK_MIS=1 WRONG=2
→ Client: TRY BLANC
← Serveur: FEEDBACK OK_POS=5 OK_MIS=0 WRONG=0
← Serveur: VICTORY 1 ANSWER BLANC
← Serveur: NEWROUND WORDLEN 5
```

## 🔧 Fonctionnalités Principales

### ✅ Gestion Multi-Clients
- Support de N clients simultanés (N ≥ 2)
- Threads séparés pour chaque client
- Gestion propre des déconnexions

### ✅ Validation des Mots
- Vérification de la longueur
- Vérification des caractères alphabétiques
- Messages d'erreur descriptifs

### ✅ Algorithme de Feedback Intelligent
Gère correctement les lettres dupliquées :
1. **Première passe** : Identifie les lettres à la bonne position (OK_POS)
2. **Deuxième passe** : Identifie les lettres mal placées (OK_MIS) parmi celles restantes
3. **Résultat** : Compte les lettres absentes (WRONG)

**Exemple avec lettres dupliquées :**
- Mot secret : `BANAN`
- Tentative : `NABAB`
- Résultat : `OK_POS=1 OK_MIS=3 WRONG=1`

### ✅ Système de Manches
- Nouvelle manche automatique après chaque victoire
- Délai de 2 secondes entre les manches
- Mot secret différent à chaque fois

### ✅ Broadcast d'Événements
- Notification de victoire à tous les clients
- Information de déconnexion
- Messages de nouvelle manche

## 📝 Cas de Test

### Test 1 : Longueur Incorrecte
```
→ TRY ABC
← INVALID wrong_length
```

### Test 2 : Caractères Invalides
```
→ TRY AB123
← INVALID bad_chars
```

### Test 3 : Lettres Dupliquées
```
Secret: BANAN
→ TRY NABAB
← FEEDBACK OK_POS=1 OK_MIS=3 WRONG=1
```

### Test 4 : Multi-Clients
- Client 1 trouve le mot en premier
- Tous les clients reçoivent `VICTORY 1 ANSWER <mot>`
- Si Client 2 essaie après, il reçoit un message de nouvelle manche

### Test 5 : Déconnexion
- Un client envoie `QUIT`
- Les autres clients continuent à jouer normalement
- Déconnexion brutale gérée proprement

## 🏗️ Architecture

### GuessDeWordServer.java
- **Classe principale** : Gère le serveur socket et l'état du jeu
- **ClientHandler** : Thread par client pour gérer les communications
- **loadWordDictionary()** : Charge les mots français de 5 lettres
- **calculateFeedback()** : Algorithme de calcul avec gestion des doublons
- **startNewRound()** : Initialise une nouvelle manche

### TestClient.java
- Client de test interactif
- Thread d'écoute pour les messages serveur
- Interface console simple

## 🔒 Encodage

- Toutes les communications utilisent **UTF-8**
- Chaque ligne se termine par `\n`
- Une commande par ligne

## 📚 Dictionnaire

Le serveur inclut un dictionnaire de mots français de 5 lettres :
- ARBRE, BLANC, CHIEN, DROIT, ECOLE, FROID, GRAND, HOMME...
- Plus de 70 mots disponibles
- Extensible facilement dans `loadWordDictionary()`

## 🎯 Options de Configuration

| Option | Valeur par défaut | Description |
|--------|------------------|-------------|
| `--port` | 8888 | Port d'écoute du serveur |
| `--wordlength` | 5 | Longueur des mots secrets |

## 🐛 Gestion des Erreurs

- Connexion/déconnexion brutale gérée
- Validation stricte des entrées
- Messages d'erreur explicites
- Logs serveur pour le debug
- Synchronisation pour éviter les race conditions

## 📊 Logs Serveur

Le serveur affiche :
- Connexion/déconnexion des clients avec ID et adresse
- Mot secret de chaque manche (pour debug)
- Commandes reçues des clients
- Annonce des gagnants

```
Serveur Guess de Word démarré sur le port 8888
Longueur des mots: 5
Nouvelle manche commencée. Mot secret: BLANC
Client connecté: ID=1 Address=/127.0.0.1:54321
Client 1 > TRY ARBRE
Client 1 a gagné! Mot: BLANC
```

## 🚦 Prochaines Améliorations Possibles

- [ ] Chargement du dictionnaire depuis un fichier externe
- [ ] Statistiques par client (nombre de victoires, essais moyens)
- [ ] Limite de temps par manche
- [ ] Mode de jeu avec indices
- [ ] Support de différentes langues
- [ ] Interface graphique pour le client
- [ ] Système de scores et classement

## 👨‍💻 Développement

Le code est structuré pour être facilement extensible :
- Ajout de nouvelles commandes dans la boucle de traitement
- Modification du dictionnaire dans `loadWordDictionary()`
- Ajustement des règles dans `calculateFeedback()`

## 📄 Licence

Projet éducatif - Libre d'utilisation et de modification.
