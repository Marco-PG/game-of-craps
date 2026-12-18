/*
 * TCSS 305 B - Assignment 6: Game of Craps
 * Fall 2026
 */

package model;

import java.util.Random;

/**
 * Tracks the dice, point, scores and bank for a session of craps.
 *
 * @author Marco Perez-Gonzalez
 * @version 16 December 2026
 */
public class Craps {

    /** Number of faces on each die. */
    private static final int DIE_SIDES = 6;

    /** Opening-roll win that becomes a loss after a point is established. */
    private static final int SEVEN_OUT_TOTAL = 7;

    /** The other winning total on an opening roll. */
    private static final int NATURAL_ELEVEN = 11;

    /** Lowest opening-roll loss (snake eyes). */
    private static final int CRAPS_LOW = 2;

    /** Opening-roll loss with a one and a two. */
    private static final int CRAPS_THREE = 3;

    /** Highest opening-roll loss (boxcars). */
    private static final int CRAPS_HIGH = 12;

    /** A winning payout returns the stake and an equal amount of winnings. */
    private static final int PAYOUT_MULTIPLIER = 2;

    /** Face of the first die, or zero before a roll. */
    private int myDie1;

    /** Face of the second die, or zero before a roll. */
    private int myDie2;

    /** Current phase or outcome of the round. */
    private RoundState myRoundState = RoundState.FIRST_ROLL;

    /** Target total for this round, or zero before a point is set. */
    private int myPoint = 0;

    /** Rounds won by the player in this session. */
    private int myPlayerWins = 0;

    /** Rounds won by the house in this session. */
    private int myHouseWins = 0;

    /** Whether a starting bank has been accepted. */
    private boolean mySessionStarted;

    /** Whole dollars available for future bets. */
    private long myBankBalance;

    /** Whole dollars committed to the open wager. */
    private long myCurrentBet;

    /** Source of the independent die rolls. */
    private final Random myRandom = new Random();

    /** Creates a game ready to accept its starting bank. */
    public Craps() {
    }

    /**
     * Starts a fresh session with the supplied bank.
     *
     * @param theStartingBank starting balance in whole dollars
     * @throws IllegalArgumentException if the balance is negative
     */
    public void startSession(final long theStartingBank) {
        if (theStartingBank < 0) {
            throw new IllegalArgumentException("The starting bank must be at least $0.");
        }
        resetSession();
        myBankBalance = theStartingBank;
        mySessionStarted = true;
    }

    /**
     * Checks whether the player can enter a wager.
     *
     * @return true if the bank has funds and the opening roll and wager are pending
     */
    public boolean canPlaceBet() {
        return mySessionStarted && myBankBalance > 0 && myCurrentBet == 0
                && myRoundState == RoundState.FIRST_ROLL;
    }

    /**
     * Debits a wager from the available bank.
     *
     * @param theAmount stake in whole dollars
     * @throws IllegalStateException if betting is closed
     * @throws IllegalArgumentException if the stake or possible payout is out of range
     */
    public void placeBet(final long theAmount) {
        if (!canPlaceBet()) {
            throw new IllegalStateException("Place a bet before the first roll.");
        }
        if (theAmount < 0 || theAmount > myBankBalance) {
            throw new IllegalArgumentException(
                    "Enter a bet between $0 and $" + myBankBalance + ".");
        }
        if (theAmount > Long.MAX_VALUE - myBankBalance) {
            throw new IllegalArgumentException(
                    "The payout would be too large. Enter a smaller bet.");
        }
        myBankBalance -= theAmount;
        myCurrentBet = theAmount;
    }

    /** Rolls both dice during an active round and applies the rules for that roll. */
    public void rollDice() {
        if (mySessionStarted && !isSessionOver() && !isRoundOver()) {
            myDie1 = myRandom.nextInt(DIE_SIDES) + 1;
            myDie2 = myRandom.nextInt(DIE_SIDES) + 1;
            final int total = getTotal();
            if (myRoundState == RoundState.FIRST_ROLL) {
                evaluateFirstRoll(total);
            } else if (total == myPoint) {
                myRoundState = RoundState.WON;
            } else if (total == SEVEN_OUT_TOTAL) {
                myRoundState = RoundState.LOST;
            }
            settleRound();
        }
    }

