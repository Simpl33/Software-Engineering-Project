import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;

public class CheckersApp extends Application {

    private Stage stage;
    private UserManager userManager = new UserManager();

    @Override
    public void start(Stage stage) {

        System.out.println("JavaFX start method is running");

        this.stage = stage;

        showLoginScreen();

        stage.show();
    }

    // Displays the login and registration screen
    private void showLoginScreen() {

        LoginView loginView =
            new LoginView(
                userManager,
                this::showMenuScreen
            );

        StackPane container =
            new StackPane(
                loginView.getRoot()
            );

        stage.setScene(
            new Scene(
                container,
                400,
                450
            )
        );

        stage.setTitle(
            "Checkers Game - Login"
        );
    }

    // Displays the main menu after login
    private void showMenuScreen() {

        String username =
            userManager
                .getCurrentUser()
                .getUsername();

        Label welcome =
            new Label(
                "Welcome, "
                + username
                + "!"
            );

        welcome.setFont(
            Font.font(
                "System",
                FontWeight.BOLD,
                20
            )
        );

        Button playerGameButton =
            new Button(
                "Start New Game vs. Player"
            );

        playerGameButton.setPrefWidth(200);

        playerGameButton.setOnAction(
            e -> showGameScreen(false)
        );

        Button computerGameButton =
            new Button(
                "Start New Game vs. COM"
            );

        computerGameButton.setPrefWidth(200);

        computerGameButton.setOnAction(
            e -> showGameScreen(true)
        );

        Button loadGameButton =
            new Button(
                "Load Saved Game"
            );

        loadGameButton.setPrefWidth(200);

        loadGameButton.setOnAction(
            e -> loadSavedGame()
        );

        Button logoutButton =
            new Button("Logout");

        logoutButton.setPrefWidth(200);

        logoutButton.setOnAction(
            e -> logout()
        );

        VBox menu =
            new VBox(
                15,
                welcome,
                playerGameButton,
                computerGameButton,
                loadGameButton,
                logoutButton
            );

        menu.setAlignment(
            Pos.CENTER
        );

        menu.setPadding(
            new Insets(30)
        );

        stage.setScene(
            new Scene(
                menu,
                400,
                450
            )
        );

        stage.setTitle(
            "Checkers Game - Menu"
        );
    }

    // Creates a brand-new game
    private void showGameScreen(
            boolean computerGame) {

        CheckersGame game =
            new CheckersGame();

        showGameScreen(
            game,
            computerGame
        );
    }

    /*
     * Displays an existing CheckersGame.
     *
     * This allows both new games and
     * loaded games to use the same screen.
     */
    private void showGameScreen(
            CheckersGame game,
            boolean computerGame) {

        CheckersView view;

        if (computerGame) {

            ComputerPlayer computer =
                new ComputerPlayer("red");

            view =
                new CheckersView(
                    game,
                    computer
                );

        } else {

            view =
                new CheckersView(game);
        }

        Label playerLabel =
            new Label(
                "Player: "
                + userManager
                    .getCurrentUser()
                    .getUsername()
            );

        Button saveButton =
            new Button("Save Game");

        saveButton.setOnAction(
            e -> saveGame(game)
        );

        Button statusButton =
            new Button("Game Status");

        statusButton.setOnAction(
            e -> showGameStatus(game)
        );

        Button replayButton =
            new Button("Replay Game");

        replayButton.setOnAction(
            e -> showReplayScreen(
                game,
                null
            )
        );

        Button playerButton =
            new Button("vs. Player");

        playerButton.setOnAction(
            e -> showGameScreen(false)
        );

        Button computerButton =
            new Button("vs. COM");

        computerButton.setOnAction(
            e -> showGameScreen(true)
        );

        Button menuButton =
            new Button("Menu");

        menuButton.setOnAction(
            e -> showMenuScreen()
        );

        Button logoutButton =
            new Button("Logout");

        logoutButton.setOnAction(
            e -> logout()
        );

        Region spacer =
            new Region();

        HBox.setHgrow(
            spacer,
            Priority.ALWAYS
        );

        HBox topBar =
            new HBox(
                8,
                playerLabel,
                spacer,
                saveButton,
                statusButton,
                replayButton,
                playerButton,
                computerButton,
                menuButton,
                logoutButton
            );

        topBar.setAlignment(
            Pos.CENTER_LEFT
        );

        topBar.setPadding(
            new Insets(8)
        );

        BorderPane layout =
            new BorderPane();

        layout.setTop(topBar);

        layout.setCenter(
            view.getGrid()
        );

        stage.setScene(
            new Scene(
                layout,
                760,
                500
            )
        );

        stage.setTitle(
            computerGame
                ? "Checkers Game - vs. Computer"
                : "Checkers Game - vs. Player"
        );
    }

    // Logs out the current user
    private void logout() {

        userManager.logoutUser();

        showLoginScreen();
    }

