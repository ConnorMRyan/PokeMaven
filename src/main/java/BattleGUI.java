import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class BattleGUI {
    private JFrame frame;
    private JLabel playerPokemonLabel;
    private JLabel opponentPokemonLabel;
    private JLabel playerHealth;
    private JLabel opponentHealth;
    private JTextArea battleLog;
    private JButton move1;
    private JButton move2;
    private JButton move3;
    private JButton move4;

    public BattleGUI() {
        // Main frame setup
        frame = new JFrame("Pokémon Battle");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 500);
        frame.setLayout(new BorderLayout());

        // --- Opponent Area ---
        JPanel opponentPanel = new JPanel();
        opponentPanel.setLayout(new BorderLayout());

        opponentPokemonLabel = new JLabel("Opponent: Charizard", JLabel.CENTER);
        opponentPokemonLabel.setFont(new Font("Arial", Font.BOLD, 16));

        opponentHealth = new JLabel("HP: 120", JLabel.CENTER);

        // Adding opponent Pokémon image
        ImageIcon opponentImage = new ImageIcon("charizard.png"); // Replace with your image path
        JLabel opponentImageLabel = new JLabel(opponentImage);

        opponentPanel.add(opponentPokemonLabel, BorderLayout.NORTH);
        opponentPanel.add(opponentImageLabel, BorderLayout.CENTER);
        opponentPanel.add(opponentHealth, BorderLayout.SOUTH);

        // Add opponent panel to the top
        frame.add(opponentPanel, BorderLayout.NORTH);

        // --- Player Area ---
        JPanel playerPanel = new JPanel();
        playerPanel.setLayout(new BorderLayout());

        playerPokemonLabel = new JLabel("Your Pokémon: Pikachu", JLabel.CENTER);
        playerPokemonLabel.setFont(new Font("Arial", Font.BOLD, 16));

        playerHealth = new JLabel("HP: 95", JLabel.CENTER);

        // Adding player Pokémon image
        ImageIcon playerImage = new ImageIcon("pikachu.png"); // Replace with your image path
        JLabel playerImageLabel = new JLabel(playerImage);

        playerPanel.add(playerPokemonLabel, BorderLayout.NORTH);
        playerPanel.add(playerImageLabel, BorderLayout.CENTER);
        playerPanel.add(playerHealth, BorderLayout.SOUTH);

        // Add player panel to the bottom
        frame.add(playerPanel, BorderLayout.SOUTH);

        // --- Battle Log ---
        battleLog = new JTextArea();
        battleLog.setEditable(false);
        battleLog.setText("Battle begins! What will Pikachu do?");
        JScrollPane scrollPane = new JScrollPane(battleLog);
        frame.add(scrollPane, BorderLayout.CENTER);

        // --- Moves Panel ---
        JPanel movesPanel = new JPanel();
        movesPanel.setLayout(new GridLayout(2, 2, 5, 5));

        move1 = new JButton("Thunderbolt");
        move2 = new JButton("Quick Attack");
        move3 = new JButton("Iron Tail");
        move4 = new JButton("Double Team");

        movesPanel.add(move1);
        movesPanel.add(move2);
        movesPanel.add(move3);
        movesPanel.add(move4);

        // Add moves panel to the East
        frame.add(movesPanel, BorderLayout.EAST);

        // Action Listeners for Buttons
        move1.addActionListener(new MoveAction("Pikachu used Thunderbolt!"));
        move2.addActionListener(new MoveAction("Pikachu used Quick Attack!"));
        move3.addActionListener(new MoveAction("Pikachu used Iron Tail!"));
        move4.addActionListener(new MoveAction("Pikachu used Double Team!"));

        // Show the frame
        frame.setVisible(true);
    }

    // Inner class for handling button actions
    private class MoveAction implements ActionListener {
        private String actionText;

        public MoveAction(String actionText) {
            this.actionText = actionText;
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            battleLog.append("\n" + actionText);
        }
    }

    // Main method
    public static void main(String[] args) {
        SwingUtilities.invokeLater(BattleGUI::new);
    }
}