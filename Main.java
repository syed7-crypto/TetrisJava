import java.util.*;
import java.io.IOException;
import org.jline.terminal.*;
import org.jline.utils.*;

class Tetris {
    Tetromino shape;
    int row, col;
    Board board;
    Random random = new Random();
    Terminal terminal;
    long lastTickTime;
    int lines = 0;
    int score = 0;
    Tetromino nextShape;
    boolean[] clearingRows;
    boolean gameOver;

    public Tetris() throws IOException {
        shape = new Tetromino(randomPiece());
        nextShape = new Tetromino(randomPiece());
        row = 0;
        col = 4;
        board = new Board();
        terminal = TerminalBuilder.builder().build();
        // Raw mode lets the game receive individual movement keys without waiting for Enter.
        terminal.enterRawMode();
        Runtime.getRuntime().addShutdownHook(new Thread(this::restoreCursor));
    }

    public static void main(String args[]) throws Exception {
        Tetris game = new Tetris();
        game.run();
    }

    public void run() throws Exception {
        lastTickTime = System.currentTimeMillis();
        terminal.puts(InfoCmp.Capability.clear_screen);
        terminal.puts(InfoCmp.Capability.cursor_invisible);
        terminal.flush();

        try {
            while (true) {
                if (terminal.reader().ready()) {
                    char ch = (char) terminal.reader().read(0);
                    switch (ch) {
                        case 'a':
                            moveLeft();
                            break;
                        case 'd':
                            moveRight();
                            break;
                        case 's':
                            moveDown();
                            break;
                        case 'w':
                            rotate();
                            break;
                        case 'q':
                            return;
                        default:
                            break;
                    }
                }
                if (!gameOver) {
                    // Gravity is time-based so movement speed increases predictably with each level.
                    int level = lines / 10 + 1;
                    int gravityInterval = Math.max(100, 1100 - 100 * level);
                    long currentTime = System.currentTimeMillis();
                    if (currentTime - lastTickTime >= gravityInterval) {
                        tick();
                        lastTickTime = currentTime;
                    }
                }
                render();
            }
        } finally {
            restoreCursor();
        }
    }

    public void tick() throws Exception {
        if (gameOver) {
            return;
        }

        if (board.canPlace(shape, row + 1, col)) {
            row++;
        } else {
            board.place_tetromino(shape, row, col);
            int cleared = animateAndClearFullRows();
            updateScore(cleared);
            lines += cleared;
            shape = nextShape;
            nextShape = randomPiece();
            if (!spawnPiece(shape)) {
                // The board remains visible so the game-over screen can show the final state and score.
                gameOver = true;
            }
        }
    }

    public int updateScore(int clearedRows) {
        int points = 0;
        switch (clearedRows) {
            case 1:
                points = 100;
                break;
            case 2:
                points = 300;
                break;
            case 3:
                points = 500;
                break;
            case 4:
                points = 800;
                break;
            default:
                break;
        }
        score += points;
        return points;
    }

    public void render() {
        terminal.puts(InfoCmp.Capability.cursor_home);

        if (gameOver) {
            renderGameOver();
            terminal.flush();
            return;
        }

        terminal.writer().printf("Score: %-6d  Lines Cleared: %-6d  Level: %-3d%n",
                score, lines, lines / 10 + 1);

        String frame = board.boardString(
                shape, row, col, supportsUnicodeBoxDrawing(), clearingRows);

        String[] boardLines = frame.split("\n", -1);
        String[] previewLines = nextPreview(supportsUnicodeBoxDrawing());

        for (int i = 0; i < boardLines.length; i++) {
            terminal.writer().print(boardLines[i]);

            if (i < previewLines.length) {
                terminal.writer().print("   ");
                terminal.writer().print(previewLines[i]);
            }

            terminal.writer().print('\n');
        }

        terminal.flush();
    }

    private void renderGameOver() {
        terminal.puts(InfoCmp.Capability.clear_screen);

        boolean unicodeBorders = supportsUnicodeBoxDrawing();
        String horizontal = unicodeBorders ? "─" : "-";
        String vertical = unicodeBorders ? "│" : "|";
        String topLeft = unicodeBorders ? "┌" : "+";
        String topRight = unicodeBorders ? "┐" : "+";
        String bottomLeft = unicodeBorders ? "└" : "+";
        String bottomRight = unicodeBorders ? "┘" : "+";
        int boxWidth = 31;
        String border = horizontal.repeat(boxWidth - 2);
        String[] content = {
                "GAME OVER",
                "",
                String.format("Score: %d", score),
                String.format("Lines: %d", lines),
                String.format("Level: %d", lines / 10 + 1),
                "",
                "Q = Quit"
        };
        int leftPadding = Math.max(0, (terminal.getWidth() - boxWidth) / 2);
        int topPadding = Math.max(0, (terminal.getHeight() - content.length - 2) / 2);
        String padding = " ".repeat(leftPadding);

        terminal.writer().print("\n".repeat(topPadding));
        terminal.writer().println(padding + topLeft + border + topRight);
        for (String line : content) {
            int contentPadding = boxWidth - 2 - line.length();
            int leftContentPadding = contentPadding / 2;
            int rightContentPadding = contentPadding - leftContentPadding;
            terminal.writer().println(
                    padding + vertical
                            + " ".repeat(leftContentPadding)
                            + line
                            + " ".repeat(rightContentPadding)
                            + vertical);
        }
        terminal.writer().println(padding + bottomLeft + border + bottomRight);
    }

