import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class CheckersGameTest {

    @Test
    public void testStartingPlayer() {

        CheckersGame game = new CheckersGame();

        assertEquals("black", game.getCurrentPlayer());
    }

    @Test
    public void testSwitchTurn() {

        CheckersGame game = new CheckersGame();

        game.switchTurn();

        assertEquals("red", game.getCurrentPlayer());
    }

    @Test
    public void testValidMove() {

        CheckersGame game = new CheckersGame();

        Move move = new Move(2, 1, 3, 0);

        assertTrue(game.makeMove(move));
    }

    @Test
    public void testTurnSwitchesAfterMove() {

        CheckersGame game = new CheckersGame();

        game.makeMove(new Move(2, 1, 3, 0));

        assertEquals("red", game.getCurrentPlayer());
    }

    @Test
    public void testPieceBecomesKing() {

        CheckersGame game = new CheckersGame();
        Piece piece = new Piece("black");

        game.checkForKing(piece, 7);

        assertTrue(piece.isKing());
    }

    @Test
    public void testCapturedCountStartsAtZero() {

        CheckersGame game = new CheckersGame();

        assertEquals(0, game.getCapturedCount("black"));
        assertEquals(0, game.getCapturedCount("red"));
    }
}