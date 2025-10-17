import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Guess de Word - Serveur de jeu de devinette de mots
 * Supporte plusieurs clients en parallèle avec gestion des tentatives et feedbacks
 */
public class GuessDeWordServer {
    private static final int DEFAULT_PORT = 8888;
    private static final int DEFAULT_WORD_LENGTH = 5;
    
    private final int port;
    private final int wordLength;
    private final List<String> wordDictionary;
    private final Map<Integer, ClientHandler> clients;
    private final AtomicInteger clientIdCounter;
    private String currentSecretWord;
    private volatile boolean gameInProgress;
    private final Object gameLock = new Object();
    
    public GuessDeWordServer(int port, int wordLength) {
        this.port = port;
        this.wordLength = wordLength;
        this.wordDictionary = new ArrayList<>();
        this.clients = new ConcurrentHashMap<>();
        this.clientIdCounter = new AtomicInteger(0);
        this.gameInProgress = false;
        
        loadWordDictionary();
        startNewRound();
    }
    
    /**
     * Charge le dictionnaire de mots
     */
    private void loadWordDictionary() {
        // Mots français de 5 lettres pour le jeu
        String[] words = {
            "ARBRE", "BLANC", "CHIEN", "DROIT", "ECOLE",
            "FROID", "GRAND", "HOMME", "IMAGE", "JEUNE",
            "LIBRE", "MONDE", "NOIRE", "OCEAN", "PETIT",
            "QUEUE", "ROUGE", "SABLE", "TERRE", "USINE",
            "VACHE", "WAGON", "YACHT", "ZEBRE", "AMOUR",
            "BELLE", "CARTE", "DEBUT", "ENFIN", "FARCE",
            "GARDE", "HEURE", "IDIOT", "JUSTE", "LAMPE",
            "MARIE", "NAGER", "ORAGE", "PARLE", "QUAND",
            "RAIDE", "SALON", "TAUPE", "UNITE", "VERTE",
            "ZESTE", "AUDIO", "BANAN", "CRANE", "DOUZE",
            "ETANG", "FLEUR", "GUIDE", "HUILE", "INDEX",
            "JOUER", "KRAFT", "LIVRE", "MATIN", "NOYAU",
            "OMBRE", "PAIRE", "QUEST", "REPOS", "SIEGE",
            "TRAIN", "ULTRA", "VILLE", "WAGON", "XENON",
            "YOYO", "ZONES", "ACHAT", "BOIRE", "CREME"
        };
        
        for (String word : words) {
            if (word.length() == wordLength) {
                wordDictionary.add(word.toUpperCase());
            }
        }
        
        if (wordDictionary.isEmpty()) {
            wordDictionary.add("ARBRE");
        }
    }
    
    /**
     * Démarre une nouvelle manche
     */
    private void startNewRound() {
        synchronized (gameLock) {
            Random random = new Random();
            currentSecretWord = wordDictionary.get(random.nextInt(wordDictionary.size()));
            gameInProgress = true;
            System.out.println("Nouvelle manche commencée. Mot secret: " + currentSecretWord);
            broadcastToAll("NEWROUND WORDLEN " + wordLength);
        }
    }
    
