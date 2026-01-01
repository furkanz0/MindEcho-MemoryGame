package renkhafizaoyunu;

import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class Controller {

    private Model model;
    private View view;
    private SoundManager soundManager;

    private int playerIndex = 0;
    private boolean isPlayerTurn = false;
    private boolean isGameRunning = false;

    private Timer turnTimer;
    private int timeLeft;
    private final int MAX_TIME = 100;

    public Controller(Model model, View view) {
        this.model = model;
        this.view = view;
        this.soundManager = new SoundManager();

        initListeners();
        initTimer();
    }

    private void initListeners() {

        view.addHelpListener(e -> {
            String rules = "<html><body style='width: 400px; font-family: sans-serif; padding: 10px;'>"
                    + // Başlık
                    "<h1 style='text-align: center; color: #3498DB;'>🎮 HOW TO PLAY</h1>"
                    + "<p style='text-align: center;'>Welcome to <b>Mind Echo</b>! Test your memory limits.</p><hr>"
                    + // Oyun Modları Bölümü
                    "<h3>🚀 GAME MODES</h3>"
                    + "<ul>"
                    + "<li><b>Classic Mode:</b> Watch the sequence and repeat it exactly as shown.</li>"
                    + "<li><b>Reverse Mode:</b> Wait for the sequence to end, then repeat it in <font color='red'><b>REVERSE</b></font> order (Last → First).</li>"
                    + "<li><b>Chaos Mode:</b> Buttons <b>shuffle positions</b> after every turn! Trust the colors, not the locations.</li>"
                    + "</ul>"
                    + // Mekanikler Bölümü
                    "<h3>❤️ LIVES & TIMER</h3>"
                    + "<ul>"
                    + "<li>You start with <b>3 Lives</b>.</li>"
                    + "<li>You lose a life if you click the wrong color or <b>run out of time</b>.</li>"
                    + "<li><b>Bonus:</b> Every 3 levels, you gain an extra life!</li>"
                    + "</ul>"
                    + // Joker Bölümü
                    "<h3>🃏 JOKER</h3>"
                    + "<p>Stuck on a hard level? Click the <b>JOKER</b> button to verify the sequence automatically and skip the turn. Use it wisely!</p>"
                    + "<br><p style='text-align: center;'><i>Good Luck!</i></p>"
                    + "</body></html>";

            JOptionPane.showMessageDialog(view, rules, "Game Instructions", JOptionPane.INFORMATION_MESSAGE);
        });

        view.addColorButtonListener(new ColorButtonListener());

        view.addStartListener(e -> {
            int selectedMode = view.getSelectedModeIndex();
            if (selectedMode == 1) {
                model.setGameMode(Model.GameMode.TERSINE);
            } else if (selectedMode == 2) {
                model.setGameMode(Model.GameMode.KAOS);
            } else {
                model.setGameMode(Model.GameMode.KLASIK);
            }

            view.showGame();
            startGame();
        });

        view.addBackListener(e -> {
            isGameRunning = false;
            if (turnTimer != null) {
                turnTimer.stop();
            }
            view.showMenu();
        });

        view.addSettingsListener(e -> view.showSettings());

        view.addGameOverListeners(
                e -> {
                    view.showGame();
                    startGame();
                },
                e -> view.showMenu()
        );

        view.addJokerListener(e -> {
            if (isPlayerTurn && isGameRunning && model.hasJoker()) {
                model.useJoker();
                view.updateJokerButton(model.getJokers());
                turnTimer.stop();
                isPlayerTurn = false;

                SwingUtilities.invokeLater(()
                        -> view.flashStatus("JOKER!", Color.MAGENTA, () -> new Thread(() -> {
                    try {
                        playSequence();
                        if (isGameRunning) {
                            startPlayerTurn();
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }).start())
                );
            }
        });

        view.addSaveSettingsListener(e -> {
            int diff = view.getSelectedDifficultyIndex();
            if (diff == 0) {
                model.setDifficulty(Model.Difficulty.KOLAY);
            } else if (diff == 1) {
                model.setDifficulty(Model.Difficulty.NORMAL);
            } else {
                model.setDifficulty(Model.Difficulty.ZOR);
            }
            view.showMenu();
        });
    }

    private void initTimer() {
        turnTimer = new Timer(50, e -> {
            if (isPlayerTurn && isGameRunning) {
                timeLeft--;
                view.updateTimer(timeLeft);
                if (timeLeft <= 0) {
                    ((Timer) e.getSource()).stop();
                    handleWrongClick();
                }
            }
        });
    }

    private void startGame() {
        isGameRunning = true;
        model.resetGame();
        view.resetGrid();
        view.updateScore(0);
        view.updateLives(model.getLives());
        view.updateJokerButton(model.getJokers());
        view.updateTimer(MAX_TIME);
        view.updateHighScore(model.getHighScore(), model.getHighScoreName());
        view.updateHistory(model.getHistoryList());

        new Thread(() -> {
            playOpeningAnimation();
            nextLevel();
        }).start();
    }

    private void playOpeningAnimation() {
        try {
            String modName = (model.getGameMode() == Model.GameMode.TERSINE) ? "REVERSE"
                    : (model.getGameMode() == Model.GameMode.KAOS) ? "CHAOS" : "CLASSIC";

            SwingUtilities.invokeLater(() -> view.flashStatus(modName + " MODE", Color.WHITE));
            Thread.sleep(1500);

            for (int i = 0; i < 4; i++) {
                if (!isGameRunning) {
                    return;
                }
                soundManager.playNote(i);
                view.flashButton(i);
                Thread.sleep(150);
                view.dimButton(i);
            }
            Thread.sleep(500);
        } catch (Exception ignored) {
        }
    }

    private void nextLevel() {
        if (!isGameRunning) {
            return;
        }

        try {
            isPlayerTurn = false;
            playerIndex = 0;
            Thread.sleep(200);

            if (model.getScore() > 0 && model.getScore() % 3 == 0) {
                model.increaseLife();
                SwingUtilities.invokeLater(() -> {
                    view.updateLives(model.getLives());
                    view.flashStatus("EXTRA LIFE!", Color.PINK);
                });
                soundManager.playBonusSound();
                Thread.sleep(1500);
            }

            if (!isGameRunning) {
                return;
            }
            int currentLevel = model.getScore() + 1;

            SwingUtilities.invokeLater(() -> {
                view.resetGrid();
                view.initBreadcrumbs(currentLevel);
                view.flashStatus("LEVEL " + currentLevel, Color.YELLOW);
                view.updateScore(model.getScore());
                view.updateTimer(MAX_TIME);
            });

            Thread.sleep(1500);
            model.generateNewSequence(currentLevel);
            Thread.sleep(500);

            playSequence();

            if (isGameRunning) {
                startPlayerTurn();
            }

        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    private void startPlayerTurn() {
        SwingUtilities.invokeLater(() -> {
            if (!isGameRunning) {
                return;
            }
            if (model.getGameMode() == Model.GameMode.KAOS) {
                view.shuffleGrid();
            }

            isPlayerTurn = true;
            int delay = (model.getDifficulty() == Model.Difficulty.ZOR) ? 25
                    : (model.getDifficulty() == Model.Difficulty.KOLAY) ? 80 : 50;

            turnTimer.setDelay(delay);
            timeLeft = MAX_TIME;
            view.updateTimer(timeLeft);
            turnTimer.start();
        });
    }

    private void playSequence() throws InterruptedException {
        int speed, gap;
        switch (model.getDifficulty()) {
            case KOLAY:
                speed = Math.max(500, 1500 - (model.getScore() * 50));
                gap = 400;
                break;
            case ZOR:
                speed = Math.max(200, 500 - (model.getScore() * 80));
                gap = 80;
                break;
            default:
                speed = Math.max(350, 1000 - (model.getScore() * 80));
                gap = 150;
                break;
        }

        for (int colorIndex : model.getGameSequence()) {
            if (!isGameRunning) {
                return;
            }
            soundManager.playNote(colorIndex);
            view.flashButton(colorIndex);
            Thread.sleep(speed);
            view.dimButton(colorIndex);
            Thread.sleep(gap);
        }
    }

    class ColorButtonListener implements ActionListener {

        @Override
        public void actionPerformed(ActionEvent e) {
            if (!isPlayerTurn || !isGameRunning || view.isInputBlocked()) {
                return;
            }

            int clickedColorIndex = Integer.parseInt(e.getActionCommand());
            ArrayList<Integer> sequence = model.getGameSequence();
            if (playerIndex >= sequence.size()) {
                return;
            }

            int correctColorIndex = (model.getGameMode() == Model.GameMode.TERSINE)
                    ? sequence.get(sequence.size() - 1 - playerIndex)
                    : sequence.get(playerIndex);

            boolean isCorrect = (clickedColorIndex == correctColorIndex);

            new Thread(() -> {
                if (isCorrect) {
                    soundManager.playNote(clickedColorIndex);
                }

                view.flashButton(clickedColorIndex);
                view.animatePiano(clickedColorIndex, isCorrect ? Color.decode("#2ECC71") : Color.decode("#E74C3C"));
                if (!isCorrect) {
                    view.animatePiano(correctColorIndex, Color.decode("#2ECC71"));
                }

                try {
                    Thread.sleep(200);
                } catch (Exception ex) {
                }
                view.dimButton(clickedColorIndex);
            }).start();

            if (isCorrect) {
                timeLeft = MAX_TIME;
                view.updateTimer(timeLeft);
                playerIndex++;
                view.updateBreadcrumbs(playerIndex);

                if (playerIndex == sequence.size()) {
                    turnTimer.stop();
                    model.incrementScore();
                    isPlayerTurn = false;
                    SwingUtilities.invokeLater(() -> {
                        view.flashStatus("CORRECT!", Color.CYAN, () -> new Thread(Controller.this::nextLevel).start());
                        view.updateScore(model.getScore());
                    });
                }
            } else {
                handleWrongClick();
            }
        }
    }

    private void handleWrongClick() {
        if (turnTimer.isRunning()) {
            turnTimer.stop();
        }
        view.flashBreadcrumbsError();
        model.decreaseLife();
        view.updateLives(model.getLives());
        soundManager.playErrorSound();
        view.shakeWindow();

        if (model.isAlive()) {
            new Thread(() -> {
                try {
                    isPlayerTurn = false;
                    playerIndex = 0;
                    SwingUtilities.invokeLater(() -> {
                        view.flashStatus("WRONG!", Color.RED);
                        view.updateBreadcrumbs(0);
                    });
                    Thread.sleep(1500);
                    if (!isGameRunning) {
                        return;
                    }
                    playSequence();
                    if (isGameRunning) {
                        startPlayerTurn();
                    }
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }).start();
        } else {
            gameOver();
        }
    }

    private void gameOver() {
        isPlayerTurn = false;
        isGameRunning = false;
        if (turnTimer != null) {
            turnTimer.stop();
        }

        if (model.isNewRecord()) {
            String name = view.showNameInputDialog();
            model.saveScore(name);
        } else {
            model.saveScore(null);
        }

        view.updateHighScore(model.getHighScore(), model.getHighScoreName());
        view.updateHistory(model.getHistoryList());
        view.showGameOver(model.getScore(), model.getHighScore(), model.getHighScoreName());
    }
}
