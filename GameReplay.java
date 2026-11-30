import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class GameReplay {

    // Moves that will be replayed
    private List<Move> moves;

    // Fresh game used to replay the recorded moves
    private CheckersGame game;

    // Index of the next move to play
    private int position;

    // Creates a replay from a list of moves
    public GameReplay(List<Move> moves) {
        this.moves = new ArrayList<>(moves);
        reset();
    }

    // Creates a replay from the current game's recorder
    public GameReplay(GameRecorder recorder, CheckersGame originalGame) {
        this.moves = new ArrayList<>(recorder.getMoves());
        reset();
    }

    // Creates a replay from a saved game file
    public GameReplay(GameRecorder recorder, String filename) {

        GameRecorder fileRecord;

        try {
            fileRecord = recorder.loadFromFile(filename);
            this.moves = new ArrayList<>(fileRecord.getMoves());

        } catch (IOException e) {
            System.out.println("Could not load saved game: " + e.getMessage());
            this.moves = new ArrayList<>();
        }

        reset();
    }

    // Returns true if another move is available
    public boolean hasNextMove() {
        return position < moves.size();
    }

    // Plays the next recorded move
    public boolean stepForward() {

        if (!hasNextMove()) {
            return false;
        }

        Move move = moves.get(position);

        boolean moved = game.makeMove(move);

        // Only move forward in the replay if the move succeeded
        if (moved) {
            position++;
        }

        return moved;
    }

    // Plays all remaining moves
    public void replayAll() {

        while (hasNextMove()) {

            if (!stepForward()) {
                break;
            }
        }
    }

    // Restarts the replay from a fresh checkerboard
    public void reset() {
        game = new CheckersGame();
        position = 0;
    }

    // Returns the game being used for the replay
    public CheckersGame getGame() {
        return game;
    }

    // Returns the number of moves already replayed
    public int getCurrentMoveIndex() {
        return position;
    }

    // Returns the total number of recorded moves
    public int getTotalMoves() {
        return moves.size();
    }
}