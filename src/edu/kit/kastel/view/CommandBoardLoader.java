package edu.kit.kastel.view;

import edu.kit.kastel.model.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
/**
 * Command to load a board from a file and initialize the game.
 * @author uhqxi
 * @version 1.0
 */
public class CommandBoardLoader implements Command {
    private static final String ERROR_READ_FILE = "Error, could not read file";
    private static final String ERROR_INVALID_BOARD = "Error, invalid board";
    private static final String ENCODING = "UTF-8";

    private BoardLoader boardLoader; // kept in case you need it elsewhere
    private String path;
    private Game game;

    /**
     * Constructs a CommandBoardLoader with the given BoardLoader, Game, and file path.
     *
     * @param boardLoader the board loader to use
     * @param game        the game to initialize
     * @param path        the path to the board file
     */
    public CommandBoardLoader(BoardLoader boardLoader, Game game, String path) {
        this.boardLoader = boardLoader;
        this.path = path;
        this.game = game;
    }

    /**
     * Loads the board from the file, initializes the game, and prints the board file contents.
     */
    @Override
    public void run() {

        final List<String> lines;
        try {
            // Read once
            lines = Files.readAllLines(Path.of(path),
                    StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println(ERROR_READ_FILE);
            return;
        }

        for (String line : lines) {
            System.out.println(line);
        }
        try {
            BoardLoader.BoardParseResult board = boardLoader.parse(lines);
            GameState initial = GameState.fromRaw(
                    board.getheight(),
                    board.getwidth(),
                    board.getcells(),
                    board.getspawns()
            );
            game.loadGame(initial);
        } catch (InvalidArgumentException e) {
            System.err.println(ERROR_INVALID_BOARD);
        }
    }











}
