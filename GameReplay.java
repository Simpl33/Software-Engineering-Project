import java.io.IOException;
import java.util.List;

public class GameReplay{
    //moves to playback
    private List<Move> moves;

    //the game the moves are being played on
    private CheckersGame game;


    //the index of the next move to play
    private int position;


    //constructor that creates a replay from a list of moves
    public GameReplay(List<Move> moves){
        this.moves = moves;
        reset();
    }

    //constructor that creates a replay from a record
    public GameReplay(GameRecorder recorder, CheckersGame game){
        this.game = game;
        this(recorder.getMoves());
    }

    //creates a replay from a saved game file
    public GameReplay(GameRecorder recorder, String filename){
        GameRecorder fileRecord = new GameRecorder();
        try{
            fileRecord = recorder.loadFromFile(filename);
        }catch(IOException e){
            System.out.println("File not found");
        }
        
        this(fileRecord.getMoves());
    }

    //returns true if there are still moves left to play
    public boolean hasNextMove(){
        return position < moves.size();
    }

    //plays the next move, returns false if there arent any or if illegal move
    public boolean stepForward(){
        if (!hasNextMove()){
            return false;
        }

        Move move = moves.get(position);
        position++;

        return game.makeMove(move);
    }

    //plays all of the remaining moves
    public void replayAll(){
        while(hasNextMove()){
            stepForward();
        }
    }

    //goes back to starting position of the game
    public void reset(){
        game = new CheckersGame();
        position = 0;
    }

    //returns the game being replayed, so checkersview can draw it
    public CheckersGame getGame(){
        return game;
    }

    //returns how many moves have been played so far
    public int getCurrentMoveIndex(){
        return position;
    }

    //returns how many moves are in the whole replay
    public int getTotalMoves(){
        return moves.size();
    }
}