    private String[] nextPreview(boolean unicodeBorders) {
        String topLeft = unicodeBorders ? "┌" : "+";
        String topRight = unicodeBorders ? "┐" : "+";
        String bottomLeft = unicodeBorders ? "└" : "+";
        String bottomRight = unicodeBorders ? "┘" : "+";
        String horizontal = unicodeBorders ? "─" : "-";
        String vertical = unicodeBorders ? "│" : "|";

        String[] preview = new String[7];
        preview[0] = "NEXT";
        preview[1] = topLeft + horizontal.repeat(8) + topRight;

        for (int i = 0; i < 4; i++) {
            StringBuilder line = new StringBuilder();
            line.append(vertical);

            for (int j = 0; j < 4; j++) {
                char cell = '.';

                if (i < nextShape.shape.length
                        && j < nextShape.shape[i].length) {
                    cell = nextShape.shape[i][j];
                }

                line.append(cell == '.' ? ". " : cell + " ");
            }

            line.append(vertical);
            preview[i + 2] = line.toString();
        }

        preview[6] = bottomLeft + horizontal.repeat(8) + bottomRight;
        return preview;
    }

    private void restoreCursor() {
        terminal.puts(InfoCmp.Capability.cursor_normal);
        terminal.flush();
    }

    private boolean supportsUnicodeBoxDrawing() {
        return !"dumb".equalsIgnoreCase(terminal.getType());
    }

    public Tetromino randomPiece() {
        char[] pieces = { 'I', 'O', 'T', 'S', 'Z', 'J', 'L' };
        return new Tetromino(pieces[random.nextInt(pieces.length)]);
    }

    public void moveDown() {
        if (gameOver) {
            return;
        }
        if (board.canPlace(shape, row + 1, col)) {
            row++;
        }
    }

    public void moveLeft() {
        if (gameOver) {
            return;
        }
        if (board.canPlace(shape, row, col - 1)) {
            col--;
        }
    }

    public void moveRight() {
        if (gameOver) {
            return;
        }
        if (board.canPlace(shape, row, col + 1)) {
            col++;
        }
    }

    public void rotate() {
        if (gameOver) {
            return;
        }
        int n = shape.shape.length;
        char[][] rotated = new char[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                // A new matrix avoids mutating the active piece until the rotated position is valid.
                rotated[j][n - 1 - i] = shape.shape[i][j];
            }
        }
        Tetromino rotatedShape = new Tetromino(shape.name);
        rotatedShape.shape = rotated;
        if (board.canPlace(rotatedShape, row, col)) {
            shape.shape = rotated;
        }
    }

    public void dropPiece() {
        if (gameOver) {
            return;
        }
        while (board.canPlace(shape, row + 1, col)) {
            render();
            moveDown();
        }
        board.place_tetromino(shape, row, col);
        animateAndClearFullRows();
    }

    private int animateAndClearFullRows() {
        clearingRows = board.getFullRows();
        boolean hasRowsToClear = false;
        for (boolean isFull : clearingRows) {
            if (isFull) {
                hasRowsToClear = true;
                break;
            }
        }

        if (!hasRowsToClear) {
            clearingRows = null;
            return 0;
        }

        // Keep full rows marked while the renderer flashes them before removing their contents.
        render();
        sleepBeforeClearing();
        render();
        sleepBeforeClearing();

        int cleared = board.clearFullRows();
        clearingRows = null;
        return cleared;
    }

    private void sleepBeforeClearing() {
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public boolean spawnPiece(Tetromino type) {
        shape = new Tetromino(type.name);
        nextShape = new Tetromino(randomPiece());
        row = 0;
        col = 4;

        return board.canPlace(shape, row, col);
    }

    public boolean playPiece(Tetromino type) {
        if (gameOver) {
            return false;
        }
        if (!spawnPiece(type)) {
            gameOver = true;
            return false;
        }

        dropPiece();
        return true;
    }
}

class Tetromino {
    char name;
    char[][] shape;

    public Tetromino(Tetromino other) {
        this.name = other.name;
        this.shape = new char[other.shape.length][];
        for (int i = 0; i < other.shape.length; i++) {
            this.shape[i] = Arrays.copyOf(other.shape[i], other.shape[i].length);
        }
    }

