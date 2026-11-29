// This class is used to store a board tile's position
public class Tile extends javafx.scene.layout.Pane {
    int row;
    int col;
    
    // Stores the position of a tile upon creation
    public Tile(int row, int col){
        this.row = row;
        this.col = col;
    }

    public int getRow(){
        return this.row;
    }

    public int getCol(){
        return this.col;
    }


}
