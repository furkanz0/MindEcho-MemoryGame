package renkhafizaoyunu;

import java.io.*;
import java.util.ArrayList;
import java.util.Random;

public class Model {

    public enum GameMode { KLASIK, TERSINE, KAOS }
    public enum Difficulty { KOLAY, NORMAL, ZOR }

    private GameMode currentMode = GameMode.KLASIK;
    private Difficulty difficulty = Difficulty.NORMAL;

    private ArrayList<Integer> gameSequence;
    private int currentScore;
    private Random random;

    // Skor ve Geçmiş
    private int highScore = 0;
    private String highScoreName = "Player";
    private ArrayList<String> historyList;
    
    private final String HISTORY_FILE = "gecmis_oyunlar.txt";
    private final String HIGHSCORE_FILE = "highscore.txt";

    // Can ve Joker
    private int lives;
    private final int STARTING_LIVES = 3;
    private int jokers;
    private final int STARTING_JOKERS = 1;

    public Model() {
        gameSequence = new ArrayList<>();
        historyList = new ArrayList<>();
        random = new Random();
        currentScore = 0;

        loadHighScoreFromFile();
        loadHistoryFromFile();

        lives = STARTING_LIVES;
        jokers = STARTING_JOKERS;
    }

    public void resetGame() {
        gameSequence.clear();
        currentScore = 0;
        lives = STARTING_LIVES;
        jokers = STARTING_JOKERS;
    }

    public void generateNewSequence(int length) {
        gameSequence.clear();
        for (int i = 0; i < length; i++) {
            gameSequence.add(random.nextInt(4));
        }
    }

    // --- MODE & DIFFICULTY ---
    public void setGameMode(GameMode mode) { this.currentMode = mode; }
    public GameMode getGameMode() { return currentMode; }
    
    public void setDifficulty(Difficulty d) { this.difficulty = d; }
    public Difficulty getDifficulty() { return difficulty; }

    // --- LIVES & JOKER ---
    public int getLives() { return lives; }
    public void decreaseLife() { lives--; }
    public void increaseLife() { lives++; }
    public boolean isAlive() { return lives > 0; }
    
    public int getJokers() { return jokers; }
    public void useJoker() { if (jokers > 0) jokers--; }
    public boolean hasJoker() { return jokers > 0; }

    // --- SCORE SYSTEM ---
    public int getScore() { return currentScore; }
    public void incrementScore() { currentScore++; }
    
    public boolean isNewRecord() { return currentScore > highScore; }

    public void saveScore(String playerName) {
        boolean hasName = (playerName != null && !playerName.trim().isEmpty());
        String nameToSave = hasName ? playerName : "Player";

        // 1. High Score Kaydı (Değişmedi)
        if (currentScore > highScore) {
            highScore = currentScore;
            highScoreName = nameToSave;
            saveHighScoreToFile();
        }

        // 2. Geçmişe Kayıt 
        
        // A) Oyun Modunu Metne Çevir
        String modeStr = "Classic";
        if (currentMode == GameMode.TERSINE) {
            modeStr = "Reverse";
        } else if (currentMode == GameMode.KAOS) {
            modeStr = "Chaos";
        }

        // B) Zorluk Seviyesini Metne Çevir (YENİ EKLENDİ)
        String diffStr = "Normal";
        if (difficulty == Difficulty.KOLAY) {
            diffStr = "Easy";
        } else if (difficulty == Difficulty.ZOR) {
            diffStr = "Hard";
        }

        // C) Formatı Birleştir: Örn -> "8 Points (Classic - Hard)"
        String entry;
        if (hasName) {
            entry = String.format("%s | %d Points (%s - %s)", playerName, currentScore, modeStr, diffStr);
        } else {
            entry = String.format("%d Points (%s - %s)", currentScore, modeStr, diffStr);
        }

        // Listeye ve dosyaya ekle
        historyList.add(0, entry);
        saveHistoryLineToFile(entry);
    }

    // --- FILE OPERATIONS ---
    private void saveHistoryLineToFile(String entry) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(HISTORY_FILE, true))) {
            writer.write(entry);
            writer.newLine();
        } catch (IOException e) { e.printStackTrace(); }
    }

    private void loadHistoryFromFile() {
        File file = new File(HISTORY_FILE);
        if (!file.exists()) return;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                historyList.add(0, line);
            }
        } catch (IOException e) { e.printStackTrace(); }
    }

    private void loadHighScoreFromFile() {
        File file = new File(HIGHSCORE_FILE);
        if (!file.exists()) return;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine();
            if (line != null && !line.isEmpty()) {
                if (line.contains(":")) {
                    String[] parts = line.split(":");
                    highScoreName = parts[0];
                    highScore = Integer.parseInt(parts[1]);
                } else {
                    highScore = Integer.parseInt(line.trim());
                    highScoreName = "Player";
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void saveHighScoreToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(HIGHSCORE_FILE))) {
            writer.write(highScoreName + ":" + highScore);
        } catch (IOException e) { e.printStackTrace(); }
    }

    // --- GETTERS ---
    public int getHighScore() { return highScore; }
    public String getHighScoreName() { return highScoreName; }
    public ArrayList<String> getHistoryList() { return historyList; }
    public ArrayList<Integer> getGameSequence() { return gameSequence; }
}