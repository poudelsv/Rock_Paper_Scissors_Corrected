import java.util.Random;

public class RandomStrategy implements Strategy {
    private final Random rng = new Random();

    @Override
    public Move determineMove(GameState state, Move playerMove) {
        int r = rng.nextInt(3);
        return switch (r) {
            case 0 -> Move.ROCK;
            case 1 -> Move.PAPER;
            default -> Move.SCISSORS;
        };
    }

    @Override
    public String name() {
        return "Random";
    }
}