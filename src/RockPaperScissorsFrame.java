import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.util.Random;

public class RockPaperScissorsFrame extends JFrame {

    private final JButton rockButton = new JButton("Rock");
    private final JButton paperButton = new JButton("Paper");
    private final JButton scissorsButton = new JButton("Scissors");
    private final JButton quitButton = new JButton("Quit");

    private final JTextField playerWinsField = new JTextField("0", 5);
    private final JTextField computerWinsField = new JTextField("0", 5);
    private final JTextField tiesField = new JTextField("0", 5);

    private final JTextArea resultsArea = new JTextArea(12, 40);

    private int playerWins = 0;
    private int computerWins = 0;
    private int ties = 0;

    private final GameState gameState = new GameState();
    private final Strategy randomStrategy = new RandomStrategy();
    private final Strategy cheatStrategy = new CheatStrategy();
    private final Random rng = new Random();

    public RockPaperScissorsFrame() {
        super("Rock Paper Scissors");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(750, 520);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout(10, 10));
        ((JComponent) getContentPane()).setBorder(new EmptyBorder(10, 10, 10, 10));

        add(buildTitlePanel(), BorderLayout.NORTH);
        add(buildCenterPanel(), BorderLayout.CENTER);
        add(buildButtonsPanel(), BorderLayout.SOUTH);

        configureFields();
        configureTextArea();
        wireEvents();
        loadIcons();
    }

    private JPanel buildTitlePanel() {
        JPanel panel = new JPanel();
        JLabel title = new JLabel("Rock Paper Scissors Game");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        panel.add(title);
        return panel;
    }

    private JPanel buildCenterPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.add(buildStatsPanel(), BorderLayout.NORTH);
        panel.add(buildResultsPanel(), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildStatsPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 6, 8, 8));
        panel.setBorder(new TitledBorder("Stats"));

        panel.add(new JLabel("Player Wins:"));
        panel.add(playerWinsField);

        panel.add(new JLabel("Computer Wins:"));
        panel.add(computerWinsField);

        panel.add(new JLabel("Ties:"));
        panel.add(tiesField);

        return panel;
    }

    private JPanel buildResultsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new TitledBorder("Results"));

        JScrollPane scrollPane = new JScrollPane(resultsArea);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel buildButtonsPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 4, 10, 10));
        panel.setBorder(new TitledBorder("Play"));

        panel.add(rockButton);
        panel.add(paperButton);
        panel.add(scissorsButton);
        panel.add(quitButton);

        return panel;
    }

    private void configureFields() {
        playerWinsField.setEditable(false);
        computerWinsField.setEditable(false);
        tiesField.setEditable(false);

        playerWinsField.setHorizontalAlignment(JTextField.CENTER);
        computerWinsField.setHorizontalAlignment(JTextField.CENTER);
        tiesField.setHorizontalAlignment(JTextField.CENTER);
    }

    private void configureTextArea() {
        resultsArea.setEditable(false);
        resultsArea.setLineWrap(true);
        resultsArea.setWrapStyleWord(true);
    }

    private void wireEvents() {
        rockButton.addActionListener(e -> playRound(Move.ROCK));
        paperButton.addActionListener(e -> playRound(Move.PAPER));
        scissorsButton.addActionListener(e -> playRound(Move.SCISSORS));

        quitButton.addActionListener(e -> {
            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Quit the game?",
                    "Confirm",
                    JOptionPane.YES_NO_OPTION
            );
            if (choice == JOptionPane.YES_OPTION) {
                dispose();
            }
        });
    }

    private void loadIcons() {
        setButtonIcon(rockButton, "src/Rock.png");
        setButtonIcon(paperButton, "src/Paper.png");
        setButtonIcon(scissorsButton, "src/Scissor.png");
    }

    private void setButtonIcon(JButton button, String filePath) {
        ImageIcon icon = new ImageIcon(filePath);
        Image scaled = icon.getImage().getScaledInstance(60, 60, Image.SCALE_SMOOTH);
        button.setIcon(new ImageIcon(scaled));
        button.setHorizontalTextPosition(SwingConstants.CENTER);
        button.setVerticalTextPosition(SwingConstants.BOTTOM);
    }

    private void playRound(Move playerMove) {
        gameState.recordPlayerMove(playerMove);

        Strategy strategyUsed = pickStrategy();
        Move computerMove = strategyUsed.determineMove(gameState, playerMove);

        String resultLine = buildResultLine(playerMove, computerMove, strategyUsed.name());
        resultsArea.append(resultLine + "\n");
        resultsArea.setCaretPosition(resultsArea.getDocument().getLength());

        updateStats(playerMove, computerMove);
        refreshStats();
    }

    private Strategy pickStrategy() {
        int roll = rng.nextInt(100);

        if (roll < 10) return cheatStrategy;

        int nonCheat = rng.nextInt(4);

        return switch (nonCheat) {
            case 0 -> new LeastUsedStrategy();
            case 1 -> new MostUsedStrategy();
            case 2 -> new LastUsedStrategy();
            default -> randomStrategy;
        };
    }

    private String buildResultLine(Move player, Move computer, String strategyName) {

        if (player == computer) {
            return player + " vs " + computer + " (Tie) [" + strategyName + "]";
        }

        boolean playerWon = didPlayerWin(player, computer);
        String rule = ruleSentence(player, computer);

        if (playerWon) {
            return rule + " (Player wins) [" + strategyName + "]";
        } else {
            return rule + " (Computer wins) [" + strategyName + "]";
        }
    }

    private boolean didPlayerWin(Move player, Move computer) {
        return switch (player) {
            case ROCK -> computer == Move.SCISSORS;
            case PAPER -> computer == Move.ROCK;
            case SCISSORS -> computer == Move.PAPER;
        };
    }

    private String ruleSentence(Move player, Move computer) {
        Move winner = didPlayerWin(player, computer) ? player : computer;
        Move loser = (winner == player) ? computer : player;

        if (winner == Move.ROCK && loser == Move.SCISSORS) return "Rock breaks Scissors";
        if (winner == Move.PAPER && loser == Move.ROCK) return "Paper covers Rock";
        if (winner == Move.SCISSORS && loser == Move.PAPER) return "Scissors cuts Paper";

        return winner + " beats " + loser;
    }

    private void updateStats(Move player, Move computer) {
        if (player == computer) {
            ties++;
        } else if (didPlayerWin(player, computer)) {
            playerWins++;
        } else {
            computerWins++;
        }
    }

    private void refreshStats() {
        playerWinsField.setText(String.valueOf(playerWins));
        computerWinsField.setText(String.valueOf(computerWins));
        tiesField.setText(String.valueOf(ties));
    }

    // Inner Strategies

    private class LeastUsedStrategy implements Strategy {
        public Move determineMove(GameState state, Move playerMove) {
            Move assumed = state.leastUsed();
            return Move.beats(assumed);
        }

        public String name() {
            return "LeastUsed";
        }
    }

    private class MostUsedStrategy implements Strategy {
        public Move determineMove(GameState state, Move playerMove) {
            Move assumed = state.mostUsed();
            return Move.beats(assumed);
        }

        public String name() {
            return "MostUsed";
        }
    }

    private class LastUsedStrategy implements Strategy {
        public Move determineMove(GameState state, Move playerMove) {
            if (state.lastPlayerMove == null) {
                return randomStrategy.determineMove(state, playerMove);
            }
            return state.lastPlayerMove;
        }

        public String name() {
            return "LastUsed";
        }
    }
}