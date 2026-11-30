import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class GameRecorderTest {

    @Test
    public void testRecordMove() {

        GameRecorder recorder = new GameRecorder();
        Move move = new Move(2, 1, 3, 0);

        recorder.recordMove(move);

        assertEquals(1, recorder.getMoveCount());
    }

    @Test
    public void testClearMoves() {

        GameRecorder recorder = new GameRecorder();
        Move move = new Move(2, 1, 3, 0);

        recorder.recordMove(move);
        recorder.clear();

        assertEquals(0, recorder.getMoveCount());
    }

    @Test
    public void testGetMoves() {

        GameRecorder recorder = new GameRecorder();
        Move move = new Move(2, 1, 3, 0);

        recorder.recordMove(move);

        assertEquals(1, recorder.getMoves().size());
    }

    @Test
    public void testSaveAndLoadFile() throws Exception {

        GameRecorder recorder = new GameRecorder();

        recorder.recordMove(new Move(2, 1, 3, 0));

        recorder.saveToFile("testGame.txt");

        GameRecorder loadedRecorder =
            recorder.loadFromFile("testGame.txt");

        assertEquals(
            1,
            loadedRecorder.getMoveCount()
        );
    }
}