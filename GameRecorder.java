import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class GameRecorder {

    // Stores every move in the order it was played
    private ArrayList<Move> moves;

    // Creates an empty recording
    public GameRecorder() {
        moves = new ArrayList<>();
    }

    // Adds a move to the end of the recording
    public void recordMove(Move move) {

        if (move != null) {
            moves.add(move);
        }
    }

    // Returns a copy so outside code cannot modify the original list
    public List<Move> getMoves() {
        return new ArrayList<>(moves);
    }

    // Returns how many moves have been recorded
    public int getMoveCount() {
        return moves.size();
    }

    // Erases the recording
    public void clear() {
        moves.clear();
    }

    // Saves the recorded moves to a text file
    public void saveToFile(String filename) throws IOException {

        try (PrintWriter writer =
                new PrintWriter(
                    new FileWriter(filename))) {

            for (Move move : moves) {

                writer.println(
                    move.getStartRow()
                    + " "
                    + move.getStartCol()
                    + " "
                    + move.getEndRow()
                    + " "
                    + move.getEndCol()
                );
            }
        }
    }

    // Reads a saved game file and returns its recorded moves
    public GameRecorder loadFromFile(
            String filename) throws IOException {

        GameRecorder recorder =
            new GameRecorder();

        try (BufferedReader reader =
                new BufferedReader(
                    new FileReader(filename))) {

            String line;

            while ((line = reader.readLine()) != null) {

                line = line.trim();

                // Skip blank lines
                if (line.isEmpty()) {
                    continue;
                }

                String[] parts =
                    line.split("\\s+");

                if (parts.length != 4) {

                    throw new IOException(
                        "Bad move line: " + line
                    );
                }

                try {

                    int startRow =
                        Integer.parseInt(parts[0]);

                    int startCol =
                        Integer.parseInt(parts[1]);

                    int endRow =
                        Integer.parseInt(parts[2]);

                    int endCol =
                        Integer.parseInt(parts[3]);

                    recorder.recordMove(
                        new Move(
                            startRow,
                            startCol,
                            endRow,
                            endCol
                        )
                    );

                } catch (NumberFormatException e) {

                    throw new IOException(
                        "Bad move line: " + line,
                        e
                    );
                }
            }
        }

        return recorder;
    }
}