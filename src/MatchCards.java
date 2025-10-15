import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Objects;

public class MatchCards {
    static class Card {
        String cardName;
        ImageIcon cardImageIcon;

        Card(String cardName, ImageIcon cardImageIcon) {
            this.cardName = cardName;
            this.cardImageIcon = cardImageIcon;
        }

        @Override
        public String toString() {
            return cardName;
        }
    }

    // Pokémon type cards
    String[] cardList = {
            "darkness", "fighting", "double", "fairy", "fire",
            "grass", "lightning", "metal", "psychic", "water"
    };

    // Grid settings
    int rows = 4;
    int columns = 5;
    int cardWidth = 90;
    int cardHeight = 128;

    // Game state variables
    ArrayList<Card> cardSet;
    ImageIcon cardBackImageIcon;
    ArrayList<JButton> board;
    int errorCount = 0;
    int matchCount = 0;

    boolean gameReady = false;
    JButton card1Selected = null;
    JButton card2Selected = null;

    javax.swing.Timer hidePairTimer;
    javax.swing.Timer initialHideTimer;
    javax.swing.Timer stopwatchTimer; // ⏱️ Stopwatch timer

    int elapsedSeconds = 0;

    // GUI components
    JFrame frame = new JFrame("Pokémon Match Cards");
    JLabel textLabel = new JLabel();
    JPanel textPanel = new JPanel();
    JPanel boardPanel = new JPanel();
    JPanel bottomPanel = new JPanel();
    JButton restartButton = new JButton();

    MatchCards() {
        setupCards();
        shuffleCards();

        // --- Frame setup ---
        frame.setLayout(new BorderLayout());
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);

        // --- Text panel ---
        textLabel.setFont(new Font("Arial", Font.PLAIN, 20));
        textLabel.setHorizontalAlignment(JLabel.CENTER);
        updateStatusLabel();
        textPanel.setPreferredSize(new Dimension(columns * cardWidth, 35));
        textPanel.add(textLabel);
        frame.add(textPanel, BorderLayout.NORTH);

        // --- Board setup ---
        boardPanel.setLayout(new GridLayout(rows, columns, 5, 5));
        board = new ArrayList<>();

        for (Card card : cardSet) {
            JButton tile = createCardButton(card);
            board.add(tile);
            boardPanel.add(tile);
        }
        frame.add(boardPanel, BorderLayout.CENTER);

        // --- Bottom panel (restart button) ---
        restartButton.setFont(new Font("Arial", Font.PLAIN, 16));
        restartButton.setText("Restart Game");
        restartButton.setFocusable(false);
        restartButton.setEnabled(false);
        restartButton.addActionListener(e -> restartGame());
        bottomPanel.add(restartButton);
        frame.add(bottomPanel, BorderLayout.SOUTH);

        frame.pack();
        frame.setVisible(true);

        // --- Timer setup ---
        setupTimers();

