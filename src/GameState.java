public class GameState {
    public int playerRockCount = 0;
    public int playerPaperCount = 0;
    public int playerScissorsCount = 0;

    public Move lastPlayerMove = null;

    public void recordPlayerMove(Move move) {
        if (move == null) return;
        switch (move) {
            case ROCK -> playerRockCount++;
            case PAPER -> playerPaperCount++;
            case SCISSORS -> playerScissorsCount++;
        }
        lastPlayerMove = move;
    }

    public int countFor(Move move) {
        return switch (move) {
            case ROCK -> playerRockCount;
            case PAPER -> playerPaperCount;
            case SCISSORS -> playerScissorsCount;
        };
    }

    public Move leastUsed() {
        Move best = Move.ROCK;
        int bestCount = countFor(best);

        for (Move m : Move.values()) {
            int c = countFor(m);
            if (c < bestCount) {
                best = m;
                bestCount = c;
            }
        }
        return best;
    }

    public Move mostUsed() {
        Move best = Move.ROCK;
        int bestCount = countFor(best);

        for (Move m : Move.values()) {
            int c = countFor(m);
            if (c > bestCount) {
                best = m;
                bestCount = c;
            }
        }
        return best;
    }
}