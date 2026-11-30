import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class GameReplayTest {

    @Test
    public void testReplayStartsAtBeginning() {

        GameRecorder recorder = new GameRecorder();
        recorder.recordMove(new Move(2, 1, 3, 0));

        GameReplay replay =
            new GameReplay(
                recorder,
                new CheckersGame()
            );

        assertEquals(
            0,
            replay.getCurrentMoveIndex()
        );

        assertEquals(
            1,
            replay.getTotalMoves()
        );
    }

    @Test
    public void testStepForward() {

        GameRecorder recorder = new GameRecorder();
        recorder.recordMove(
            new Move(2, 1, 3, 0)
        );

        GameReplay replay =
            new GameReplay(
                recorder,
                new CheckersGame()
            );

        assertTrue(
            replay.stepForward()
        );

        assertEquals(
            1,
            replay.getCurrentMoveIndex()
        );
    }

    @Test
    public void testHasNextMove() {

        GameRecorder recorder = new GameRecorder();
        recorder.recordMove(
            new Move(2, 1, 3, 0)
        );

        GameReplay replay =
            new GameReplay(
                recorder,
                new CheckersGame()
            );

        assertTrue(
            replay.hasNextMove()
        );

        replay.stepForward();

        assertFalse(
            replay.hasNextMove()
        );
    }

    @Test
    public void testReset() {

        GameRecorder recorder = new GameRecorder();
        recorder.recordMove(
            new Move(2, 1, 3, 0)
        );

        GameReplay replay =
            new GameReplay(
                recorder,
                new CheckersGame()
            );

        replay.stepForward();

        assertEquals(
            1,
            replay.getCurrentMoveIndex()
        );

        replay.reset();

        assertEquals(
            0,
            replay.getCurrentMoveIndex()
        );

        assertEquals(
            "black",
            replay.getGame().getCurrentPlayer()
        );
    }

    @Test
    public void testReplayAll() {

        GameRecorder recorder = new GameRecorder();

        recorder.recordMove(
            new Move(2, 1, 3, 0)
        );

        recorder.recordMove(
            new Move(5, 0, 4, 1)
        );

        GameReplay replay =
            new GameReplay(
                recorder,
                new CheckersGame()
            );

        replay.replayAll();

        assertEquals(
            2,
            replay.getCurrentMoveIndex()
        );

        assertFalse(
            replay.hasNextMove()
        );
    }
}