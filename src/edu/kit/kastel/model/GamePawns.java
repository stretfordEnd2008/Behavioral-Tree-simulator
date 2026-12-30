package edu.kit.kastel.model;

/**
 * Enum representing different types of game pawns with their associated symbols.
 *
 * @author uhqxi
 * @version 1.0
 */
public enum GamePawns {
    /**
     * Represents an empty space, symbol '.'.
     */
    EMPTY('.'),
    /**
     * Represents a tree, symbol '#'.
     */
    TREE('#'),
    /**
     * Represents a leaf, symbol '*'.
     */
    LEAF('*'),
    /**
     * Represents a mushroom, symbol 'o'.
     */
    MUSHROOM('o'),
    /**
     * Represents a bug facing up, symbol '^'.
     */
    BUG_UP('^'),
    /**
     * Represents a bug facing right, symbol '>'.
     */
    BUG_RIGHT('>'),
    /**
     * Represents a bug facing down, symbol 'v'.
     */
    BUG_DOWN('v'),
    /**
     * Represents a bug facing left, symbol '<'.
     */
    BUG_LEFT('<');

    private final char symbol;

    /**
     * Constructs a gamePawn enum constant with the specified symbol.
     *
     * @param symbol the character symbol representing the pawn
     */
    GamePawns(char symbol) {
        this.symbol = symbol;
    }

    /**
     * Returns the character symbol associated with this game pawn.
     *
     * @return the symbol character
     */
    public char getSymbol() {
        return symbol;
    }

    /**
     * Returns the GamePawns enum constant corresponding to the given character symbol.
     *
     * @param boardCharacter the character symbol to look up
     * @return the matching GamePawns constant, or null if no match is found
     */
    public static GamePawns fromChar(char boardCharacter) {
        for (GamePawns g : values()) {
            if (g.symbol == boardCharacter) {
                return g;
            }
        }
        return null; // or throw
    }
}

