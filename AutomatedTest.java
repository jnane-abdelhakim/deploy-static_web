import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

/**
 * Test automatisé pour vérifier le bon fonctionnement du serveur
 * Simule plusieurs clients jouant simultanément
 */
public class AutomatedTest {
    private static final String HOST = "localhost";
    private static final int PORT = 8888;
    private static final int NUM_CLIENTS = 3;
    
    public static void main(String[] args) {
        System.out.println("=== Test Automatisé Guess de Word ===\n");
        
        // Attendre que le serveur soit prêt
        System.out.println("Vérification de la disponibilité du serveur...");
        if (!waitForServer()) {
            System.err.println("❌ Serveur non disponible. Assurez-vous qu'il est démarré.");
            return;
        }
        System.out.println("✓ Serveur disponible\n");
        
        // Créer plusieurs clients de test
        ExecutorService executor = Executors.newFixedThreadPool(NUM_CLIENTS);
        List<Future<TestResult>> futures = new ArrayList<>();
        
        for (int i = 0; i < NUM_CLIENTS; i++) {
            final int clientNum = i + 1;
            futures.add(executor.submit(() -> runClientTest(clientNum)));
        }
        
        // Attendre les résultats
        int passed = 0;
        int failed = 0;
        
        for (int i = 0; i < futures.size(); i++) {
            try {
                TestResult result = futures.get(i).get(30, TimeUnit.SECONDS);
                if (result.success) {
                    passed++;
                    System.out.println("✓ Client " + (i + 1) + " : " + result.message);
                } else {
                    failed++;
                    System.err.println("✗ Client " + (i + 1) + " : " + result.message);
                }
            } catch (Exception e) {
                failed++;
                System.err.println("✗ Client " + (i + 1) + " : Timeout ou erreur - " + e.getMessage());
            }
        }
        
        executor.shutdown();
        
        System.out.println("\n=== Résumé des Tests ===");
        System.out.println("Réussis: " + passed + "/" + NUM_CLIENTS);
        System.out.println("Échoués: " + failed + "/" + NUM_CLIENTS);
        
        if (failed == 0) {
            System.out.println("\n🎉 Tous les tests sont passés!");
        } else {
            System.out.println("\n⚠️  Certains tests ont échoué.");
        }
    }
    
    /**
     * Vérifie si le serveur est accessible
     */
    private static boolean waitForServer() {
        for (int i = 0; i < 10; i++) {
            try (Socket socket = new Socket(HOST, PORT)) {
                return true;
            } catch (IOException e) {
                try {
                    Thread.sleep(500);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    return false;
                }
            }
        }
        return false;
    }
    
    /**
     * Exécute une série de tests pour un client
     */
    private static TestResult runClientTest(int clientNum) {
        try (Socket socket = new Socket(HOST, PORT);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));
             PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true)) {
            
            // Test 1: Réception du message de bienvenue
            String welcome = in.readLine();
            if (welcome == null || !welcome.startsWith("WELCOME")) {
                return new TestResult(false, "Pas de message WELCOME reçu");
            }
            
            // Test 2: Réception de WORDLEN
            String wordLen = in.readLine();
            if (wordLen == null || !wordLen.startsWith("WORDLEN")) {
                return new TestResult(false, "Pas de message WORDLEN reçu");
            }
            
            int wordLength = Integer.parseInt(wordLen.split(" ")[1]);
            
            // Test 3: Essai avec longueur incorrecte
            out.println("TRY ABC");
            String response = in.readLine();
            if (response == null || !response.contains("INVALID")) {
                return new TestResult(false, "Validation de longueur incorrecte échouée");
            }
            
            // Test 4: Essai avec caractères invalides
            out.println("TRY AB12C");
            response = in.readLine();
            if (response == null || !response.contains("INVALID")) {
                return new TestResult(false, "Validation de caractères invalides échouée");
            }
            
            // Test 5: Essais de mots valides
            String[] testWords = {"ARBRE", "BLANC", "CHIEN", "DROIT", "ECOLE", 
                                  "FROID", "GRAND", "HOMME", "MONDE", "ROUGE"};
            
            boolean foundWord = false;
            int attempts = 0;
            
            // Essayer différents mots jusqu'à trouver le bon ou épuiser les tentatives
            for (String word : testWords) {
                if (attempts++ > 20) break;
                
                out.println("TRY " + word);
                response = in.readLine();
                
                if (response == null) {
                    return new TestResult(false, "Pas de réponse du serveur");
                }
                
                if (response.startsWith("FEEDBACK")) {
                    // Parser le feedback
                    if (response.contains("OK_POS=" + wordLength)) {
                        foundWord = true;
                        // Attendre le message VICTORY
                        String victory = in.readLine();
                        if (victory != null && victory.startsWith("VICTORY")) {
                            return new TestResult(true, "Test complet réussi (mot trouvé: " + word + ")");
                        }
                    }
                } else if (response.startsWith("VICTORY")) {
                    // Un autre client a gagné
                    return new TestResult(true, "Test réussi (autre client a gagné)");
                } else if (response.startsWith("BROADCAST")) {
                    // Message de broadcast, continuer à lire
                    attempts--;
                    continue;
                }
                
                // Petit délai pour éviter de surcharger le serveur
                Thread.sleep(50);
            }
            
            // Test 6: Déconnexion propre
            out.println("QUIT");
            response = in.readLine();
            if (response == null || !response.equals("BYE")) {
                return new TestResult(false, "Déconnexion incorrecte (pas de BYE)");
            }
            
            return new TestResult(true, "Tests de validation et protocole réussis");
            
        } catch (Exception e) {
            return new TestResult(false, "Exception: " + e.getMessage());
        }
    }
    
    /**
     * Classe pour stocker le résultat d'un test
     */
    private static class TestResult {
        final boolean success;
        final String message;
        
        TestResult(boolean success, String message) {
            this.success = success;
            this.message = message;
        }
    }
}
