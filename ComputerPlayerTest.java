import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class ComputerPlayerTest {

    @Test
    public void testComputerColor() {

        ComputerPlayer computer = new ComputerPlayer("red");

        assertEquals("red", computer.getColor());
    }

    @Test
    public void testComputerHasLegalMoves() {

        CheckersGame game = new CheckersGame();
        ComputerPlayer computer = new ComputerPlayer("red");

        assertFalse(computer.getLegalMoves(game).isEmpty());
    }

    @Test
    public void testComputerCanPlayTurn() {

        CheckersGame game = new CheckersGame();
        ComputerPlayer computer = new ComputerPlayer("red");

        game.switchTurn();

        assertTrue(computer.playTurn(game));
    }
}