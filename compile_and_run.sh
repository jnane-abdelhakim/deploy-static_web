#!/bin/bash

echo "==================================="
echo "Guess de Word - Compilation et Test"
echo "==================================="
echo ""

# Compilation
echo "📦 Compilation des fichiers Java..."
javac GuessDeWordServer.java
if [ $? -ne 0 ]; then
    echo "❌ Erreur de compilation du serveur"
    exit 1
fi

javac TestClient.java
if [ $? -ne 0 ]; then
    echo "❌ Erreur de compilation du client"
    exit 1
fi

javac AutomatedTest.java
if [ $? -ne 0 ]; then
    echo "❌ Erreur de compilation des tests"
    exit 1
fi

echo "✓ Compilation réussie!"
echo ""

# Démarrer le serveur en arrière-plan
echo "🚀 Démarrage du serveur sur le port 8888..."
java GuessDeWordServer > server.log 2>&1 &
SERVER_PID=$!
echo "   PID du serveur: $SERVER_PID"

# Attendre que le serveur démarre
sleep 2

# Vérifier que le serveur tourne
if ! ps -p $SERVER_PID > /dev/null; then
    echo "❌ Le serveur n'a pas pu démarrer"
    cat server.log
    exit 1
fi

echo "✓ Serveur démarré"
echo ""

# Exécuter les tests automatisés
echo "🧪 Exécution des tests automatisés..."
java AutomatedTest

# Arrêter le serveur
echo ""
echo "🛑 Arrêt du serveur..."
kill $SERVER_PID 2>/dev/null

# Afficher les logs du serveur
echo ""
echo "📋 Logs du serveur:"
echo "-----------------------------------"
cat server.log
echo "-----------------------------------"

# Nettoyage
rm -f server.log

echo ""
echo "✓ Tests terminés!"
echo ""
echo "Pour lancer le serveur manuellement:"
echo "  java GuessDeWordServer"
echo ""
echo "Pour lancer un client interactif:"
echo "  java TestClient"
