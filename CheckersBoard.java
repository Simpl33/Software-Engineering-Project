public class CheckersBoard {

    // 2D array that stores Piece objects in rows and columns
    private Piece[][] board;

    // Creates an 8 by 8 board and sets up the starting pieces
    public CheckersBoard() {
        board = new Piece[8][8];
        initializeBoard();
    }

    // Places the black and red pieces in their starting positions
    private void initializeBoard() {

        // Black pieces
        for (int row = 0; row < 3; row++) {

            for (int col = 0; col < 8; col++) {

                if ((row + col) % 2 == 1) {
                    board[row][col] = new Piece("black");
                }
            }
        }

        // Red pieces
        for (int row = 5; row < 8; row++) {

            for (int col = 0; col < 8; col++) {

                if ((row + col) % 2 == 1) {
                    board[row][col] = new Piece("red");
                }
            }
        }
    }

    // Returns the piece at a specific position
    public Piece getPiece(int row, int col) {

        if (!isInsideBoard(row, col)) {
            return null;
        }

        return board[row][col];
    }

    // Moves a piece from one square to another
    public boolean movePiece(
            int startRow,
            int startCol,
            int endRow,
            int endCol) {

        // Make sure both locations are on the board
        if (!isInsideBoard(startRow, startCol)
                || !isInsideBoard(endRow, endCol)) {

            return false;
        }

        // Starting square must contain a piece
        if (board[startRow][startCol] == null) {
            return false;
        }

        // Destination square must be empty
        if (board[endRow][endCol] != null) {
            return false;
        }

        board[endRow][endCol] =
            board[startRow][startCol];

        board[startRow][startCol] = null;

        return true;
    }

    // Removes a piece from the board
    public void removePiece(int row, int col) {

        if (!isInsideBoard(row, col)) {
            return;
        }

        board[row][col] = null;
    }

    // Checks whether a row and column are inside the board
    public boolean isInsideBoard(
            int row,
            int col) {

        return row >= 0
            && row < 8
            && col >= 0
            && col < 8;
    }
}