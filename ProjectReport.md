# Ludo Game Project Report

**Subject:** Object Oriented Programming Project - Ludo Game
**Language:** Java (Swing)

---

## 1. Introduction
This project implements the classic board game "Ludo" using the Java programming language and the Swing library for the Graphical User Interface (GUI). The project demonstrates core Object-Oriented Programming (OOP) concepts such as encapsulation, class interactions, and event-driven programming.

## 2. Objectives
- To design and implement a fully functional board game logic.
- To create an interactive 2D graphical user interface.
- To demonstrate the use of Java classes to model real-world objects (Players, Board, Tokens).

## 3. Class Structure
The project is divided into four main classes, each with a specific responsibility:

### 3.1 Main.java
This is the entry point of the application. It sets up the main application window (`JFrame`) and initializes the game components.

### 3.2 LudoLogic.java
This class acts as the "Brain" of the game. It handles:
- **Game State**: Keeps track of whose turn it is.
- **Rules**: valid moves, killing opponents, rolling dice (1-6).
- **Players**: Manages the 4 Player objects.

### 3.3 Player.java
This class represents a single player (Red, Green, Yellow, Blue).
- **Attributes**: Color, Name, Array of Token positions.
- **Token Tracking**: Each token is tracked by an integer representing its position on the path (0-51) or in base (-1).

### 3.4 GamePanel.java
This class handles the **View** (what the user sees) and **Controller** (user input).
- **Rendering**: It draws the grid, the colored bases, the paths, and the tokens using Java's `Graphics2D` API.
- **Interaction**: It detects mouse clicks to roll the dice or select a token to move.

## 4. How to Run
1.  Ensure Java Development Kit (JDK) is installed.
2.  Compile the code: `javac src/ludo/*.java -d bin`
3.  Run the game: `java -cp bin ludo.Main`

## 5. Game Rules Implemented
- **Start**: Players must roll a 6 to move a token out of the base.
- **Movement**: Tokens move clockwise around the board based on dice value.
- **Killing**: If a token lands on an opponent's token, the opponent is sent back to base (except on safe squares/home path).
- **Win**: The game continues until a player moves all tokens to the center.

## 6. Output
The application launches a window displaying the 15x15 Ludo board. Players click the side panel to roll the dice and then click their tokens to move.

---
*Created for College Project Submission*
