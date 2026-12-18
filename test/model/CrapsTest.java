package model;

import java.lang.reflect.Field;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CrapsTest {

    private final Craps game = new Craps();
    private Random dice;

    @BeforeEach
    void setUpDice() throws ReflectiveOperationException {
        Field field = Craps.class.getDeclaredField("myRandom");
        field.setAccessible(true);
        dice = (Random) field.get(game);
    }

    @Test
    void startingSessionSetsBankAndClearsScores() {
        game.startSession(100);

        assertTrue(game.hasStarted());
        assertEquals(100, game.getBankBalance());
        assertEquals(0, game.getCurrentBet());
        assertEquals(0, game.getPlayerWins());
        assertEquals(0, game.getHouseWins());
        assertEquals(RoundState.FIRST_ROLL, game.getRoundState());
    }

    @Test
    void negativeStartingBankIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> game.startSession(-1));
        assertFalse(game.hasStarted());
    }

    @Test
    void startingWithZeroEndsTheSession() {
        game.startSession(0);
        game.rollDice();

        assertTrue(game.isSessionOver());
        assertFalse(game.canPlaceBet());
        assertEquals(0, game.getTotal());
    }

    @Test
    void placingBetDeductsMoneyFromBank() {
        game.startSession(100);
        game.placeBet(10);

        assertEquals(90, game.getBankBalance());
        assertEquals(10, game.getCurrentBet());
    }

    @Test
    void invalidBetsLeaveTheBankIntact() {
        game.startSession(100);

        assertThrows(IllegalArgumentException.class, () -> game.placeBet(-1));
        assertThrows(IllegalArgumentException.class, () -> game.placeBet(101));
        assertEquals(100, game.getBankBalance());
        assertEquals(0, game.getCurrentBet());
    }

    @Test
    void secondBetInSameRoundIsRejected() {
        game.startSession(100);
        game.placeBet(10);

        assertThrows(IllegalStateException.class, () -> game.placeBet(5));
        assertEquals(90, game.getBankBalance());
        assertEquals(10, game.getCurrentBet());
    }

    @Test
    void diceAreBetweenOneAndSixAndAddUpToTotal() {
        for (int seed = 0; seed < 36; seed++) {
            dice.setSeed(seed);
            game.startSession(100);
            game.rollDice();

            assertTrue(game.getDie1() >= 1 && game.getDie1() <= 6);
            assertTrue(game.getDie2() >= 1 && game.getDie2() <= 6);
            assertEquals(game.getDie1() + game.getDie2(), game.getTotal());
        }
    }

    @Test
    void sevenOrElevenOnFirstRollWinsAndPaysOnce() {
        for (int total : new int[]{7, 11}) {
            game.startSession(100);
            game.placeBet(10);
            rollTotal(total);
            game.rollDice();

            assertEquals(RoundState.WON, game.getRoundState());
            assertEquals(total, game.getTotal());
            assertEquals(110, game.getBankBalance());
            assertEquals(0, game.getCurrentBet());
            assertEquals(1, game.getPlayerWins());
            assertEquals(0, game.getHouseWins());
        }
    }

    @Test
    void twoThreeOrTwelveOnFirstRollLosesOnce() {
        for (int total : new int[]{2, 3, 12}) {
            game.startSession(100);
            game.placeBet(10);
            rollTotal(total);
            game.rollDice();

            assertEquals(RoundState.LOST, game.getRoundState());
            assertEquals(total, game.getTotal());
            assertEquals(90, game.getBankBalance());
            assertEquals(0, game.getCurrentBet());
            assertEquals(0, game.getPlayerWins());
            assertEquals(1, game.getHouseWins());
        }
    }

    @Test
    void otherFirstRollsSetThePoint() {
        for (int point : new int[]{4, 5, 6, 8, 9, 10}) {
            game.startSession(100);
            rollTotal(point);

            assertEquals(point, game.getPoint());
            assertEquals(RoundState.ROLLING_FOR_POINT, game.getRoundState());
            assertFalse(game.isRoundOver());
            assertThrows(IllegalStateException.class, () -> game.placeBet(5));
        }
    }

    @Test
    void pointAndBetStayInPlaceUntilPointIsRolledAgain() {
        game.startSession(100);
        game.placeBet(10);
        rollTotal(8);
        rollTotal(11);

        assertEquals(RoundState.ROLLING_FOR_POINT, game.getRoundState());
        assertEquals(8, game.getPoint());
        assertEquals(90, game.getBankBalance());
        assertEquals(10, game.getCurrentBet());

        rollTotal(8);
        assertEquals(RoundState.WON, game.getRoundState());
        assertEquals(110, game.getBankBalance());
        assertEquals(0, game.getCurrentBet());
        assertEquals(1, game.getPlayerWins());
    }

    @Test
    void allInLossEndsSessionAfterSevenOut() {
        game.startSession(100);
        game.placeBet(100);
        assertEquals(0, game.getBankBalance());
        assertFalse(game.isSessionOver());

        rollTotal(6);
        assertFalse(game.isSessionOver());
        rollTotal(7);

        assertTrue(game.isSessionOver());
        assertEquals(0, game.getBankBalance());
        assertEquals(0, game.getCurrentBet());
        assertEquals(1, game.getHouseWins());
        game.playAgain();
        assertEquals(RoundState.LOST, game.getRoundState());
    }

    @Test
    void allInWinLetsPlayerContinue() {
        game.startSession(100);
        game.placeBet(100);
        rollTotal(7);

        assertEquals(200, game.getBankBalance());
        assertFalse(game.isSessionOver());
        game.playAgain();
        assertTrue(game.canPlaceBet());
    }

    @Test
    void zeroBetAllowsARoundWithoutChangingTheBank() {
        game.startSession(100);
        game.placeBet(0);
        rollTotal(7);

        assertEquals(100, game.getBankBalance());
        assertEquals(1, game.getPlayerWins());
    }

    @Test
    void playAgainClearsDiceAndPointAndKeepsScoresAndBank() {
        game.startSession(100);
        game.placeBet(10);
        rollTotal(4);
        rollTotal(4);
        game.playAgain();

        assertEquals(RoundState.FIRST_ROLL, game.getRoundState());
        assertEquals(0, game.getDie1());
        assertEquals(0, game.getDie2());
        assertEquals(0, game.getPoint());
        assertEquals(1, game.getPlayerWins());
        assertEquals(0, game.getHouseWins());
        assertEquals(110, game.getBankBalance());
    }

    @Test
    void resetSessionClearsScoresAndAnOpenBet() {
        game.startSession(100);
        rollTotal(7);
        game.playAgain();
        rollTotal(12);
        game.playAgain();
        game.placeBet(10);
        rollTotal(8);

        game.resetSession();

        assertFalse(game.hasStarted());
        assertEquals(0, game.getBankBalance());
        assertEquals(0, game.getCurrentBet());
        assertEquals(0, game.getPlayerWins());
        assertEquals(0, game.getHouseWins());
        assertEquals(0, game.getTotal());
        assertEquals(0, game.getPoint());
        assertEquals(RoundState.FIRST_ROLL, game.getRoundState());
    }

    private void rollTotal(int total) {
        int seed = switch (total) {
            case 2 -> 17;
            case 3 -> 6;
            case 4 -> 11;
            case 5 -> 10;
            case 6 -> 0;
            case 7 -> 9;
            case 8 -> 4;
            case 9 -> 1;
            case 10 -> 8;
            case 11 -> 5;
            case 12 -> 63;
            default -> throw new IllegalArgumentException("Invalid dice total: " + total);
        };
        dice.setSeed(seed);
        game.rollDice();
        assertEquals(total, game.getTotal());
    }
}
