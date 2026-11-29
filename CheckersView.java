
import javafx.scene.control.Alert;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;

public class CheckersView {

    private CheckersGame game;
    private CheckersBoard board;
    private GridPane grid;
    private ComputerPlayer computer;

    public CheckersView(CheckersGame game) {
        this(game, null);//no comp used
    }

    public CheckersView(CheckersGame game, ComputerPlayer computer) {
        this.game = game;
        this.board = game.getBoard();
        this.computer = computer;
        this.grid = new GridPane();

        updateView();
    }

    // Creates and updates the checkerboard
    public void updateView() {

        // Clear the old board before updating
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
                    //marks king
                    if (piece.isKing()) {
                        Circle crown = new Circle(8);
                        crown.setFill(Color.GOLD);
                        stack.getChildren().add(crown);
                    }
                }

                // Clickable tile
                Tile tile = new Tile(row, col);

                // Make the entire square clickable
                tile.setPrefSize(50, 50);
                tile.setPickOnBounds(true);

                tile.setOnMouseClicked(e -> {
                    game.handlePieceClicked(tile);

                    if (computer != null){
                        computer.playTurn(game);
                    }
                    updateView();
                });

                stack.getChildren().add(tile);

                grid.add(stack, col, row);
            }
        }

        if(game.isGameOver()){
            new Alert(Alert.AlertType.INFORMATION, "Winner: " + game.getWinner() + "\nYou can now restart the game").showAndWait();
        }
    }

    public GridPane getGrid() {
        return grid;
    }
}
