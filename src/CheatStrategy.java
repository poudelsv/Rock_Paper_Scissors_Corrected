public class CheatStrategy implements Strategy {
    @Override
    public Move determineMove(GameState state, Move playerMove) {
        if (playerMove == null) {
            return Move.ROCK;
        }
        return Move.beats(playerMove);
    }

    @Override
    public String name() {
        return "Cheat";
    }
}