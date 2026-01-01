package renkhafizaoyunu;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Ellipse2D;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

public class View extends JFrame {

    private CardLayout cardLayout;
    private JPanel mainPanel;

    // --- COLORS ---
    private final Color COLOR_BG = Color.decode("#1E1E1E");
    private final Color COLOR_PANEL = new Color(30, 30, 30);
    private final Color COLOR_ACCENT = Color.decode("#3498DB");
    private final Color COLOR_TEXT = Color.WHITE;

    private final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 52);
    private final Font FONT_NORMAL = new Font("Segoe UI", Font.BOLD, 18);
    private final Font FONT_FLASH = new Font("Segoe UI", Font.BOLD, 48);

    // --- COMPONENTS ---
    private RoundButton[] colorButtons;
    private JPanel gridPanel;
    private JLabel centerMessageLabel;
    private JLabel scoreLabel;
    private JLabel livesLabel;
    private JLabel highScoreLabel;
    private JTextArea historyArea;
    private ModernButton backButton, jokerButton, startButton, settingsButton, exitButton, saveSettingsButton, btnPlayAgain, btnMenuFromOver, helpButton;
    private JProgressBar timerBar;
    private PianoPanel pianoPanel;
    private BreadcrumbPanel breadcrumbPanel;
    private JLabel finalScoreLabel, finalHighScoreLabel;

    // --- INPUTS ---
    private JComboBox<String> modeBox, difficultyBox;

    private final Color[] baseColors = {new Color(220, 0, 0), new Color(0, 180, 0), new Color(0, 0, 220), new Color(220, 200, 0)};
    private final Color[] brightColors = {new Color(255, 80, 80), new Color(80, 255, 80), new Color(80, 120, 255), new Color(255, 255, 100)};

    public View() {
        setTitle("MIND ECHO");
        setSize(1000, 850);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setBackground(COLOR_BG);

        mainPanel.add(createMenuPanel(), "MENU");
        mainPanel.add(createGamePanel(), "GAME");
        mainPanel.add(createSettingsPanel(), "SETTINGS");
        mainPanel.add(createGameOverPanel(), "GAMEOVER");

        add(mainPanel);
        showMenu();
    }

    private JPanel createMenuPanel() {
        // 1. Ana Kapsayıcı (Tüm sayfayı tutar)
        JPanel rootPanel = new JPanel(new BorderLayout());
        rootPanel.setBackground(new Color(30, 30, 30)); // Ana arka plan rengi

        // ---------------------------------------------------------
        // A) ÜST PANEL (Sağ üst köşe için)
        // ---------------------------------------------------------
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 20)); // Sağdan ve üstten 20px boşluk
        topPanel.setOpaque(false); // Şeffaf olsun ki arkadaki renk görünsün

        // Yardım Butonu (Biraz daha küçük ve şık)
        helpButton = new ModernButton("How2Play");
        helpButton.setPreferredSize(new Dimension(90, 30)); // Normal butonlardan biraz daha ufak
        helpButton.setFont(new Font("Segoe UI", Font.BOLD, 12)); // Yazı boyutu
        helpButton.setBackgroundColor(Color.decode("#1ABC9C")); // Turkuaz renk
        
        // Hizalama sorunu olmaması için X ekseni ayarını sıfırlayalım (FlowLayout için)
        helpButton.setAlignmentX(Component.LEFT_ALIGNMENT); 

        topPanel.add(helpButton);
        
        // Üst paneli ana panelin "Kuzey" (Tavan) kısmına ekle
        rootPanel.add(topPanel, BorderLayout.NORTH);


        // ---------------------------------------------------------
        // B) ORTA PANEL (Başlık ve diğer butonlar)
        // ---------------------------------------------------------
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS)); // Dikey sıralama
        centerPanel.setOpaque(false); // Şeffaf
        centerPanel.setBorder(BorderFactory.createEmptyBorder(20, 50, 50, 50)); // Kenar boşlukları

        JLabel titleLabel = new JLabel("MIND ECHO");
        titleLabel.setFont(FONT_TITLE);
        titleLabel.setForeground(COLOR_TEXT);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerPanel.add(titleLabel);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 50)));

        JLabel modeLabel = new JLabel("Select Game Mode:");
        modeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        modeLabel.setForeground(Color.LIGHT_GRAY);
        modeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerPanel.add(modeLabel);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 5)));

        String[] modes = {"Classic Mode", "Reverse Mode (Hard)", "Chaos Mode (Shuffle)"};
        modeBox = new JComboBox<>(modes);
        modeBox.setMaximumSize(new Dimension(280, 40));
        modeBox.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerPanel.add(modeBox);

        centerPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        startButton = new ModernButton("START GAME");
        settingsButton = new ModernButton("SETTINGS");
        exitButton = new ModernButton("EXIT");
        exitButton.setBackgroundColor(Color.decode("#E74C3C"));

        centerPanel.add(startButton);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        centerPanel.add(settingsButton);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        centerPanel.add(exitButton);

        // Orta paneli ana panelin "Merkez" kısmına ekle
        rootPanel.add(centerPanel, BorderLayout.CENTER);

        // Çıkış butonu işlevi
        exitButton.addActionListener(e -> System.exit(0));

        return rootPanel;
    }
    private JPanel createGamePanel() {
        JPanel gameRoot = new JPanel(new BorderLayout());
        gameRoot.setBackground(COLOR_BG);

        // Header
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(COLOR_BG.darker());
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JPanel leftContainer = new JPanel(new FlowLayout(FlowLayout.LEFT));
        leftContainer.setOpaque(false);
        backButton = new ModernButton("Menu");
        backButton.setPreferredSize(new Dimension(90, 30));
        backButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        backButton.setBackgroundColor(Color.GRAY);
        leftContainer.add(backButton);

        livesLabel = new JLabel("❤❤❤", JLabel.LEFT);
        livesLabel.setFont(new Font("Segoe UI Symbol", Font.BOLD, 24));
        livesLabel.setForeground(Color.decode("#E74C3C"));
        livesLabel.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));
        leftContainer.add(livesLabel);

        jokerButton = new ModernButton("JOKER");
        jokerButton.setPreferredSize(new Dimension(90, 30));
        jokerButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        jokerButton.setBackgroundColor(Color.decode("#9B59B6"));
        leftContainer.add(jokerButton);
        topPanel.add(leftContainer, BorderLayout.WEST);

        scoreLabel = new JLabel("Score: 0", JLabel.RIGHT);
        scoreLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        scoreLabel.setForeground(Color.decode("#F1C40F"));
        scoreLabel.setPreferredSize(new Dimension(150, 40));
        topPanel.add(scoreLabel, BorderLayout.EAST);
        gameRoot.add(topPanel, BorderLayout.NORTH);

        // Center
        JPanel centerContainer = new JPanel();
        centerContainer.setLayout(new BoxLayout(centerContainer, BoxLayout.Y_AXIS));
        centerContainer.setBackground(COLOR_BG);
        centerContainer.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        breadcrumbPanel = new BreadcrumbPanel();
        breadcrumbPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerContainer.add(breadcrumbPanel);
        centerContainer.add(Box.createRigidArea(new Dimension(0, 30)));

        JPanel overlayWrapper = new JPanel();
        overlayWrapper.setLayout(new OverlayLayout(overlayWrapper));
        overlayWrapper.setBackground(COLOR_BG);
        overlayWrapper.setAlignmentX(Component.CENTER_ALIGNMENT);

        centerMessageLabel = new JLabel("", JLabel.CENTER);
        centerMessageLabel.setFont(FONT_FLASH);
        centerMessageLabel.setForeground(Color.WHITE);
        centerMessageLabel.setAlignmentX(0.5f);
        centerMessageLabel.setAlignmentY(0.5f);
        centerMessageLabel.setVisible(false);

        gridPanel = new SpacePanel(new GridLayout(2, 2, 25, 25));
        gridPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        gridPanel.setOpaque(false);
        gridPanel.setMaximumSize(new Dimension(400, 400));
        gridPanel.setAlignmentX(0.5f);
        gridPanel.setAlignmentY(0.5f);

        colorButtons = new RoundButton[4];
        for (int i = 0; i < 4; i++) {
            RoundButton btn = new RoundButton(baseColors[i]);
            btn.setActionCommand(String.valueOf(i));
            colorButtons[i] = btn;
            gridPanel.add(btn);
        }

        overlayWrapper.add(centerMessageLabel);
        overlayWrapper.add(gridPanel);
        centerContainer.add(overlayWrapper);
        centerContainer.add(Box.createRigidArea(new Dimension(0, 30)));

        pianoPanel = new PianoPanel();
        pianoPanel.setOpaque(false);
        pianoPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerContainer.add(pianoPanel);
        gameRoot.add(centerContainer, BorderLayout.CENTER);

        setupKeyBindings();

        // Right Panel
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setBackground(COLOR_BG.darker());
        rightPanel.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        rightPanel.setPreferredSize(new Dimension(250, 0));

        highScoreLabel = new JLabel("High Score: -");
        highScoreLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        highScoreLabel.setForeground(Color.decode("#F39C12"));
        highScoreLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel historyTitle = new JLabel("Last 10 Game");
        historyTitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        historyTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        historyTitle.setForeground(COLOR_TEXT);
        historyTitle.setBorder(BorderFactory.createEmptyBorder(20, 0, 5, 0));

        historyArea = new JTextArea(10, 1);
        historyArea.setEditable(false);
        historyArea.setBackground(new Color(40, 40, 40));
        historyArea.setForeground(Color.WHITE);
        historyArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        historyArea.setBorder(null);

        rightPanel.add(highScoreLabel);
        rightPanel.add(historyTitle);
        rightPanel.add(historyArea);
        gameRoot.add(rightPanel, BorderLayout.EAST);

        // Bottom
        JPanel bottomContainer = new JPanel(new BorderLayout());
        bottomContainer.setBackground(COLOR_BG);
        bottomContainer.setBorder(BorderFactory.createEmptyBorder(10, 50, 20, 50));
        timerBar = new JProgressBar(0, 100);
        timerBar.setValue(100);
        timerBar.setStringPainted(false);
        timerBar.setPreferredSize(new Dimension(100, 20));
        timerBar.setForeground(Color.decode("#2ECC71"));
        timerBar.setBackground(new Color(50, 50, 50));
        timerBar.setBorderPainted(false);
        bottomContainer.add(timerBar, BorderLayout.CENTER);
        gameRoot.add(bottomContainer, BorderLayout.SOUTH);

        return gameRoot;
    }

    private void setupKeyBindings() {
        InputMap im = mainPanel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = mainPanel.getActionMap();
        String[] keys = {"A", "S", "D", "F"};
        for (int i = 0; i < 4; i++) {
            final int idx = i;
            im.put(KeyStroke.getKeyStroke(keys[i]), "click_" + i);
            im.put(KeyStroke.getKeyStroke(keys[i].toLowerCase()), "click_" + i);
            am.put("click_" + i, new AbstractAction() {
                public void actionPerformed(ActionEvent e) {
                    colorButtons[idx].doClick();
                }
            });
        }
    }

    private JPanel createSettingsPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(COLOR_PANEL);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.gridx = 0;
        gbc.gridy = 0;

        JLabel title = new JLabel("SETTINGS");
        title.setFont(FONT_TITLE);
        title.setForeground(COLOR_TEXT);
        panel.add(title, gbc);

        gbc.gridy++;
        JLabel diffLabel = new JLabel("Difficulty:");
        diffLabel.setForeground(COLOR_TEXT);
        diffLabel.setFont(FONT_NORMAL);
        panel.add(diffLabel, gbc);

        gbc.gridy++;
        difficultyBox = new JComboBox<>(new String[]{"Easy (Slow)", "Normal", "Hard (Fast)"});
        difficultyBox.setSelectedIndex(1);
        difficultyBox.setPreferredSize(new Dimension(250, 40));
        panel.add(difficultyBox, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(40, 15, 15, 15);
        saveSettingsButton = new ModernButton("SAVE & BACK");
        saveSettingsButton.setBackgroundColor(COLOR_ACCENT);
        panel.add(saveSettingsButton, gbc);
        return panel;
    }

    private JPanel createGameOverPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(COLOR_PANEL);
        panel.add(Box.createVerticalGlue());

        JLabel title = new JLabel("GAME OVER");
        title.setFont(new Font("Impact", Font.BOLD, 80));
        title.setForeground(Color.decode("#E74C3C"));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(title);
        panel.add(Box.createRigidArea(new Dimension(0, 30)));

        finalScoreLabel = new JLabel("Your Score: 0");
        finalScoreLabel.setFont(new Font("Segoe UI", Font.BOLD, 30));
        finalScoreLabel.setForeground(COLOR_TEXT);
        finalScoreLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(finalScoreLabel);

        finalHighScoreLabel = new JLabel("High Score: 0");
        finalHighScoreLabel.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        finalHighScoreLabel.setForeground(Color.decode("#F1C40F"));
        finalHighScoreLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(finalHighScoreLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 50)));

        btnPlayAgain = new ModernButton("PLAY AGAIN");
        btnPlayAgain.setBackgroundColor(Color.decode("#27AE60"));
        panel.add(btnPlayAgain);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));

        btnMenuFromOver = new ModernButton("MAIN MENU");
        btnMenuFromOver.setBackgroundColor(Color.GRAY);
        panel.add(btnMenuFromOver);
        panel.add(Box.createVerticalGlue());
        return panel;
    }

    // --- UTILITIES ---
    public int getSelectedModeIndex() {
        return modeBox.getSelectedIndex();
    }

    public int getSelectedDifficultyIndex() {
        return difficultyBox.getSelectedIndex();
    }

    public void showMenu() {
        cardLayout.show(mainPanel, "MENU");
    }

    public void showGame() {
        cardLayout.show(mainPanel, "GAME");
    }

    public void showSettings() {
        cardLayout.show(mainPanel, "SETTINGS");
    }

    public boolean isInputBlocked() {
        return centerMessageLabel.isVisible();
    }

    public void shuffleGrid() {
        gridPanel.removeAll();
        ArrayList<JButton> buttonList = new ArrayList<>();
        Collections.addAll(buttonList, colorButtons);
        Collections.shuffle(buttonList);
        for (JButton b : buttonList) {
            gridPanel.add(b);
        }
        gridPanel.revalidate();
        gridPanel.repaint();
    }

    public void resetGrid() {
        gridPanel.removeAll();
        for (int i = 0; i < 4; i++) {
            gridPanel.add(colorButtons[i]);
        }
        gridPanel.revalidate();
        gridPanel.repaint();
    }

    public void updateHistory(ArrayList<String> history) {
        StringBuilder sb = new StringBuilder();
        int limit = Math.min(history.size(), 10);
        for (int i = 0; i < limit; i++) {
            sb.append(history.get(i)).append("\n");
        }
        if (history.isEmpty()) {
            sb.append("No games played yet.");
        }
        historyArea.setText(sb.toString());
        historyArea.setCaretPosition(0);
    }

    private javax.swing.Timer flashTimer;

    public void flashStatus(String text, Color color) {
        flashStatus(text, color, null);
    }

    public void flashStatus(String text, Color color, Runnable onClose) {
        if (flashTimer != null && flashTimer.isRunning()) {
            flashTimer.stop();
        }
        centerMessageLabel.setText("<html><div style='text-shadow: 3px 3px 5px #000000; text-align:center;'>" + text + "</div></html>");
        centerMessageLabel.setForeground(color);
        centerMessageLabel.setVisible(true);
        flashTimer = new javax.swing.Timer(1000, e -> {
            centerMessageLabel.setVisible(false);
            if (onClose != null) {
                onClose.run();
            }
        });
        flashTimer.setRepeats(false);
        flashTimer.start();
    }

    public void shakeWindow() {
        final Point original = getLocation();
        new Thread(() -> {
            try {
                for (int i = 0; i < 5; i++) {
                    SwingUtilities.invokeLater(() -> setLocation(original.x + 5, original.y));
                    Thread.sleep(20);
                    SwingUtilities.invokeLater(() -> setLocation(original.x - 5, original.y));
                    Thread.sleep(20);
                }
                SwingUtilities.invokeLater(() -> setLocation(original));
            } catch (Exception ignored) {
            }
        }).start();
    }

    public void updateTimer(int percent) {
        timerBar.setValue(percent);
        if (percent > 60) {
            timerBar.setForeground(Color.decode("#2ECC71"));
        } else if (percent > 30) {
            timerBar.setForeground(Color.decode("#F1C40F"));
        } else {
            timerBar.setForeground(Color.decode("#E74C3C"));
        }
    }

    public void animatePiano(int index, Color color) {
        if (pianoPanel != null) {
            pianoPanel.pressKey(index, color);
        }
    }

    public String showNameInputDialog() {
        return JOptionPane.showInputDialog(this, "Congratulations! New Record!\nWhat is your name?", "New Record!", JOptionPane.QUESTION_MESSAGE);
    }

    public void updateHighScore(int s, String name) {
        highScoreLabel.setText("<html><div style='text-align:center;'>High Score:<br/>" + name + " (" + s + ")</div></html>");
    }

    public void showGameOver(int score, int highScore, String highScoreName) {
        finalScoreLabel.setText("Your Score: " + score);
        finalHighScoreLabel.setText("High Score: " + highScoreName + " (" + highScore + ")");
        cardLayout.show(mainPanel, "GAMEOVER");
    }

    public void addStartListener(ActionListener l) {
        startButton.addActionListener(l);
    }

    public void addSettingsListener(ActionListener l) {
        settingsButton.addActionListener(l);
    }

    public void addBackListener(ActionListener l) {
        backButton.addActionListener(l);
    }

    public void addSaveSettingsListener(ActionListener l) {
        saveSettingsButton.addActionListener(l);
    }

    public void addGameOverListeners(ActionListener playAgain, ActionListener menu) {
        btnPlayAgain.addActionListener(playAgain);
        btnMenuFromOver.addActionListener(menu);
    }

    public void addJokerListener(ActionListener l) {
        jokerButton.addActionListener(l);
    }

    public void addHelpListener(ActionListener l) {
        helpButton.addActionListener(l);
    }
    public void addColorButtonListener(ActionListener l) {
        for (JButton b : colorButtons) {
            b.addActionListener(l);
        }
    }

    public void updateJokerButton(int count) {
        jokerButton.setText("JOKER (" + count + ")");
        jokerButton.setEnabled(count > 0);
        jokerButton.setBackgroundColor(count > 0 ? Color.decode("#8E44AD") : Color.GRAY);
    }

    public void flashButton(int i) {
        if (i >= 0 && i < 4) {
            SwingUtilities.invokeLater(() -> colorButtons[i].setCurrentColor(brightColors[i]));
        }
    }

    public void dimButton(int i) {
        if (i >= 0 && i < 4) {
            SwingUtilities.invokeLater(() -> colorButtons[i].setCurrentColor(baseColors[i]));
        }
    }

    public void updateScore(int s) {
        scoreLabel.setText("Score: " + s);
    }

    public void updateLives(int lives) {
        livesLabel.setText("❤".repeat(Math.max(0, lives)));
    }

    public void initBreadcrumbs(int count) {
        if (breadcrumbPanel != null) {
            breadcrumbPanel.setup(count);
        }
    }

    public void updateBreadcrumbs(int current) {
        if (breadcrumbPanel != null) {
            breadcrumbPanel.fillTo(current);
        }
    }

    public void flashBreadcrumbsError() {
        if (breadcrumbPanel != null) {
            breadcrumbPanel.flashError();
        }
    }

    // --- CUSTOM COMPONENTS ---
    class ModernButton extends JButton {

        private Color normalColor = COLOR_ACCENT, hoverColor = COLOR_ACCENT.brighter();
        private boolean isHovered = false;

        public ModernButton(String text) {
            super(text);
            setFont(FONT_NORMAL);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setForeground(COLOR_TEXT);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setAlignmentX(Component.CENTER_ALIGNMENT);
            setMaximumSize(new Dimension(280, 55));
            setPreferredSize(new Dimension(280, 55));
            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) {
                    isHovered = true;
                    repaint();
                }

                public void mouseExited(MouseEvent e) {
                    isHovered = false;
                    repaint();
                }
            });
        }

        public void setBackgroundColor(Color c) {
            this.normalColor = c;
            this.hoverColor = c.brighter();
            repaint();
        }

        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isHovered ? hoverColor : normalColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
            super.paintComponent(g);
        }
    }

    class RoundButton extends JButton {

        private Color displayColor;

        public RoundButton(Color c) {
            this.displayColor = c;
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        public void setCurrentColor(Color c) {
            this.displayColor = c;
            repaint();
        }

        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(displayColor);
            g2.fillOval(0, 0, getWidth(), getHeight());
            g2.setColor(new Color(0, 0, 0, 60));
            g2.setStroke(new BasicStroke(2));
            g2.drawOval(1, 1, getWidth() - 3, getHeight() - 3);
        }

        public boolean contains(int x, int y) {
            return new Ellipse2D.Float(0, 0, getWidth(), getHeight()).contains(x, y);
        }
    }

    class BreadcrumbPanel extends JPanel {

        private int totalSteps = 0, currentFilled = 0;
        private boolean isError = false;

        public BreadcrumbPanel() {
            setOpaque(false);
            setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));
            setPreferredSize(new Dimension(400, 60));
            setMaximumSize(new Dimension(500, 60));
        }

        public void setup(int count) {
            this.totalSteps = count;
            this.currentFilled = 0;
            this.isError = false;
            removeAll();
            for (int i = 0; i < count; i++) {
                add(new CircleComponent());
            }
            revalidate();
            repaint();
        }

        public void fillTo(int count) {
            this.currentFilled = count;
            repaint();
        }

        public void flashError() {
            this.isError = true;
            repaint();
            javax.swing.Timer t = new javax.swing.Timer(300, e -> {
                isError = false;
                repaint();
            });
            t.setRepeats(false);
            t.start();
        }

        class CircleComponent extends JComponent {

            public CircleComponent() {
                setPreferredSize(new Dimension(30, 30));
            }

            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int myIndex = getParent().getComponentZOrder(this);
                if (isError) {
                    g2.setColor(Color.RED);
                } else if (myIndex < currentFilled) {
                    g2.setColor(Color.decode("#2ECC71"));
                } else {
                    g2.setColor(new Color(100, 100, 100));
                }
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(3));
                g2.drawOval(1, 1, getWidth() - 3, getHeight() - 3);
            }
        }
    }

    class PianoPanel extends JPanel {

        private boolean[] keysActive = new boolean[4];
        private Color[] keyColors = new Color[4];

        public PianoPanel() {
            setPreferredSize(new Dimension(400, 100));
            setMaximumSize(new Dimension(400, 100));
        }

        public void pressKey(int index, Color color) {
            if (index >= 0 && index < 4) {
                keysActive[index] = true;
                keyColors[index] = color;
                repaint();
                javax.swing.Timer t = new javax.swing.Timer(300, e -> {
                    keysActive[index] = false;
                    repaint();
                });
                t.setRepeats(false);
                t.start();
            }
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int keyWidth = getWidth() / 4;
            String[] keyChars = {"(A)", "(S)", "(D)", "(F)"};
            String[] notes = {"DO", "RE", "MI", "FA"};
            for (int i = 0; i < 4; i++) {
                int x = i * keyWidth;
                GradientPaint paint = keysActive[i] ? new GradientPaint(x, 0, keyColors[i], x, getHeight(), keyColors[i].darker()) : new GradientPaint(x, 0, Color.WHITE, x, getHeight(), Color.decode("#BDC3C7"));
                g2.setPaint(paint);
                g2.fillRoundRect(x + 5, 0, keyWidth - 10, getHeight(), 15, 15);
                g2.setColor(Color.decode("#7F8C8D"));
                g2.drawRoundRect(x + 5, 0, keyWidth - 10, getHeight(), 15, 15);
                g2.setColor(keysActive[i] ? Color.WHITE : Color.BLACK);
                g2.setFont(new Font("Arial", Font.BOLD, 20));
                g2.drawString(notes[i], x + (keyWidth - g2.getFontMetrics().stringWidth(notes[i])) / 2, getHeight() - 35);
                g2.setFont(new Font("Arial", Font.PLAIN, 14));
                g2.drawString(keyChars[i], x + (keyWidth - g2.getFontMetrics().stringWidth(keyChars[i])) / 2, getHeight() - 15);
            }
        }
    }

    class SpacePanel extends JPanel {

        private ArrayList<Particle> particles;

        public SpacePanel(LayoutManager layout) {
            super(layout);
            setBackground(new Color(20, 20, 30));
            particles = new ArrayList<>();
            for (int i = 0; i < 50; i++) {
                particles.add(new Particle(600, 600));
            }
            new javax.swing.Timer(16, e -> {
                for (Particle p : particles) {
                    p.update(getWidth(), getHeight());
                }
                repaint();
            }).start();
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            for (Particle p : particles) {
                p.draw(g2);
            }
        }
    }

    class Particle {

        float x, y, vx, vy, size, alpha;

        public Particle(int w, int h) {
            reset(w, h);
        }

        void reset(int w, int h) {
            Random r = new Random();
            x = r.nextInt(w);
            y = r.nextInt(h);
            vx = (r.nextFloat() - 0.5f) * 0.5f;
            vy = (r.nextFloat() - 0.5f) * 0.5f;
            size = 1 + r.nextFloat() * 2;
            alpha = 0.2f + r.nextFloat() * 0.5f;
        }

        void update(int w, int h) {
            x += vx;
            y += vy;
            if (x < 0) {
                x = w;
            }
            if (x > w) {
                x = 0;
            }
            if (y < 0) {
                y = h;
            }
            if (y > h) {
                y = 0;
            }
        }

        void draw(Graphics2D g2) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            g2.setColor(Color.WHITE);
            g2.fill(new Ellipse2D.Float(x, y, size, size));
        }
    }
}
