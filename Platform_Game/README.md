# BBM104 PA3 Platform Game

YouTube demo video link:

https://youtu.be/xpbo6BW2scY

## Description

This project is a simple 2D platform game made with JavaFX for BBM104 Programming Assignment 3.

The player can move left and right, jump on platforms, collect apples, avoid spikes, and use a spike destroyer skill.

## Controls

- W: Jump
- A: Move left
- D: Move right
- Space: Destroy the nearest spike if the score is at least 5

## Game Rules

- 2 apples and 1 spike spawn every 3 seconds.
- Apples can spawn in the air.
- Spikes spawn on top of terrain or blocks.
- Collecting an apple removes it from the game.
- For every 2 apples collected, the score increases by 1 and one random spike is removed.
- Touching a spike resets the game.
- If the score is 5 or more, pressing Space removes the nearest spike and decreases the score by 5.

## Compile and Run

You should use Oracle Java 8 version for compile and run

```bash
javac GameEngine.java
java GameEngine
```
