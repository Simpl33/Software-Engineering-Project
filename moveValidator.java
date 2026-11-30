public class moveValidator {

    public moveValidator() {
    }

    // Checks whether a requested move is legal
    public boolean isValidMove(
            Move move,
            CheckersBoard board,
            String currentPlayer) {

        int startRow = move.getStartRow();
        int startCol = move.getStartCol();
        int endRow = move.getEndRow();
        int endCol = move.getEndCol();

        // Both positions must be inside the board
        if (!board.isInsideBoard(startRow, startCol)
                || !board.isInsideBoard(endRow, endCol)) {

            return false;
        }

        // There must be a piece at the starting square
        Piece piece =
            board.getPiece(startRow, startCol);

        if (piece == null) {
            return false;
        }

        // The piece must belong to the current player
        if (!piece.getColor().equals(currentPlayer)) {
            return false;
        }

        // The destination square must be empty
        if (board.getPiece(endRow, endCol) != null) {
            return false;
        }

        // Check for a capture first
        if (isCaptureMove(
                move,
                piece,
                board)) {

            return true;
        }

        // Otherwise check for a normal move
        return isSimpleMove(
            move,
            piece,
            board,
            currentPlayer
        );
    }

    // Checks a normal one-square diagonal move
    public boolean isSimpleMove(
            Move move,
            Piece piece,
            CheckersBoard board,
            String currentPlayer) {

        if (piece == null) {
            return false;
        }

        /*
         * A player cannot make a normal move
         * when any capture is available.
         */
        if (anyCaptureAvailable(
                currentPlayer,
                board)) {

            return false;
        }

        int rowChange =
            move.getStartRow()
            - move.getEndRow();

        int colChange =
            move.getEndCol()
            - move.getStartCol();

        // Normal move must move one column diagonally
        if (Math.abs(colChange) != 1) {
            return false;
        }

        // Kings may move one row in either direction
        if (piece.isKing()) {
            return Math.abs(rowChange) == 1;
        }

        // Regular pieces must move forward
        return isCorrectDirection(
            piece,
            rowChange
        );
    }

    // Checks whether a move is a valid capture
    public boolean isCaptureMove(
            Move move,
            Piece piece,
            CheckersBoard board) {

        if (piece == null) {
            return false;
        }

        int rowChange =
            move.getStartRow()
            - move.getEndRow();

        int colChange =
            move.getEndCol()
            - move.getStartCol();

        // Capture must move exactly two rows and columns
        if (Math.abs(rowChange) != 2
                || Math.abs(colChange) != 2) {

            return false;
        }

        /*
         * Regular pieces can only capture
         * in their normal movement direction.
         * Kings can capture either direction.
         */
        if (!piece.isKing()
                && !isCorrectDirection(
                    piece,
                    rowChange)) {

            return false;
        }

        // Find the square being jumped over
        int middleRow =
            (move.getStartRow()
            + move.getEndRow()) / 2;

        int middleCol =
            (move.getStartCol()
            + move.getEndCol()) / 2;

        Piece jumpedPiece =
            board.getPiece(
                middleRow,
                middleCol
            );

        // There must be a piece to capture
        if (jumpedPiece == null) {
            return false;
        }

        // A player cannot capture their own piece
        if (jumpedPiece
                .getColor()
                .equals(piece.getColor())) {

            return false;
        }

        return true;
    }

    // Checks which direction a regular piece may move
    public boolean isCorrectDirection(
            Piece piece,
            int rowChange) {

        if (piece == null) {
            return false;
        }

        if (piece.getColor().equals("red")) {
            return rowChange > 0;
        }

        if (piece.getColor().equals("black")) {
            return rowChange < 0;
        }

        return false;
    }

    // Returns whether the piece is a king
    public boolean canKingMove(Piece piece) {

        if (piece == null) {
            return false;
        }

        return piece.isKing();
    }

    /*
     * Checks whether any piece belonging to
     * the current player has a capture.
     */
    public boolean anyCaptureAvailable(
            String currentPlayer,
            CheckersBoard board) {

        for (int row = 0; row < 8; row++) {

            for (int col = 0; col < 8; col++) {

                Piece piece =
                    board.getPiece(row, col);

                if (piece == null) {
                    continue;
                }

                if (!piece
                        .getColor()
                        .equals(currentPlayer)) {

                    continue;
                }

                if (hasCaptureAvailable(
                        piece,
                        row,
                        col,
                        board)) {

                    return true;
                }
            }
        }

        return false;
    }

    /*
     * Checks whether one specific piece
     * can capture another piece.
     */
    public boolean hasCaptureAvailable(
            Piece piece,
            int row,
            int col,
            CheckersBoard board) {

        if (piece == null) {
            return false;
        }

        int[][] directions = {
            {-2, -2},
            {-2, 2},
            {2, -2},
            {2, 2}
        };

        for (int[] direction : directions) {

            int endRow =
                row + direction[0];

            int endCol =
                col + direction[1];

            if (!board.isInsideBoard(
                    endRow,
                    endCol)) {

                continue;
            }

            // Landing square must be empty
            if (board.getPiece(
                    endRow,
                    endCol) != null) {

                continue;
            }

            Move possibleMove =
                new Move(
                    row,
                    col,
                    endRow,
                    endCol
                );

            if (isCaptureMove(
                    possibleMove,
                    piece,
                    board)) {

                return true;
            }
        }

        return false;
    }
}