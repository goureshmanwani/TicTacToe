import java.awt.*;
import javax.sound.sampled.*;
import javax.swing.*;

public class TicTacToe extends JFrame {
    private JButton[][] buttons = new JButton[3][3];
    private char[][] board = new char[3][3];
    private char currentPlayer = 'X';
    private boolean gameOver = false;
    private int xWins = 0;
    private int oWins = 0;
    private int draws = 0;
    private boolean soundEnabled = true;
    
    private Clip moveSound;
    private Clip winSound;
    private Clip drawSound;
    
    private JLabel statusLabel;
    private JLabel scoreLabel;
    
    private JMenuItem resumeMenuItem;
    private JMenuItem restartMenuItem;
    private JMenuItem newGameMenuItem;
    private JMenuItem quitMenuItem;
    private JCheckBoxMenuItem soundMenuItem;
    
    public TicTacToe() {
        super("Tic Tac Toe");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 600);
        setLocationRelativeTo(null);
        setResizable(false);
        
        loadSounds();
        initializeBoard();
        createMenu();
        createUI();
        
        setVisible(true);
    }
    
    private void loadSounds() {
        try {
            moveSound = null;
            winSound = null;
            drawSound = null;
        } catch (Exception e) {
            System.err.println("Error loading sounds: " + e.getMessage());
            soundEnabled = false;
        }
    }
    
    private void playSound(Clip sound) {
        if (soundEnabled) {
            if (sound != null) {
                sound.setFramePosition(0);
                sound.start();
            } else {
                Toolkit.getDefaultToolkit().beep();
            }
        }
    }
    
    private void initializeBoard() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                board[i][j] = ' ';
            }
        }
        currentPlayer = 'X';
        gameOver = false;
    }
    
    private void createMenu() {
        JMenuBar menuBar = new JMenuBar();
        
        JMenu gameMenu = new JMenu("Game");
        resumeMenuItem = new JMenuItem("Resume");
        restartMenuItem = new JMenuItem("Restart");
        newGameMenuItem = new JMenuItem("New Game");
        quitMenuItem = new JMenuItem("Quit");
        
        resumeMenuItem.addActionListener(e -> resumeGame());
        restartMenuItem.addActionListener(e -> restartGame());
        newGameMenuItem.addActionListener(e -> newGame());
        quitMenuItem.addActionListener(e -> System.exit(0));
        
        gameMenu.add(resumeMenuItem);
        gameMenu.add(restartMenuItem);
        gameMenu.add(newGameMenuItem);
        gameMenu.addSeparator();
        gameMenu.add(quitMenuItem);
        
        JMenu optionsMenu = new JMenu("Options");
        soundMenuItem = new JCheckBoxMenuItem("Sound Enabled", soundEnabled);
        soundMenuItem.addActionListener(e -> toggleSound());
        
        optionsMenu.add(soundMenuItem);
        
        menuBar.add(gameMenu);
        menuBar.add(optionsMenu);
        
        setJMenuBar(menuBar);
    }
    
    private void createUI() {
        setLayout(new BorderLayout());
        
        // Header panel
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        headerPanel.setBackground(new Color(240, 240, 240));
        
        statusLabel = new JLabel("Player X's Turn", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 20));
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        scoreLabel = new JLabel("X: 0 | O: 0 | Draws: 0", SwingConstants.CENTER);
        scoreLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        scoreLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        headerPanel.add(statusLabel);
        headerPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        headerPanel.add(scoreLabel);
        
        add(headerPanel, BorderLayout.NORTH);
        
        // Game board panel
        JPanel boardPanel = new JPanel();
        boardPanel.setLayout(new GridLayout(3, 3, 10, 10));
        boardPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        boardPanel.setBackground(new Color(220, 220, 220));
        
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                buttons[i][j] = new JButton("");
                buttons[i][j].setFont(new Font("Arial", Font.BOLD, 60));
                buttons[i][j].setFocusPainted(false);
                buttons[i][j].setBackground(Color.WHITE);
                
                int row = i;
                int col = j;
                buttons[i][j].addActionListener(e -> buttonClicked(row, col));
                
                boardPanel.add(buttons[i][j]);
            }
        }
        
        add(boardPanel, BorderLayout.CENTER);
        
        // Footer panel with action buttons
        JPanel footerPanel = new JPanel();
        footerPanel.setLayout(new FlowLayout());
        footerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        footerPanel.setBackground(new Color(240, 240, 240));
        
        JButton resumeButton = new JButton("Resume");
        JButton restartButton = new JButton("Restart");
        JButton newGameButton = new JButton("New Game");
        JButton quitButton = new JButton("Quit");
        
        resumeButton.addActionListener(e -> resumeGame());
        restartButton.addActionListener(e -> restartGame());
        newGameButton.addActionListener(e -> newGame());
        quitButton.addActionListener(e -> System.exit(0));
        
        footerPanel.add(resumeButton);
        footerPanel.add(restartButton);
        footerPanel.add(newGameButton);
        footerPanel.add(quitButton);
        
        add(footerPanel, BorderLayout.SOUTH);
    }
    
    private void buttonClicked(int row, int col) {
        if (gameOver || buttons[row][col].getText().length() > 0) {
            return;
        }
        
        buttons[row][col].setText(String.valueOf(currentPlayer));
        buttons[row][col].setForeground(currentPlayer == 'X' ? Color.BLUE : Color.RED);
        board[row][col] = currentPlayer;
        
        playSound(moveSound);
        
        if (checkWin()) {
            gameOver = true;
            statusLabel.setText("Player " + currentPlayer + " wins!");
            playSound(winSound);
            
            if (currentPlayer == 'X') {
                xWins++;
            } else {
                oWins++;
            }
            updateScore();
        } else if (isBoardFull()) {
            gameOver = true;
            statusLabel.setText("It's a draw!");
            playSound(drawSound);
            draws++;
            updateScore();
        } else {
            currentPlayer = (currentPlayer == 'X') ? 'O' : 'X';
            statusLabel.setText("Player " + currentPlayer + "'s Turn");
        }
    }
    
    private boolean checkWin() {
        // Check rows
        for (int i = 0; i < 3; i++) {
            if (board[i][0] == currentPlayer && 
                board[i][1] == currentPlayer && 
                board[i][2] == currentPlayer) {
                return true;
            }
        }
        
        // Check columns
        for (int i = 0; i < 3; i++) {
            if (board[0][i] == currentPlayer && 
                board[1][i] == currentPlayer && 
                board[2][i] == currentPlayer) {
                return true;
            }
        }
        
        // Check diagonals
        if (board[0][0] == currentPlayer && 
            board[1][1] == currentPlayer && 
            board[2][2] == currentPlayer) {
            return true;
        }
        
        if (board[0][2] == currentPlayer && 
            board[1][1] == currentPlayer && 
            board[2][0] == currentPlayer) {
            return true;
        }
        
        return false;
    }
    
    private boolean isBoardFull() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (board[i][j] == ' ') {
                    return false;
                }
            }
        }
        return true;
    }
    
    private void updateScore() {
        scoreLabel.setText("X: " + xWins + " | O: " + oWins + " | Draws: " + draws);
    }
    
    private void resumeGame() {
        // Nothing special needed for resume in this implementation
        JOptionPane.showMessageDialog(this, "Game resumed!");
    }
    
    private void restartGame() {
        initializeBoard();
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                buttons[i][j].setText("");
            }
        }
        statusLabel.setText("Player X's Turn");
        gameOver = false;
    }
    
    private void newGame() {
        xWins = 0;
        oWins = 0;
        draws = 0;
        updateScore();
        restartGame();
    }
    
    private void toggleSound() {
        soundEnabled = soundMenuItem.isSelected();
        JOptionPane.showMessageDialog(this, 
            "Sound " + (soundEnabled ? "enabled" : "disabled"));
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new TicTacToe();
        });
    }
}
