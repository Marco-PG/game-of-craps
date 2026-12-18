/*
 * TCSS 305 B - Assignment 6: Game of Craps
 * Fall 2026
 */

package controller;

import javax.swing.JFrame;

import view.CrapsView;

/**
 * Launches the Game of Craps desktop application.
 *
 * @author Marco Perez-Gonzalez
 * @version 16 December 2026
 */
public class GameOfCraps {
    /** Initial window width in pixels. */
    private static final int WINDOW_WIDTH = 400;

    /** Initial window height in pixels. */
    private static final int WINDOW_HEIGHT = 300;

    /** Creates an application launcher. */
    public GameOfCraps() {
    }

    /**
     * Opens the game window and installs its menu bar.
     *
     * @param theArgs unused command-line arguments
     */
    public static void main(final String[] theArgs) {
        final JFrame frame = new JFrame("Game of Craps");
        final CrapsView view = new CrapsView();
        frame.add(view);
        frame.setJMenuBar(view.createMenuBar());
        frame.setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }
}
