public interface Strategy {
    Move determineMove(GameState state, Move playerMove);
    String name();
}