    // Saves the current move history
    private void saveGame(
            CheckersGame game) {

        try {

            game.getRecorder()
                .saveToFile(
                    "game.txt"
                );

            new Alert(
                Alert.AlertType.INFORMATION,
                "Game saved successfully!"
            ).showAndWait();

        } catch (IOException e) {

            new Alert(
                Alert.AlertType.ERROR,
                "Could not save game."
            ).showAndWait();
        }
    }

    /*
     * Loads the saved move history,
     * rebuilds the board by replaying
     * those moves, and then opens that
     * game so play can continue.
     */
    private void loadSavedGame() {

        File file =
            new File("game.txt");

        if (!file.exists()) {

            new Alert(
                Alert.AlertType.ERROR,
                "No saved game was found."
            ).showAndWait();

            return;
        }

        GameRecorder recorder =
            new GameRecorder();

        GameReplay replay =
            new GameReplay(
                recorder,
                "game.txt"
            );

        replay.replayAll();

        CheckersGame loadedGame =
            replay.getGame();

        showGameScreen(
            loadedGame,
            false
        );
    }

    // Displays current game information
    private void showGameStatus(
            CheckersGame game) {

        int blackRemaining =
            game.getPieceCount(
                "black"
            );

        int redRemaining =
            game.getPieceCount(
                "red"
            );

        int blackCaptured =
            game.getCapturedCount(
                "black"
            );

        int redCaptured =
            game.getCapturedCount(
                "red"
            );

        String status =
            "Current Turn: "
            + game.getCurrentPlayer()
            + "\n\n"
            + "Black Pieces Remaining: "
            + blackRemaining
            + "\n"
            + "Black Pieces Captured: "
            + blackCaptured
            + "\n\n"
            + "Red Pieces Remaining: "
            + redRemaining
            + "\n"
            + "Red Pieces Captured: "
            + redCaptured;

        if (game.isGameOver()) {

            status +=
                "\n\nWinner: "
                + game.getWinner();
        }

        Alert alert =
            new Alert(
                Alert.AlertType.INFORMATION
            );

        alert.setTitle(
            "Game Status"
        );

        alert.setHeaderText(
            "Current Game Status"
        );

        alert.setContentText(
            status
        );

        alert.showAndWait();
    }

    // Displays the replay screen
    private void showReplayScreen(
            CheckersGame game,
            String filename) {

        GameReplay replay;

        if (filename == null) {

            replay =
                new GameReplay(
                    game.getRecorder(),
                    game
                );

        } else {

            replay =
                new GameReplay(
                    game.getRecorder(),
                    filename
                );
        }

        CheckersView view =
            new CheckersView(
                replay.getGame()
            );

        // Replay board cannot be clicked
        view.getGrid()
            .setMouseTransparent(true);

        Label progress =
            new Label(
                "Move: 0/"
                + replay.getTotalMoves()
            );

        Button nextButton =
            new Button("Next Move");

        nextButton.setOnAction(e -> {

            boolean moved =
                replay.stepForward();

            if (moved) {

                view.updateView();

                progress.setText(
                    "Move: "
                    + replay
                        .getCurrentMoveIndex()
                    + "/"
                    + replay
                        .getTotalMoves()
                );

            } else if (
                !replay.hasNextMove()) {

                new Alert(
                    Alert.AlertType.INFORMATION,
                    "Replay complete."
                ).showAndWait();
            }
        });

        Button savedGameButton =
            new Button("Saved Game");

        savedGameButton.setOnAction(
            e -> {

                File file =
                    new File("game.txt");

                if (!file.exists()) {

                    new Alert(
                        Alert.AlertType.ERROR,
                        "No saved game was found."
                    ).showAndWait();

                } else {

                    showReplayScreen(
                        game,
                        "game.txt"
                    );
                }
            }
        );

        Button restartButton =
            new Button("Restart");

        restartButton.setOnAction(
            e -> showReplayScreen(
                game,
                filename
            )
        );

        Button backButton =
            new Button("Back");

        backButton.setOnAction(
            e -> showMenuScreen()
        );

        Region spacer =
            new Region();

        HBox.setHgrow(
            spacer,
            Priority.ALWAYS
        );

        HBox topBar =
            new HBox(
                10,
                progress,
                spacer,
                savedGameButton,
                nextButton,
                restartButton,
                backButton
            );

        topBar.setAlignment(
            Pos.CENTER_LEFT
        );

        topBar.setPadding(
            new Insets(8)
        );

        BorderPane layout =
            new BorderPane();

        layout.setTop(topBar);

        layout.setCenter(
            view.getGrid()
        );

        stage.setScene(
            new Scene(
                layout,
                600,
                500
            )
        );

        stage.setTitle(
            "Checkers Game Replay"
        );
    }

    public static void main(
            String[] args) {

        launch(args);
    }
}