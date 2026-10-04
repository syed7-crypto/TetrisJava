# Java Tetris

A terminal-based Tetris implementation built from scratch in Java.

![Java Tetris gameplay demo](assets/tetris-demo.gif)

## Features

- Classic seven Tetromino pieces
- Keyboard controls
- Piece movement and rotation
- Collision detection
- Automatic gravity
- Progressive difficulty
- Line clearing
- Score and level system
- Next-piece preview
- Line-clear animation
- Game-over detection
- Terminal rendering
- Unicode or fallback terminal borders

## Controls

| Key | Action |
| --- | --- |
| W | Rotate |
| A | Move left |
| S | Move down |
| D | Move right |
| Q | Quit |

## Requirements

- Java 21 or newer
- JLine 3.30.3

JLine is included in [`lib/jline-3.30.3.jar`](lib/jline-3.30.3.jar).

## Running the Game

Run these commands from the project directory.

### Compile

```powershell
javac -cp "lib\jline-3.30.3.jar" Main.java
```

### Run

```powershell
java -cp ".;lib\jline-3.30.3.jar" Tetris
```

The game uses JLine raw terminal input, so it is best run in a terminal that supports interactive keyboard input.

## How It Works

### Board

`Board` stores the playfield as a 20-row by 10-column character grid. Empty cells are represented by `.` and occupied cells contain the character for the active Tetromino.

### Tetrominoes

`Tetromino` defines the seven pieces: I, O, T, S, Z, J, and L. Each piece stores its shape as a two-dimensional character array. The game keeps both the active piece and the next-piece preview.

### Collision Detection

Before a piece moves or rotates, `Board.canPlace()` checks every occupied cell against the board boundaries and existing cells. A move is applied only when every occupied cell has a valid destination.

### Game Loop

`Tetris.run()` reads keyboard input, applies player actions, advances gravity using elapsed time, and renders the current state. Gravity is disabled after a piece can no longer spawn, leaving the game in its game-over state until the player presses `Q`.

### Line Clearing

When a piece locks, `Board.getFullRows()` identifies complete rows. `Tetris` temporarily marks those rows so the renderer can display the line-clear animation, waits briefly, and then calls `Board.clearFullRows()` to shift the remaining rows downward.

### Scoring

Clearing one, two, three, or four rows awards 100, 300, 500, or 800 points respectively. Every ten cleared lines increases the displayed level and makes gravity faster, with a minimum gravity interval to keep the game playable.

### Rendering

`Board.boardString()` builds the board frame, including the falling piece and any rows currently flashing. `Tetris` renders the score, line count, level, board, and next-piece preview in one terminal view. When the game ends, it replaces the board view with a centered box showing the final score, lines, level, and `Q = Quit`.

## Project Structure

```text
TetrisJava/
├── Main.java
├── JLineTest.java
├── assets/
│   └── tetris-demo.gif
├── lib/
│   └── jline-3.30.3.jar
├── .gitignore
└── README.md
```

`Main.java` contains the `Tetris`, `Tetromino`, and `Board` classes. `JLineTest.java` is a small JLine input/tick test harness and is not required to run the game.

## Built With

- Java
- JLine

## What I Learned

- Java classes and objects
- Two-dimensional arrays
- Game loops
- Collision detection
- Terminal input
- Time-based game mechanics
- State management
- Terminal rendering
- Git and GitHub

## Future Ideas

This project is complete in its current scope. Possible future experiments include:

- Hold piece
- Hard drop
- Colors
- Pause
- High-score persistence
