/*
 * TCSS 305 B - Assignment 6: Game of Craps
 * Fall 2026
 */

package model;

/**
 * Identifies the current phase or outcome of a round.
 *
 * @author Marco Perez-Gonzalez
 * @version 16 December 2026
 */
public enum RoundState {
    /** The opening roll will determine an outcome or establish a point. */
    FIRST_ROLL,

    /** The player must roll the established point before a seven. */
    ROLLING_FOR_POINT,

    /** The player has won this round. */
    WON,

    /** The house has won this round. */
    LOST
}
