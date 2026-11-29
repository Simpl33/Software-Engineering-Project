import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class GameRecorder{
    //stores every move in the order of play
    private ArrayList<Move> moves;

    //create an empty recording
    public GameRecorder(){
        moves = new ArrayList<>();
    }

    //add a move to end of recording
    public void recordMove(Move move){
        moves.add(move);
    }

    //return copy of rec moves outside of code so that code cant change it
    public List<Move> getMoves(){
        return new ArrayList<>(moves);
    }

    //returns how many moves have been recorded
    public int getMoveCount(){
        return moves.size();
    }

    //erases recording
    public void clear(){
        moves.clear();
    }

    //saves the recorded moves to a txt file with one move per line
    public void saveToFile(String filename) throws IOException{
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))){
            for (Move move : moves){
                writer.println(move.getStartRow() + " " + move.getStartCol() + " " + move.getEndRow() + " " + move.getEndCol()); 
            }
        }
    }

    //reads a saved game from txt file and returns recorder
    public GameRecorder loadFromFile(String filename) throws IOException{
        GameRecorder recorder = new GameRecorder();

        try(BufferedReader reader = new BufferedReader(new FileReader(filename))){
            String line;

            while ((line = reader.readLine()) != null){
                line = line.trim();

                //skips blanks
                if (line.isEmpty()){
                    continue;
                }

                String[] parts = line.split("\\s+");

                if (parts.length != 4){
                    throw new IOException("Bad move line: " + line); 
                }

                try {
                    recorder.recordMove(new Move(
                        Integer.parseInt(parts[0]),
                        Integer.parseInt(parts[1]),
                        Integer.parseInt(parts[2]),
                        Integer.parseInt(parts[3])
                    ));
                } catch (NumberFormatException e){
                    throw new IOException("Bad move line: " + line);
                } 
            }
            return recorder;
        }
        
    }
}