    /**
     * Démarre le serveur
     */
    public void start() {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Serveur Guess de Word démarré sur le port " + port);
            System.out.println("Longueur des mots: " + wordLength);
            System.out.println("En attente de connexions...");
            
            while (true) {
                Socket clientSocket = serverSocket.accept();
                int clientId = clientIdCounter.incrementAndGet();
                ClientHandler handler = new ClientHandler(clientSocket, clientId);
                clients.put(clientId, handler);
                new Thread(handler).start();
                
                System.out.println("Client connecté: ID=" + clientId + 
                                   " Address=" + clientSocket.getRemoteSocketAddress());
            }
        } catch (IOException e) {
            System.err.println("Erreur du serveur: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Diffuse un message à tous les clients connectés
     */
    private void broadcastToAll(String message) {
        for (ClientHandler client : clients.values()) {
            client.sendMessage(message);
        }
    }
    
    /**
     * Valide un mot proposé
     */
    private String validateWord(String word) {
        if (word == null || word.isEmpty()) {
            return "empty_word";
        }
        
        if (word.length() != wordLength) {
            return "wrong_length";
        }
        
        for (char c : word.toCharArray()) {
            if (!Character.isLetter(c)) {
                return "bad_chars";
            }
        }
        
        return null; // Mot valide
    }
    
    /**
     * Calcule le feedback pour une tentative
     * Gère correctement les lettres dupliquées
     */
    private Feedback calculateFeedback(String guess) {
        guess = guess.toUpperCase();
        String secret = currentSecretWord;
        
        int okPos = 0;
        int okMis = 0;
        int wrong = 0;
        
        // Tableaux pour marquer les lettres utilisées
        boolean[] secretUsed = new boolean[secret.length()];
        boolean[] guessUsed = new boolean[guess.length()];
        
        // Première passe: compter les OK_POS (lettres au bon endroit)
        for (int i = 0; i < guess.length(); i++) {
            if (guess.charAt(i) == secret.charAt(i)) {
                okPos++;
                secretUsed[i] = true;
                guessUsed[i] = true;
            }
        }
        
        // Deuxième passe: compter les OK_MIS (bonnes lettres au mauvais endroit)
        for (int i = 0; i < guess.length(); i++) {
            if (!guessUsed[i]) {
                boolean found = false;
                for (int j = 0; j < secret.length(); j++) {
                    if (!secretUsed[j] && guess.charAt(i) == secret.charAt(j)) {
                        okMis++;
                        secretUsed[j] = true;
                        guessUsed[i] = true;
                        found = true;
                        break;
                    }
                }
                if (!found) {
                    wrong++;
                }
            }
        }
        
        return new Feedback(okPos, okMis, wrong);
    }
    
    /**
     * Traite une tentative de devinette
     */
    private synchronized void handleTry(ClientHandler client, String word) {
        if (!gameInProgress) {
            client.sendMessage("BROADCAST Aucune partie en cours");
            return;
        }
        
        String error = validateWord(word);
        if (error != null) {
            client.sendMessage("INVALID " + error);
            return;
        }
        
        word = word.toUpperCase();
        Feedback feedback = calculateFeedback(word);
        
        // Envoyer le feedback au client
        client.sendMessage("FEEDBACK OK_POS=" + feedback.okPos + 
                          " OK_MIS=" + feedback.okMis + 
                          " WRONG=" + feedback.wrong);
        
        // Vérifier si c'est la bonne réponse
        if (feedback.okPos == wordLength) {
            gameInProgress = false;
            broadcastToAll("VICTORY " + client.clientId + " ANSWER " + currentSecretWord);
            System.out.println("Client " + client.clientId + " a gagné! Mot: " + currentSecretWord);
            
            // Démarrer une nouvelle manche après un court délai
            new Thread(() -> {
                try {
                    Thread.sleep(2000);
                    startNewRound();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }).start();
        }
    }
    
    /**
     * Gestionnaire de client individuel
     */
    private class ClientHandler implements Runnable {
        private final Socket socket;
        private final int clientId;
        private BufferedReader in;
        private PrintWriter out;
        private volatile boolean running;
        
        public ClientHandler(Socket socket, int clientId) {
            this.socket = socket;
            this.clientId = clientId;
            this.running = true;
        }
        
        @Override
        public void run() {
            try {
                in = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));
                out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);
                
                // Envoyer le message de bienvenue
                sendMessage("WELCOME " + clientId);
                sendMessage("WORDLEN " + wordLength);
                
                // Boucle principale de traitement des commandes
                String line;
                while (running && (line = in.readLine()) != null) {
                    line = line.trim();
                    if (line.isEmpty()) {
                        continue;
                    }
                    
                    System.out.println("Client " + clientId + " > " + line);
                    
                    if (line.equals("QUIT")) {
                        sendMessage("BYE");
                        break;
                    } else if (line.startsWith("TRY ")) {
                        String word = line.substring(4).trim();
                        handleTry(this, word);
                    } else {
                        sendMessage("INVALID unknown_command");
                    }
                }
            } catch (IOException e) {
                System.err.println("Erreur avec client " + clientId + ": " + e.getMessage());
            } finally {
                disconnect();
            }
        }
        
        public void sendMessage(String message) {
            if (out != null && !socket.isClosed()) {
                out.println(message);
            }
        }
        
        private void disconnect() {
            running = false;
            clients.remove(clientId);
            
            try {
                if (in != null) in.close();
                if (out != null) out.close();
                if (socket != null && !socket.isClosed()) socket.close();
            } catch (IOException e) {
                System.err.println("Erreur lors de la déconnexion du client " + clientId);
            }
            
            System.out.println("Client " + clientId + " déconnecté");
            broadcastToAll("BROADCAST Client " + clientId + " s'est déconnecté");
        }
    }
    
    /**
     * Classe pour encapsuler le feedback
     */
    private static class Feedback {
        final int okPos;
        final int okMis;
        final int wrong;
        
        Feedback(int okPos, int okMis, int wrong) {
            this.okPos = okPos;
            this.okMis = okMis;
            this.wrong = wrong;
        }
    }
    
    /**
     * Point d'entrée principal
     */
    public static void main(String[] args) {
        int port = DEFAULT_PORT;
        int wordLength = DEFAULT_WORD_LENGTH;
        
        // Parse des arguments de ligne de commande
        for (int i = 0; i < args.length; i++) {
            if (args[i].equals("--port") && i + 1 < args.length) {
                try {
                    port = Integer.parseInt(args[i + 1]);
                    i++;
                } catch (NumberFormatException e) {
                    System.err.println("Port invalide: " + args[i + 1]);
                }
            } else if (args[i].equals("--wordlength") && i + 1 < args.length) {
                try {
                    wordLength = Integer.parseInt(args[i + 1]);
                    i++;
                } catch (NumberFormatException e) {
                    System.err.println("Longueur de mot invalide: " + args[i + 1]);
                }
            }
        }
        
        GuessDeWordServer server = new GuessDeWordServer(port, wordLength);
        server.start();
    }
}