        // Show cards briefly, then hide
        initialHideTimer.start();
    }

    private void setupTimers() {
        // Timer for hiding mismatched pairs
        hidePairTimer = new javax.swing.Timer(800, e -> hideMismatchedCards());
        hidePairTimer.setRepeats(false);

        // Timer for initial hide (show all cards first)
        initialHideTimer = new javax.swing.Timer(1500, e -> {
            hideAllCards();
            gameReady = true;
            restartButton.setEnabled(true);
            startStopwatch(); // Start stopwatch when game starts
        });
        initialHideTimer.setRepeats(false);

        // Stopwatch timer – updates every second
        stopwatchTimer = new javax.swing.Timer(1000, e -> {
            elapsedSeconds++;
            updateStatusLabel();
        });
    }

    private JButton createCardButton(Card card) {
        JButton tile = new JButton();
        tile.setPreferredSize(new Dimension(cardWidth, cardHeight));
        tile.setOpaque(true);
        tile.setIcon(card.cardImageIcon);
        tile.setFocusable(false);

        tile.addActionListener(e -> {
            if (!gameReady) return;
            JButton clicked = (JButton) e.getSource();

            if (clicked.getIcon() == cardBackImageIcon) {
                int index = board.indexOf(clicked);
                clicked.setIcon(cardSet.get(index).cardImageIcon);

                if (card1Selected == null) {
                    card1Selected = clicked;
                } else if (card2Selected == null && clicked != card1Selected) {
                    card2Selected = clicked;
                    checkForMatch();
                }
            }
        });
        return tile;
    }

    private void checkForMatch() {
        int index1 = board.indexOf(card1Selected);
        int index2 = board.indexOf(card2Selected);

        Card c1 = cardSet.get(index1);
        Card c2 = cardSet.get(index2);

        if (!c1.cardName.equals(c2.cardName)) {
            // Mismatch
            errorCount++;
            updateStatusLabel();
            gameReady = false;
            hidePairTimer.start();
        } else {
            // Match found
            matchCount++;
            card1Selected = null;
            card2Selected = null;
            updateStatusLabel();
            checkForWin();
        }
    }

    private void hideMismatchedCards() {
        card1Selected.setIcon(cardBackImageIcon);
        card2Selected.setIcon(cardBackImageIcon);
        card1Selected = null;
        card2Selected = null;
        gameReady = true;
    }

    private void hideAllCards() {
        for (JButton btn : board) {
            btn.setIcon(cardBackImageIcon);
        }
    }

    private void setupCards() {
        cardSet = new ArrayList<>();
        for (String cardName : cardList) {
            Image cardImg = new ImageIcon(
                    Objects.requireNonNull(getClass().getResource("/images/" + cardName + ".jpg"))
            ).getImage();
            ImageIcon cardImageIcon = new ImageIcon(cardImg.getScaledInstance(cardWidth, cardHeight, Image.SCALE_SMOOTH));
            cardSet.add(new Card(cardName, cardImageIcon));
        }
        // Duplicate the list for matching pairs
        cardSet.addAll(new ArrayList<>(cardSet));

        // Load card back
        Image cardBackImg = new ImageIcon(
                Objects.requireNonNull(getClass().getResource("/images/back.jpg"))
        ).getImage();
        cardBackImageIcon = new ImageIcon(cardBackImg.getScaledInstance(cardWidth, cardHeight, Image.SCALE_SMOOTH));
    }

    private void shuffleCards() {
        Collections.shuffle(cardSet);
    }

    // 🔵 Updated label with blue stopwatch text using HTML
    private void updateStatusLabel() {
        String timeHtml = String.format(
                "<html><body style='text-align:center;'>Errors: %d &nbsp;&nbsp; " +
                        "Matches: %d/%d &nbsp;&nbsp; " +
                        "<span style='color:blue;'>Time: %s</span></body></html>",
                errorCount, matchCount, (cardSet.size() / 2), formatTime(elapsedSeconds)
        );
        textLabel.setText(timeHtml);
    }

    private String formatTime(int totalSeconds) {
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    private void restartGame() {
        if (!gameReady) return;

        gameReady = false;
        restartButton.setEnabled(false);
        card1Selected = null;
        card2Selected = null;
        errorCount = 0;
        matchCount = 0;
        elapsedSeconds = 0;
        updateStatusLabel();

        shuffleCards();

        // Re-assign cards to buttons
        for (int i = 0; i < board.size(); i++) {
            board.get(i).setIcon(cardSet.get(i).cardImageIcon);
        }

        // Stop and reset stopwatch
        stopwatchTimer.stop();

        // Show cards briefly again
        initialHideTimer.restart();
    }

    private void checkForWin() {
        boolean allRevealed = board.stream().noneMatch(btn -> btn.getIcon() == cardBackImageIcon);
        if (allRevealed) {
            gameReady = false;
            restartButton.setEnabled(true);
            stopwatchTimer.stop();
            JOptionPane.showMessageDialog(frame,
                    String.format("🎉 You Win! 🎉\nTotal Errors: %d\nTime: %s",
                            errorCount, formatTime(elapsedSeconds)),
                    "Game Over",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void startStopwatch() {
        elapsedSeconds = 0;
        updateStatusLabel();
        stopwatchTimer.start();
    }
}