    public Tetromino(char name) {
        this.name = name;
        if (name == 'I') {
            shape = new char[][] {
                    { 'I', 'I', 'I', 'I' },
                    { '.', '.', '.', '.' },
                    { '.', '.', '.', '.' },
                    { '.', '.', '.', '.' }
            };
        } else if (name == 'O') {
            shape = new char[][] {
                    { 'O', 'O' },
                    { 'O', 'O' }
            };
        } else if (name == 'T') {
            shape = new char[][] {
                    { '.', 'T', '.' },
                    { 'T', 'T', 'T' },
                    { '.', '.', '.' }
            };
        } else if (name == 'S') {
            shape = new char[][] {
                    { '.', 'S', 'S' },
                    { 'S', 'S', '.' },
                    { '.', '.', '.' }
            };
        } else if (name == 'Z') {
            shape = new char[][] {
                    { 'Z', 'Z', '.' },
                    { '.', 'Z', 'Z' },
                    { '.', '.', '.' }
            };
        } else if (name == 'J') {
            shape = new char[][] {
                    { 'J', '.', '.' },
                    { 'J', 'J', 'J' },
                    { '.', '.', '.' }
            };
        } else if (name == 'L') {
            shape = new char[][] {
                    { '.', '.', 'L' },
                    { 'L', 'L', 'L' },
                    { '.', '.', '.' }
            };
        }
    }
}

class Board {
    static final int H = 20;
    static final int B = 10;
    char[][] grid = new char[H][B];

    public Board() {
        for (char[] row : grid) {
            Arrays.fill(row, '.');
        }
    }

    public String boardString(Tetromino shape, int row, int col, boolean unicodeBorders) {
        return boardString(shape, row, col, unicodeBorders, null);
    }

    public String boardString(
            Tetromino shape,
            int row,
            int col,
            boolean unicodeBorders,
            boolean[] clearingRows) {
        String topLeft = unicodeBorders ? "┌" : "+";
        String topRight = unicodeBorders ? "┐" : "+";
        String bottomLeft = unicodeBorders ? "└" : "+";
        String bottomRight = unicodeBorders ? "┘" : "+";
        String vertical = unicodeBorders ? "│" : "|";
        String horizontal = unicodeBorders ? "─" : "-";
        StringBuilder frame = new StringBuilder();

        frame.append(topLeft).append(horizontal.repeat(B * 2)).append(topRight).append('\n');

        for (int i = 0; i < H; i++) {
            frame.append(vertical);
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
                if (clearingRows != null
                        && i < clearingRows.length
                        && clearingRows[i]) {
                    toPrint = '#';
                }
                frame.append(toPrint).append(' ');
            }
            frame.append(vertical).append('\n');
        }

        frame.append(bottomLeft).append(horizontal.repeat(B * 2)).append(bottomRight).append('\n');
        frame.append("\n");
        frame.append("W = Rotate    A = Left    S = Down    D = Right    Q = Quit\n");
        return frame.toString();
    }

    public void place_tetromino(Tetromino shape, int x, int y) {
        for (int i = 0; i < shape.shape.length; i++) {
            for (int j = 0; j < shape.shape[i].length; j++) {
                if (shape.shape[i][j] != '.') {
                    grid[x + i][y + j] = shape.shape[i][j];
                }
            }
        }
    }

    public boolean canPlace(Tetromino shape, int x, int y) {
        for (int i = 0; i < shape.shape.length; i++) {
            for (int j = 0; j < shape.shape[i].length; j++) {
                if (shape.shape[i][j] != '.') {
                    if (x + i >= H || y + j >= B || x + i < 0 || y + j < 0) {
                        return false;
                    }
                    if (grid[x + i][y + j] != '.') {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    public boolean isRowFull(int row) {
        for (int j = 0; j < B; j++) {
            if (grid[row][j] == '.') {
                return false;
            }
        }
        return true;
    }

    public void clearRow(int row) {
        for (int i = row; i > 0; i--) {
            for (int j = 0; j < B; j++) {
                grid[i][j] = grid[i - 1][j];
            }
        }
        for (int j = 0; j < B; j++) {
            grid[0][j] = '.';
        }
    }

    public int clearFullRows() {
        int clearedRows = 0;
        for (int i = H - 1; i >= 0; i--) {
            if (isRowFull(i)) {
                clearRow(i);
                i++; // Clearing shifts the row above down, so it must be checked again.
                clearedRows++;
            }
        }
        return clearedRows;
    }

    public boolean[] getFullRows() {
    boolean[] fullRows = new boolean[H];

    for (int i = 0; i < H; i++) {
        fullRows[i] = isRowFull(i);
    }

    return fullRows;
}
}
