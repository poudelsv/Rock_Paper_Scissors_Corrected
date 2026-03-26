public enum Move {
    ROCK, PAPER, SCISSORS;

    public static Move beats(Move m) {
        return switch (m) {
            case ROCK -> PAPER;       // paper covers rock
            case PAPER -> SCISSORS;   // scissors cuts paper
            case SCISSORS -> ROCK;    // rock breaks scissors
        };
    }
}