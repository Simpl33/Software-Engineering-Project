public class CheckersGame {

    private CheckersBoard board;
    private moveValidator validator;
    private String currentPlayer;
    private boolean firstClick;
    private boolean gameOver;
    private String winner;
    private int startRow;
    private int startCol;
    private GameRecorder recorder;

    // Used when a player must continue a multiple jump
    private boolean multipleJumpRequired;
    private int jumpRow;
    private int jumpCol;

    public CheckersGame() {
        board = new CheckersBoard();
        validator = new moveValidator();
        recorder = new GameRecorder();

        currentPlayer = "black";
        firstClick = true;
        gameOver = false;
        winner = null;

        startRow = 0;
        startCol = 0;

        multipleJumpRequired = false;
        jumpRow = -1;
        jumpCol = -1;
    }

    public boolean makeMove(Move move) {

        // Do not allow moves after the game is over
        if (gameOver) {
            return false;
        }

        // If a multiple jump is required,
        // the same piece must continue
        if (multipleJumpRequired) {
            if (move.getStartRow() != jumpRow
                    || move.getStartCol() != jumpCol) {

                return false;
            }
        }

        // Make sure the move follows the rules
        if (!validator.isValidMove(
                move,
                board,
                currentPlayer)) {

            return false;
        }

        int startRow = move.getStartRow();
        int startCol = move.getStartCol();
        int endRow = move.getEndRow();
        int endCol = move.getEndCol();

        Piece piece =
            board.getPiece(startRow, startCol);

        boolean capture =
            validator.isCaptureMove(
                move,
                piece,
                board
            );

        // Move the piece
        boolean moved =
            board.movePiece(
                startRow,
                startCol,
                endRow,
                endCol
            );

        if (!moved) {
            return false;
        }

        // Record only successful moves
        recorder.recordMove(move);

        // Remove captured piece
        if (capture) {

            int middleRow =
                (startRow + endRow) / 2;

            int middleCol =
                (startCol + endCol) / 2;

            board.removePiece(
                middleRow,
                middleCol
            );
        }

        // Check whether the piece became a king
        checkForKing(piece, endRow);

        // Check whether someone has no pieces left
        checkWin();

        if (gameOver) {
            multipleJumpRequired = false;
            return true;
        }

        /*
         * If this was a capture and the same piece
         * can capture again, keep the same turn.
         */
        if (capture
                && validator.hasCaptureAvailable(
                    board.getPiece(endRow, endCol),
                    endRow,
                    endCol,
                    board)) {

            multipleJumpRequired = true;
            jumpRow = endRow;
            jumpCol = endCol;

            return true;
        }

        // Multiple jump is finished
        multipleJumpRequired = false;
        jumpRow = -1;
        jumpCol = -1;

        // Switch to the other player
        switchTurn();

        // Check whether the new player has any legal moves
        checkForNoLegalMoves();

        return true;
    }

    public void switchTurn() {

        if (currentPlayer.equals("black")) {
            currentPlayer = "red";
        } else {
            currentPlayer = "black";
        }
    }

    public String getCurrentPlayer() {
        return currentPlayer;
    }

    public void checkForKing(
            Piece piece,
            int row) {

        if (piece == null) {
            return;
        }

        if (piece.getColor().equals("black")
                && row == 7) {

            piece.setKing(true);

        } else if (
            piece.getColor().equals("red")
            && row == 0) {

            piece.setKing(true);
        }
    }

    // Checks whether either player has no pieces left
    public void checkWin() {

        int redPieces = 0;
        int blackPieces = 0;

        for (int row = 0; row < 8; row++) {

            for (int col = 0; col < 8; col++) {

                Piece piece =
                    board.getPiece(row, col);

                if (piece != null) {

                    if (piece.getColor().equals("red")) {
                        redPieces++;

                    } else if (
                        piece.getColor().equals("black")) {

                        blackPieces++;
                    }
                }
            }
        }

        if (redPieces == 0) {
            gameOver = true;
            winner = "black";
        }

        if (blackPieces == 0) {
            gameOver = true;
            winner = "red";
        }
    }

    /*
     * Checks whether a player has at least
     * one legal move available.
     */
    public boolean hasLegalMove(String player) {

        for (int row = 0; row < 8; row++) {

            for (int col = 0; col < 8; col++) {

                Piece piece =
                    board.getPiece(row, col);

                if (piece == null
                        || !piece.getColor().equals(player)) {

                    continue;
                }

                /*
                 * Check possible one-square moves
                 * and two-square capture moves.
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
                                    player)) {

                                return true;
                            }
                        }
                    }
                }
            }
        }

        return false;
    }

    /*
     * Ends the game if the player whose
     * turn it is has no legal moves.
     */
    private void checkForNoLegalMoves() {

        if (!hasLegalMove(currentPlayer)) {

            gameOver = true;

            if (currentPlayer.equals("black")) {
                winner = "red";
            } else {
                winner = "black";
            }
        }
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public String getWinner() {
        return winner;
    }

    public CheckersBoard getBoard() {
        return board;
    }

    public GameRecorder getRecorder() {
        return recorder;
    }

    // Returns how many pieces of a color remain
    public int getPieceCount(String color) {

        int count = 0;

        for (int row = 0; row < 8; row++) {

            for (int col = 0; col < 8; col++) {

                Piece piece =
                    board.getPiece(row, col);

                if (piece != null
                        && piece.getColor().equals(color)) {

                    count++;
                }
            }
        }

        return count;
    }

    // Returns how many pieces of a color were captured
    public int getCapturedCount(String color) {

        return 12 - getPieceCount(color);
    }

    public boolean isMultipleJumpRequired() {
        return multipleJumpRequired;
    }

    // Handles clicks on the checkerboard
    public void handlePieceClicked(Tile tile) {

        if (gameOver) {
            return;
        }

        if (firstClick) {

            startRow = tile.getRow();
            startCol = tile.getCol();

            Piece selectedPiece =
                board.getPiece(
                    startRow,
                    startCol
                );

            if (selectedPiece == null) {
                return;
            }

            /*
             * During a multiple jump,
             * only the same piece can continue.
             */
            if (multipleJumpRequired) {

                if (startRow != jumpRow
                        || startCol != jumpCol) {

                    return;
                }
            }

            if (selectedPiece
                    .getColor()
                    .equals(currentPlayer)) {

                firstClick = false;
            }

        } else {

            Move move =
                new Move(
                    startRow,
                    startCol,
                    tile.getRow(),
                    tile.getCol()
                );

            boolean moved =
                makeMove(move);

            /*
             * If another jump is required,
             * keep the same piece selected.
             */
            if (moved && multipleJumpRequired) {

                startRow = jumpRow;
                startCol = jumpCol;
                firstClick = false;

            } else {

                firstClick = true;
            }
        }
    }
}