    /**
     * Checks the outcome of the current round.
     *
     * @return true after a win or loss
     */
    public boolean isRoundOver() {
        return myRoundState == RoundState.WON || myRoundState == RoundState.LOST;
    }

    /** Begins the next round after a win or loss if funds remain. */
    public void playAgain() {
        if (isRoundOver() && !isSessionOver()) {
            resetRound();
        }
    }

    /** Clears the bank, wager, scores and round so a new session can start. */
    public void resetSession() {
        resetRound();
        myPlayerWins = 0;
        myHouseWins = 0;
        myBankBalance = 0;
        myCurrentBet = 0;
        mySessionStarted = false;
    }

    /**
     * Reads the first die.
     *
     * @return the first die face, or zero before a roll
     */
    public int getDie1() {
        return myDie1;
    }

    /**
     * Reads the second die.
     *
     * @return the second die face, or zero before a roll
     */
    public int getDie2() {
        return myDie2;
    }

    /**
     * Totals the two dice.
     *
     * @return the sum of the current die faces
     */
    public int getTotal() {
        return myDie1 + myDie2;
    }

    /**
     * Reads the point established by the opening roll.
     *
     * @return the target total, or zero before a point is set
     */
    public int getPoint() {
        return myPoint;
    }

    /**
     * Reads the current round state.
     *
     * @return the current phase or outcome
     */
    public RoundState getRoundState() {
        return myRoundState;
    }

    /**
     * Reads the player score.
     *
     * @return the number of player wins this session
     */
    public int getPlayerWins() {
        return myPlayerWins;
    }

    /**
     * Reads the house score.
     *
     * @return the number of house wins this session
     */
    public int getHouseWins() {
        return myHouseWins;
    }

    /**
     * Checks whether the session has started.
     *
     * @return true once a starting bank has been accepted
     */
    public boolean hasStarted() {
        return mySessionStarted;
    }

    /**
     * Checks whether the session has run out of funds.
     *
     * @return true when a started session has no available funds or outstanding stake
     */
    public boolean isSessionOver() {
        return mySessionStarted && myBankBalance == 0 && myCurrentBet == 0;
    }

    /**
     * Reads the available bank balance.
     *
     * @return the available balance in whole dollars
     */
    public long getBankBalance() {
        return myBankBalance;
    }

    /**
     * Reads the outstanding stake.
     *
     * @return the open wager in whole dollars
     */
    public long getCurrentBet() {
        return myCurrentBet;
    }

    /**
     * Applies the opening-roll rules.
     *
     * @param theTotal sum of both dice
     */
    private void evaluateFirstRoll(final int theTotal) {
        if (theTotal == SEVEN_OUT_TOTAL || theTotal == NATURAL_ELEVEN) {
            myRoundState = RoundState.WON;
        } else if (theTotal == CRAPS_LOW || theTotal == CRAPS_THREE || theTotal == CRAPS_HIGH) {
            myRoundState = RoundState.LOST;
        } else {
            myPoint = theTotal;
            myRoundState = RoundState.ROLLING_FOR_POINT;
        }
    }

    /** Updates the score and clears the open wager when a roll ends the round. */
    private void settleRound() {
        if (myRoundState == RoundState.WON) {
            myPlayerWins++;
            myBankBalance += PAYOUT_MULTIPLIER * myCurrentBet;
            myCurrentBet = 0;
        } else if (myRoundState == RoundState.LOST) {
            myHouseWins++;
            myCurrentBet = 0;
        }
    }

    /** Clears both dice and the point for the opening roll. */
    private void resetRound() {
        myDie1 = 0;
        myDie2 = 0;
        myPoint = 0;
        myRoundState = RoundState.FIRST_ROLL;
    }
}
