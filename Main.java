import java.util.*;
class Tetris{
    Tetromino shape;
    int row, col;
    Board board;
    public Tetris(){
        shape = new Tetromino('O');
        row = 0;
        col = 4;
        board = new Board();
    }
    public static void main(String args[]){
        Tetris game = new Tetris();
        System.out.println("Tetris starting...");
        System.out.println("Tetromino name: " + game.shape.name);
        game.board.print_board(game.shape, game.row, game.col);
        game.moveDown();
        game.board.print_board(game.shape, game.row, game.col);
        System.out.println("Placing Tetromino on the board...");
        if(game.board.canPlace(game.shape, game.row, game.col)){
            game.board.place_tetromino(game.shape, game.row, game.col);
        } else {
            System.out.println("Cannot place Tetromino on the board.");
        }
    }

    public void moveDown(){
        if(board.canPlace(shape, row+1, col)){
            row++;
        } else {
            System.out.println("Cannot move down.");
        }
    }
}
class Tetromino{
    char name;
    char [][]shape;
    public Tetromino(char name){
        System.out.println("Tetromino created");
        this.name = name;
        if(name=='I'){
            shape= new char[][]{
                {'I','I','I','I'},
                {'.','.','.','.'},
                {'.','.','.','.'},
                {'.','.','.','.'}
            };
        }
        else if(name=='O'){
            shape= new char[][]{
                {'O','O'},
                {'O','O'}
            };
        }
        else if(name=='T'){
            shape= new char[][]{
                {'.','T','.'},
                {'T','T','T'},
                {'.','.','.'}
            };
        }
        else if(name=='S'){
            shape= new char[][]{
                {'.','S','S'},
                {'S','S','.'},
                {'.','.','.'}
            };
        }
        else if(name=='Z'){
            shape= new char[][]{
                {'Z','Z','.'},
                {'.','Z','Z'},
                {'.','.','.'}
            };
        }
        else if(name=='J'){
            shape= new char[][]{
                {'J','.','.'},
                {'J','J','J'},
                {'.','.','.'}
            };
        }
        else if(name=='L'){
            shape= new char[][]{
                {'.','.','L'},
                {'L','L','L'},
                {'.','.','.'}
            };
        }
    }
}
class Board{
    static final int H=20;
    static final int B=10;
    char [][]grid= new char[H][B];
    public Board(){
       for (char[] row : grid) {
            Arrays.fill(row, '.');
        } 
    }
    public void print_board(Tetromino shape, int row, int col){
        System.out.println("+ " + "- ".repeat(B) + "+");

        for (int i = 0; i < H; i++) {

            System.out.print("| ");

            for (int j = 0; j < B; j++) {

                char toPrint = grid[i][j];

                for (int x = 0; x < shape.shape.length; x++) {
                    for (int y = 0; y < shape.shape[x].length; y++) {

                        if (shape.shape[x][y] != '.'
                                && row + x == i
                                && col + y == j) {

                            toPrint = shape.shape[x][y];
                        }
                    }
                }

                System.out.print(toPrint + " ");
            }

            System.out.println("|");
        }

        System.out.println("+ " + "- ".repeat(B) + "+");
    }
    public void place_tetromino(Tetromino shape, int x, int y){
        for(int i=0;i<shape.shape.length;i++){
            for(int j=0;j<shape.shape[i].length;j++){
                if(shape.shape[i][j]!='.'){
                    grid[x+i][y+j] = shape.shape[i][j];
                }
            }
        }
        print_board(shape, x, y);
    }
    public boolean canPlace(Tetromino shape, int x, int y){
        for(int i=0;i<shape.shape.length;i++){
            for(int j=0;j<shape.shape[i].length;j++){
                if(shape.shape[i][j]!='.'){
                    if(x+i >= H || y+j >= B || x+i < 0 || y+j < 0){
                        return false;
                    }
                    if(grid[x+i][y+j] != '.'){
                        return false;
                    }
                }
            }
        }
        return true;
    }
}
