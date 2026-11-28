import java.util.ArrayList;
import java.util.Random;

public class ComputerPlayer{

    //the color the computer is playing
    private String color;

    //used to check if the moves are legal
    private moveValidator validator;
    
    //used to pick between moves
    private Random random;

    //constructor that lets a random be passed in(makes testing easier)
    public ComputerPlayer(String color, Random random){
        this.color = color;
        this.random = random;
        this.validator = new moveValidator();
    }

    //returns the color the computer is playing
    public String getColor(){
        return color;
    }

    //returns every legal move the computer has right now
    public ArrayList<Move> getLegalMoves(CheckersGame game){
        return getLegalMoves(game, -1, -1);
    
    }

    //returns every legal move for the computer
    private ArrayList<Move> getLegalMoves(CheckersGame game, int onlyRow, int onlyCol){
        ArrayList<Move> legalMoves = new ArrayList<>();
        CheckersBoard board = game.getBoard();

        for (int row = 0; row < 8; row++){
            for (int col = 0; col < 8; col++){
                if (onlyRow != -1 && (row != onlyRow || col != onlyCol)){
                    continue;
                }

                Piece piece = board.getPiece(row, col);

                if (piece == null || !piece.getColor().equals(color)){
                    continue;
                }

                //tries one square and two square diagonal moves in every direction
                for (int distance = 1; distance <= 2; distance++){
                    for (int rowStep = -1; rowStep <=1; rowStep += 2){
                        for (int colStep = -1; colStep <=1; colStep += 2){

                            int endRow = row + rowStep * distance;
                            int endCol = col + colStep * distance;

                            if (!board.isInsideBoard(endRow, endCol) || board.getPiece(endRow, endCol) != null){
                                continue;
                            } 

                            Move move = new Move (row, col, endRow, endCol);

                            if (validator.isValidMove(move, board, color)){
                                legalMoves.add(move);
                            }
                        }
                    }
                }
            }
        }
        return legalMoves;

    }

    //picks a move, returns null if the computer has no legal moves
    public Move chooseMove(CheckersGame game){
        return pickMove(game, getLegalMoves(game));
    }

    //picks a capture if there is one, or picks a random legal move
    private Move pickMove(CheckersGame game, ArrayList<Move> legalMoves){
        if (legalMoves.isEmpty()){
            return null;
        }

        CheckersBoard board = game.getBoard();
        ArrayList<Move> captures = new ArrayList<>();

        for (Move move : legalMoves){
            Piece piece = board.getPiece(move.getStartRow(), move.getStartCol());

            if (validator.isCaptureMove(move, piece, board)){
                captures.add(move);
            }
        }

        ArrayList<Move> choices = captures.isEmpty() ? legalMoves : captures;

        return choices.get(random.nextInt(choices.size()));
    }

    //plays a full turn for the computer, returns false if not the comps turn or no legal moves
    public boolean playTurn(CheckersGame game){
        if (game.isGameOver() || !game.getCurrentPlayer().equals(color)){
            return false;
        }

        Move move = chooseMove(game);

        if (move == null || !game.makeMove(move)){
            return false;
        }

        while (!game.isGameOver() && game.getCurrentPlayer().equals(color)){
            Move next = pickMove(game, getLegalMoves(game, move.getEndRow(), move.getEndCol()));

            if (next == null || !game.makeMove(next)){
                break;
            }
            move = next;
        }
        return true;
    }
}

