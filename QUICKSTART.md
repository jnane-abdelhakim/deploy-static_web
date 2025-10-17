# 🚀 Guide de Démarrage Rapide - Guess de Word

## ⚡ Démarrage en 3 Étapes

### 1. Compiler les fichiers Java

```bash
javac GuessDeWordServer.java
javac TestClient.java
```

### 2. Démarrer le serveur

Dans un terminal :

```bash
java GuessDeWordServer
```

Vous devriez voir :

```
Nouvelle manche commencée. Mot secret: XXXXX
Serveur Guess de Word démarré sur le port 8888
Longueur des mots: 5
En attente de connexions...
```

### 3. Lancer des clients

Dans d'autres terminaux (au moins 2) :

```bash
java TestClient
```

## 🎮 Comment Jouer

Une fois connecté, vous verrez :

```
← Serveur: WELCOME 1
← Serveur: WORDLEN 5
```

Tentez de deviner le mot avec `TRY` :

```
TRY ARBRE
← Serveur: FEEDBACK OK_POS=2 OK_MIS=1 WRONG=2
```

Continuez jusqu'à trouver le bon mot :

```
TRY BLANC
← Serveur: FEEDBACK OK_POS=5 OK_MIS=0 WRONG=0
← Serveur: VICTORY 1 ANSWER BLANC
```

Pour quitter :

```
QUIT
← Serveur: BYE
```

## 🧪 Test Automatique

Pour tester automatiquement avec plusieurs clients :

```bash
# Méthode 1 : Script tout-en-un
./compile_and_run.sh

# Méthode 2 : Manuel
java GuessDeWordServer &
java AutomatedTest
```

## 📊 Interprétation du Feedback

| Code | Signification | Exemple |
|------|---------------|---------|
| OK_POS | Lettre correcte, bonne position | Mot: BLANC, Essai: BLANC → OK_POS=5 |
| OK_MIS | Lettre correcte, mauvaise position | Mot: BLANC, Essai: NACRE → OK_MIS=2 (A,C) |
| WRONG | Lettre absente du mot | Mot: BLANC, Essai: TENIR → WRONG=4 (T,E,I,R) |

## 🔧 Options Avancées

### Changer le port du serveur

```bash
java GuessDeWordServer --port 9999
```

### Changer la longueur des mots

```bash
java GuessDeWordServer --wordlength 6
```

### Client sur un serveur distant

```bash
java TestClient --host 192.168.1.100 --port 9999
```

## 💡 Exemples de Parties

### Exemple 1 : Victoire Simple

```
→ TRY ARBRE
← FEEDBACK OK_POS=1 OK_MIS=2 WRONG=2

→ TRY BLANC
← FEEDBACK OK_POS=5 OK_MIS=0 WRONG=0
← VICTORY 1 ANSWER BLANC
← NEWROUND WORDLEN 5
```

### Exemple 2 : Lettres Dupliquées

Mot secret : **BANAN**

```
→ TRY NABAB
← FEEDBACK OK_POS=1 OK_MIS=3 WRONG=1

Explication:
- N en position 0 : WRONG (N est en position 4 dans BANAN)
- A en position 1 : OK_POS ✓
- B en position 2 : OK_MIS (B existe mais ailleurs)
- A en position 3 : OK_MIS (A existe mais ailleurs)
- B en position 4 : OK_MIS (B existe mais ailleurs)
```

### Exemple 3 : Erreurs Courantes

```
→ TRY ABC
← INVALID wrong_length

→ TRY AB123
← INVALID bad_chars

→ TRY HELLO
← FEEDBACK OK_POS=0 OK_MIS=0 WRONG=5
```

## 🐛 Dépannage

### Le serveur ne démarre pas

```bash
# Vérifier si le port est déjà utilisé
netstat -an | grep 8888

# Utiliser un autre port
java GuessDeWordServer --port 9999
```

### Le client ne se connecte pas

```bash
# Vérifier que le serveur est démarré
ps aux | grep GuessDeWordServer

# Vérifier la connectivité
telnet localhost 8888
```

### Erreur de compilation

```bash
# Vérifier la version de Java (minimum Java 8)
java -version
javac -version

# Nettoyer et recompiler
rm -f *.class
javac GuessDeWordServer.java TestClient.java
```

## 📝 Dictionnaire de Mots

Le serveur utilise un dictionnaire de mots français de 5 lettres :

ARBRE, BLANC, CHIEN, DROIT, ECOLE, FROID, GRAND, HOMME, IMAGE, JEUNE, LIBRE, MONDE, NOIRE, OCEAN, PETIT, QUEUE, ROUGE, SABLE, TERRE, USINE, VACHE, WAGON, YACHT, ZEBRE, AMOUR, BELLE, CARTE, DEBUT, ENFIN, FARCE, GARDE, HEURE, IDIOT, JUSTE, LAMPE, MARIE, NAGER, ORAGE, PARLE, QUAND, RAIDE, SALON, TAUPE, UNITE, VERTE, ZESTE, AUDIO, BANAN, CRANE, DOUZE, ETANG, FLEUR, GUIDE, HUILE, INDEX, JOUER, KRAFT, LIVRE, MATIN, NOYAU, OMBRE, PAIRE, QUEST, REPOS, SIEGE, TRAIN, ULTRA, VILLE, WAGON, XENON, YOYO, ZONES, ACHAT, BOIRE, CREME

## 🎯 Conseils de Stratégie

1. **Commencez par des mots avec des lettres communes** : ARBRE, MONDE, CARTE
2. **Utilisez le feedback** : Éliminez les lettres WRONG
3. **Positionnez les OK_MIS** : Testez différentes positions
4. **Attention aux doublons** : Une lettre peut apparaître plusieurs fois

## 🏆 Modes de Jeu Suggérés

### Mode Compétition
- 2+ joueurs
- Premier à trouver gagne
- Nouvelle manche automatique

### Mode Coopération
- Partagez vos feedbacks (hors application)
- Travaillez ensemble pour trouver le mot

### Mode Challenge
- Limitez-vous à 6 essais maximum
- Comptez vos victoires

Amusez-vous bien ! 🎮
