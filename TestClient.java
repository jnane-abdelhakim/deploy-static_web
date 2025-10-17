import java.io.*;
import java.net.*;
import java.util.Scanner;

/**
 * Client de test pour le serveur Guess de Word
 * Permet de se connecter et de jouer interactivement
 */
public class TestClient {
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private volatile boolean running;
    
    public TestClient(String host, int port) throws IOException {
        socket = new Socket(host, port);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));
        out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);
        running = true;
    }
    
    /**
     * Thread pour recevoir les messages du serveur
     */
    private class ServerListener implements Runnable {
        @Override
        public void run() {
            try {
                String message;
                while (running && (message = in.readLine()) != null) {
                    System.out.println("← Serveur: " + message);
                    
                    if (message.equals("BYE")) {
                        running = false;
                        break;
                    }
                }
            } catch (IOException e) {
                if (running) {
                    System.err.println("Erreur de réception: " + e.getMessage());
                }
            }
        }
    }
    
    /**
     * Envoie un message au serveur
     */
    public void sendMessage(String message) {
        out.println(message);
        System.out.println("→ Client: " + message);
    }
    
    /**
     * Lance le client interactif
     */
    public void start() {
        // Démarrer le thread d'écoute du serveur
        Thread listenerThread = new Thread(new ServerListener());
        listenerThread.start();
        
        // Lire les entrées utilisateur
        Scanner scanner = new Scanner(System.in);
        System.out.println("\n=== Client Guess de Word ===");
        System.out.println("Commandes disponibles:");
        System.out.println("  TRY <mot>  - Essayer un mot");
        System.out.println("  QUIT       - Quitter le jeu");
        System.out.println("============================\n");
        
        while (running) {
            if (scanner.hasNextLine()) {
                String input = scanner.nextLine().trim();
                if (!input.isEmpty()) {
                    sendMessage(input);
                    
                    if (input.equals("QUIT")) {
                        break;
                    }
                }
            }
        }
        
        // Nettoyage
        try {
            scanner.close();
            listenerThread.join(2000);
            in.close();
            out.close();
            socket.close();
        } catch (Exception e) {
            System.err.println("Erreur lors de la fermeture: " + e.getMessage());
        }
    }
    
    public static void main(String[] args) {
        String host = "localhost";
        int port = 8888;
        
        // Parse des arguments
        for (int i = 0; i < args.length; i++) {
            if (args[i].equals("--host") && i + 1 < args.length) {
                host = args[i + 1];
                i++;
            } else if (args[i].equals("--port") && i + 1 < args.length) {
                try {
                    port = Integer.parseInt(args[i + 1]);
                    i++;
                } catch (NumberFormatException e) {
                    System.err.println("Port invalide: " + args[i + 1]);
                }
            }
        }
        
        try {
            System.out.println("Connexion au serveur " + host + ":" + port + "...");
            TestClient client = new TestClient(host, port);
            client.start();
        } catch (IOException e) {
            System.err.println("Impossible de se connecter au serveur: " + e.getMessage());
            System.err.println("Assurez-vous que le serveur est démarré.");
        }
    }
}
