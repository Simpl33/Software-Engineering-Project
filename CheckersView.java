import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

public class CheckersView {

    private CheckersGame game;
    private CheckersBoard board;
    private GridPane grid;
    private ComputerPlayer computer;

    // Player vs. player
    public CheckersView(CheckersGame game) {
        this.game = game;
        this.board = game.getBoard();
        this.grid = new GridPane();
        this.computer = null;

        updateView();
    }

    // Player vs. computer
    public CheckersView(CheckersGame game, ComputerPlayer computer) {
        this.game = game;
        this.board = game.getBoard();
        this.grid = new GridPane();
        this.computer = computer;

        updateView();
    }

    // Redraws the checkerboard
    public void updateView() {

        grid.getChildren().clear();

        for (int row = 0; row < 8; row++) {

            for (int col = 0; col < 8; col++) {

                StackPane stack = new StackPane();

                Rectangle square = new Rectangle(50, 50);

                if ((row + col) % 2 == 0) {
                    square.setFill(Color.BEIGE);
                } else {
                    square.setFill(Color.BROWN);
                }

                stack.getChildren().add(square);

                Piece piece = board.getPiece(row, col);

                if (piece != null) {

                    Circle checker = new Circle(20);

                    if (piece.getColor().equals("black")) {
                        checker.setFill(Color.BLACK);
                    } else {
                        checker.setFill(Color.RED);
                    }

                    stack.getChildren().add(checker);

                    // Show a K on king pieces
                    if (piece.isKing()) {
                        Text kingText = new Text("K");
                        kingText.setFill(Color.WHITE);
                        kingText.setFont(
                            Font.font(
                                "System",
                                FontWeight.BOLD,
                                18
                            )
                        );

                        stack.getChildren().add(kingText);
                    }
                }

                Tile tile = new Tile(row, col);

                tile.setOnMouseClicked(e -> {

                    // Human clicks are ignored after the game ends
                    if (game.isGameOver()) {
                        return;
                    }

                    // In computer mode, the human should not
                    // make moves during the computer's turn
                    if (computer != null &&
                        game.getCurrentPlayer()
                            .equals(computer.getColor())) {

                        return;
                    }

                    game.handlePieceClicked(tile);

                    updateView();

                    /*
                     * If playing against the computer,
                     * let the computer complete its turn.
                     */
                    if (computer != null &&
                        !game.isGameOver() &&
                        game.getCurrentPlayer()
                            .equals(computer.getColor())) {

                        computer.playTurn(game);

                        updateView();
                    }
                });

                stack.getChildren().add(tile);

                grid.add(stack, col, row);
            }
        }
    }

    public GridPane getGrid() {
        return grid;
    }
}