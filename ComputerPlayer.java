import java.util.ArrayList;
import java.util.Random;

public class ComputerPlayer {

    // The color the computer is playing
    private String color;

    // Used to check whether moves are legal
    private moveValidator validator;

    // Used when choosing between equally valid moves
    private Random random;

    public ComputerPlayer(String color) {
        this.color = color;
        this.validator = new moveValidator();
        this.random = new Random();
    }

    public String getColor() {
        return color;
    }

    // Returns every legal move available to the computer
    public ArrayList<Move> getLegalMoves(CheckersGame game) {
        return getLegalMoves(game, -1, -1);
    }

    /*
     * Returns legal moves.
     *
     * If onlyRow and onlyCol are supplied,
     * only that piece is checked.
     * This is used during multiple jumps.
     */
    private ArrayList<Move> getLegalMoves(
            CheckersGame game,
            int onlyRow,
            int onlyCol) {

        ArrayList<Move> legalMoves = new ArrayList<>();

        CheckersBoard board = game.getBoard();

        for (int row = 0; row < 8; row++) {

            for (int col = 0; col < 8; col++) {

                if (onlyRow != -1 &&
                    (row != onlyRow || col != onlyCol)) {

                    continue;
                }

                Piece piece = board.getPiece(row, col);

                if (piece == null) {
                    continue;
                }

                if (!piece.getColor().equals(color)) {
                    continue;
                }

                /*
                 * Check diagonal moves one or two
                 * squares away in all directions.
                 */
                for (int distance = 1;
                     distance <= 2;
                     distance++) {

                    for (int rowStep = -1;
                         rowStep <= 1;
                         rowStep += 2) {

                        for (int colStep = -1;
                             colStep <= 1;
                             colStep += 2) {

                            int endRow =
                                row + rowStep * distance;

                            int endCol =
                                col + colStep * distance;

                            if (!board.isInsideBoard(
                                    endRow,
                                    endCol)) {

                                continue;
                            }

                            if (board.getPiece(
                                    endRow,
                                    endCol) != null) {

                                continue;
                            }

                            Move move =
                                new Move(
                                    row,
                                    col,
                                    endRow,
                                    endCol
                                );

                            if (validator.isValidMove(
                                    move,
                                    board,
                                    color)) {

                                legalMoves.add(move);
                            }
                        }
                    }
                }
            }
        }

        return legalMoves;
    }

    // Chooses the best available move
    public Move chooseMove(CheckersGame game) {

        ArrayList<Move> legalMoves =
            getLegalMoves(game);

        return pickMove(game, legalMoves);
    }

    /*
     * Priority:
     *
     * 1. Capture
     * 2. Move that creates a king
     * 3. Any other legal move
     */
    private Move pickMove(
            CheckersGame game,
            ArrayList<Move> legalMoves) {

        if (legalMoves.isEmpty()) {
            return null;
        }

        CheckersBoard board = game.getBoard();

        ArrayList<Move> captures =
            new ArrayList<>();

        ArrayList<Move> kingMoves =
            new ArrayList<>();

        for (Move move : legalMoves) {

            Piece piece =
                board.getPiece(
                    move.getStartRow(),
                    move.getStartCol()
                );

            if (piece == null) {
                continue;
            }

            // Captures have first priority
            if (validator.isCaptureMove(
                    move,
                    piece,
                    board)) {

                captures.add(move);
                continue;
            }

            // Moves that create a king have second priority
            if (!piece.isKing()) {

                if (piece.getColor().equals("red")
                        && move.getEndRow() == 0) {

                    kingMoves.add(move);

                } else if (
                    piece.getColor().equals("black")
                    && move.getEndRow() == 7) {

                    kingMoves.add(move);
                }
            }
        }

        if (!captures.isEmpty()) {

            return captures.get(
                random.nextInt(captures.size())
            );
        }

        if (!kingMoves.isEmpty()) {

            return kingMoves.get(
                random.nextInt(kingMoves.size())
            );
        }

        return legalMoves.get(
            random.nextInt(legalMoves.size())
        );
    }

    /*
     * Plays the computer's entire turn.
     *
     * If a multiple capture is available,
     * the computer continues using the same piece.
     */
    public boolean playTurn(CheckersGame game) {

        if (game.isGameOver()) {
            return false;
        }

        if (!game.getCurrentPlayer().equals(color)) {
            return false;
        }

        Move move = chooseMove(game);

        if (move == null) {
            return false;
        }

        if (!game.makeMove(move)) {
            return false;
        }

        /*
         * CheckersGame keeps the computer's turn
         * when another jump is required.
         */
        while (!game.isGameOver()
                && game.getCurrentPlayer().equals(color)) {

            ArrayList<Move> nextMoves =
                getLegalMoves(
                    game,
                    move.getEndRow(),
                    move.getEndCol()
                );

            Move next =
                pickMove(game, nextMoves);

            if (next == null) {
                break;
            }

            if (!game.makeMove(next)) {
                break;
            }

            move = next;
        }

        return true;
    }
}