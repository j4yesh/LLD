# Battleship — Problem Statement

## Problem Description

**Battleship** is a classic two-player turn-based strategy game where players attempt to destroy each other's hidden naval fleet.

- The game is played on a 2D ocean grid (default: $5 \times 5$).
- Each player places their fleet of ships on their own ocean grid.
- Ships are hidden from the opponent (**Fog of War**).
- Players take turns firing missiles at specific coordinates `(row, col)` on the opponent's grid.
- After each strike, the player receives immediate feedback:
  - **Hit**: The missile struck a coordinate containing a ship.
  - **Miss**: The missile landed in open water.
- The first player to sink all opponent ships wins the game.

![Battleship Gameplay](./assets/battleship_gameplay.svg)

---

## Functional Requirements

1. **Game Setup**:
   - Initialize a game for 2 players on a configurable grid (default: $5 \times 5$).
   - Both players select their initial ship arrangement from a set of predefined configurations.

2. **Player Support**:
   - The game must support both a human player entering moves interactively and an automated bot player.

3. **Turn Progression & Firing**:
   - Players alternate turns selecting target coordinates `(row, col)`.
   - Players should see their own fleet state and their previous strike attempts on the opponent's sea.
   - Opponent ships must remain hidden unless they have been struck.

4. **Move Validation**:
   - Input coordinates outside the grid boundaries must be rejected.
   - Firing at an already attacked coordinate (whether hit or missed) must be rejected.
   - An invalid move should not forfeit the player's turn; the player must be prompted to re-enter.

5. **Win Condition**:
   - When a player strikes the final remaining ship segment of the opponent, the game must announce that player as the winner and end immediately.

---

## Non-Functional Requirements

1. **Object-Oriented Design**:
   - Clean domain modeling following SOLID principles.
   - Strong encapsulation: internal board representations must not be leaked or mutated directly by external components.

2. **Extensibility**:
   - The architecture must make it easy to introduce new player behaviors (e.g., smart AI, network players) without altering core game loop logic.
   - The system should easily accommodate different board sizes and rule variations.

3. **Separation of Concerns**:
   - Clear decoupling between game orchestration, state management, rule validation, and user presentation.
