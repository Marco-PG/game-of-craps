package view;

import model.Craps;
import model.RoundState;

import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import javax.swing.AbstractAction;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public final class CrapsView extends JPanel {

    private final JButton rollButton = new JButton("Roll Dice");
    private final JButton playAgainButton = new JButton("Play Again");
    private final JButton amountButton = new JButton("Start");
    private final JMenuItem startItem = new JMenuItem("Start");
    private final JMenuItem resetItem = new JMenuItem("Reset Session");
    private final JTextField amountField = new JTextField(8);
    private final JLabel amountLabel = new JLabel("Starting bank ($)");
    private final JLabel bankLabel = new JLabel();
    private final JLabel betLabel = new JLabel();
    private final JLabel die1Label = new JLabel("Die 1: -");
    private final JLabel die2Label = new JLabel("Die 2: -");
    private final JLabel totalLabel = new JLabel("Total: -");
    private final JLabel pointLabel = new JLabel("Point: -");
    private final JLabel playerWinsLabel = new JLabel("Player wins: 0");
    private final JLabel houseWinsLabel = new JLabel("House wins: 0");
    private final JLabel resultLabel = new JLabel("", SwingConstants.CENTER);
    private final Craps game = new Craps();

    public CrapsView() {
        super(new GridLayout(6, 1));
        addButtonShortcut(rollButton, KeyEvent.VK_R);
        addButtonShortcut(playAgainButton, KeyEvent.VK_P);

        amountLabel.setLabelFor(amountField);
        amountButton.addActionListener(event -> applyAmount());
        amountField.addActionListener(event -> amountButton.doClick());
        rollButton.addActionListener(event -> {
            if (game.canPlaceBet() && !amountField.getText().isBlank() && !applyAmount()) {
                return;
            }
            game.rollDice();
            updateView();
        });

        playAgainButton.addActionListener(event -> {
            game.playAgain();
            updateView();
        });

        add(resultLabel);

        JPanel dicePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 5));
        dicePanel.add(die1Label);
        dicePanel.add(die2Label);
        dicePanel.add(totalLabel);
        dicePanel.add(pointLabel);
        add(dicePanel);

        JPanel scorePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        scorePanel.add(playerWinsLabel);
        scorePanel.add(houseWinsLabel);
        add(scorePanel);

        JPanel bankPanel = new JPanel();
        bankPanel.add(bankLabel);
        bankPanel.add(betLabel);
        add(bankPanel);

        JPanel amountPanel = new JPanel();
        amountPanel.add(amountLabel);
        amountPanel.add(amountField);
        amountPanel.add(amountButton);
        add(amountPanel);

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(rollButton);
        buttonPanel.add(playAgainButton);
        add(buttonPanel);
        updateView();
    }

    public JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.add(createGameMenu());
        menuBar.add(createHelpMenu());
        return menuBar;
    }

    private JMenu createGameMenu() {
        JMenu gameMenu = new JMenu("Game");
        gameMenu.setMnemonic(KeyEvent.VK_G);

        startItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK));
        resetItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK));
        startItem.addActionListener(event -> applyAmount());

        resetItem.addActionListener(event -> {
            game.resetSession();
            amountField.setText("");
            updateView();
        });

        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, InputEvent.CTRL_DOWN_MASK));
        exitItem.addActionListener(event -> confirmExit());

        gameMenu.add(startItem);
        gameMenu.add(resetItem);
        gameMenu.addSeparator();
        gameMenu.add(exitItem);
        return gameMenu;
    }

    private boolean applyAmount() {
        try {
            long amount = Long.parseLong(amountField.getText().trim());
            if (game.hasStarted()) {
                game.placeBet(amount);
            } else {
                game.startSession(amount);
            }
        } catch (NumberFormatException exception) {
            resultLabel.setText("Enter a whole-dollar amount, such as 10.");
            return false;
        } catch (IllegalArgumentException exception) {
            resultLabel.setText(exception.getMessage());
            return false;
        }
        amountField.setText("");
        updateView();
        return true;
    }

    private JMenu createHelpMenu() {
        JMenu helpMenu = new JMenu("Help");
        helpMenu.setMnemonic(KeyEvent.VK_H);

        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_I, InputEvent.CTRL_DOWN_MASK));
        aboutItem.addActionListener(event -> showAbout());

        JMenuItem rulesItem = new JMenuItem("Rules");
        rulesItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0));
        rulesItem.addActionListener(event -> showRules());

        helpMenu.add(aboutItem);
        helpMenu.add(rulesItem);
        return helpMenu;
    }

    private void confirmExit() {
        int choice = JOptionPane.showConfirmDialog(this, "Are you sure you want to exit?",
                "Exit Game of Craps", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            SwingUtilities.getWindowAncestor(this).dispose();
        }
    }

    private void showAbout() {
        String message = "Game of Craps 1.0\n"
                + "Marco Perez-Gonzalez\n"
                + "Written for Java 19\n"
                + "Running on Java " + System.getProperty("java.version");
        JOptionPane.showMessageDialog(this, message, "About", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showRules() {
        String message = "Enter a starting bank in whole dollars and choose Start.\n"
                + "Before the first roll, enter a bet and choose Place Bet,\n"
                + "or leave the field blank to roll without betting.\n"
                + "A bet comes out of your bank immediately. A win returns\n"
                + "twice the bet. A loss returns $0.\n\n"
                + "First roll\n"
                + "Roll 7 or 11 to win. Roll 2, 3 or 12 to lose.\n"
                + "Any other total becomes your point.\n\n"
                + "Later rolls\n"
                + "Roll your point again to win. Roll 7 to lose.\n"
                + "For any other total, keep rolling.\n\n"
                + "Roll Dice (Ctrl+R) rolls. Play Again (Ctrl+P) keeps your bank and scores.\n"
                + "A $0 bank ends the session once any open bet is settled.\n"
                + "Reset Session (Ctrl+N) clears the bank and scores so you can start over.";
        JOptionPane.showMessageDialog(this, message, "Rules", JOptionPane.INFORMATION_MESSAGE);
    }

    private void addButtonShortcut(JButton button, int keyCode) {
        KeyStroke shortcut = KeyStroke.getKeyStroke(keyCode, InputEvent.CTRL_DOWN_MASK);
        String actionName = button.getText();
        button.setToolTipText(actionName + " (Ctrl+" + KeyEvent.getKeyText(keyCode) + ")");
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(shortcut, actionName);
        getActionMap().put(actionName, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                if (button.isEnabled()) {
                    button.doClick();
                }
            }
        });
    }

    private void updateView() {
        die1Label.setText("Die 1: " + displayValue(game.getDie1()));
        die2Label.setText("Die 2: " + displayValue(game.getDie2()));
        totalLabel.setText("Total: " + displayValue(game.getTotal()));
        pointLabel.setText("Point: " + displayValue(game.getPoint()));
        playerWinsLabel.setText("Player wins: " + game.getPlayerWins());
        houseWinsLabel.setText("House wins: " + game.getHouseWins());
        bankLabel.setText("Bank: $" + game.getBankBalance());
        betLabel.setText("Current bet: $" + game.getCurrentBet());

        RoundState state = game.getRoundState();
        boolean started = game.hasStarted();
        if (!started) {
            resultLabel.setText("Enter a starting bank, then choose Start.");
        } else if (game.isSessionOver()) {
            if (state == RoundState.LOST) {
                resultLabel.setText("You lost. Bank is $0. Session over.");
            } else {
                resultLabel.setText("Bank is $0. Session over.");
            }
        } else if (state == RoundState.WON) {
            resultLabel.setText("You won!");
        } else if (state == RoundState.LOST) {
            resultLabel.setText("You lost. The house wins.");
        } else if (state == RoundState.ROLLING_FOR_POINT) {
            resultLabel.setText("Roll " + game.getPoint() + " before 7 to win.");
        } else if (game.getCurrentBet() > 0) {
            resultLabel.setText("Bet placed. Roll the dice.");
        } else {
            resultLabel.setText("Place a bet or roll without betting.");
        }

        amountLabel.setText(started ? "Bet ($)" : "Starting bank ($)");
        amountButton.setText(started ? "Place Bet" : "Start");
        amountButton.setEnabled(!started || game.canPlaceBet());
        amountField.setEnabled(amountButton.isEnabled());
        startItem.setEnabled(!started);
        resetItem.setEnabled(started);
        rollButton.setEnabled(started && !game.isSessionOver() && !game.isRoundOver());
        playAgainButton.setEnabled(game.isRoundOver() && !game.isSessionOver());
    }

    private String displayValue(int value) {
        if (value == 0) {
            return "-";
        }
        return Integer.toString(value);
    }
}
