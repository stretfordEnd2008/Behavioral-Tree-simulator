package edu.kit.kastel.view;

import edu.kit.kastel.model.Game;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Prints the current head node ID of a LadyBug.
 * @author uhqxi
 * @version 1.0
 */
public final class CommandFactory {

     // your model/service; replace with what you have
    private static final char SPACE = ' ';
    private static final int ARG_COUNT_ONE = 1;
    private static final int ARG_COUNT_TWO = 2;
    private static final int ARG_COUNT_THREE = 3;
    private static final String ERR_LOAD_BOARD_ARGS = "Error: load board needs <path>";
    private static final String ERR_LOAD_TREES_MIN_ARGS = "Error, load trees needs at least one <path>";
    private static final String ERR_RESET_TREE_ARGS = "Error: reset tree needs <ladybug>";
    private static final String ERR_JUMP_TO_ARGS = "Error: jump to needs <ladybug> <nodeId>";
    private static final String ERR_HEAD_ARGS = "Error: head needs <ladybug>";
    private static final String ERR_ADD_SIBLING_MIN_ARGS = "Error: add sibling needs <ladybug> <nodeid> <node>";
    private static final String ERR_PRINT_POSITION_ARGS = "Error, print position needs <ladybug>";
    private static final String ERR_LADYBUG_INT = "Error ladybug must be an integer";
    private static final String ERR_LADYBUG_INT_WITH_COMMA = "Error, ladybug must be an integer";
    private final BoardLoader boardLoader;
    private final OutputPrinter printer;
    private final Game game;
    /**
     * Creates a new {@code CommandFactory} to build commands for the game.
     * @param boardLoader loads boards
     * @param printer     prints output
     * @param game        the game
     */
    public CommandFactory(BoardLoader boardLoader,
                          OutputPrinter printer, Game game) {
        this.boardLoader = boardLoader;
        this.game = game;
        this.printer = printer;
    }

    /**
     * Creates a command of given type with args.
     * @param type command type
     * @param args command arguments
     * @return created Command
     * @throws InvalidArgumentException if args are invalid
     */
    public Command create(CommandTypes type, String[] args)
            throws InvalidArgumentException {
        return switch (type) {
            case COMMAND_LOAD_BOARD -> {
                requireArgs(args, ARG_COUNT_ONE, ERR_LOAD_BOARD_ARGS);
                yield new CommandBoardLoader(boardLoader, game, args[0]);
            }

            case Command_LOAD_TREES -> {
                requireMinArgs(args, ARG_COUNT_ONE, ERR_LOAD_TREES_MIN_ARGS);
                List<Path> paths = new ArrayList<>();
                for (String p : args) {
                    paths.add(Path.of(p));
                }
                yield new CommandLoadTrees(game, paths);
            }
            case COMMAND_RESET_TREE -> {
                requireArgs(args, ARG_COUNT_ONE, ERR_RESET_TREE_ARGS);
                int id = parseInt(args[0], ERR_LADYBUG_INT);
                yield new CommandResetTree(game, id);
            }
            case COMMAND_JUMP_TO -> {
                requireArgs(args, ARG_COUNT_TWO, ERR_JUMP_TO_ARGS);
                int ladybug = parseInt(args[0], ERR_LADYBUG_INT);
                String nodeId = args[1];
                yield new CommandJumpTo(game, ladybug, nodeId);
            }
            case COMMAND_HEAD -> {
                requireArgs(args, ARG_COUNT_ONE, ERR_HEAD_ARGS);
                int ladybug = parseInt(args[0], ERR_LADYBUG_INT);
                yield new CommandHead(game, ladybug);
            }
            case COMMAND_ADD_SIBLING -> {
                requireMinArgs(args, ARG_COUNT_THREE, ERR_ADD_SIBLING_MIN_ARGS);
                int ladybug = parseInt(args[0], ERR_LADYBUG_INT);
                String id = args[1];
                String nodeDef = joinFrom(args, ARG_COUNT_TWO);
                yield new CommandAddSibling(game, ladybug, id, nodeDef);
            }
            case COMMAND_NEXT_ACTION -> new CommandNextAction(game);
            case COMMAND_LIST_LADYBUGS -> new CommandListLadyBugs(game);

            case COMMAND_RETURN_POSITION -> {
                requireArgs(args, ARG_COUNT_ONE, ERR_PRINT_POSITION_ARGS);
                int id = parseInt(args[0], ERR_LADYBUG_INT_WITH_COMMA);
                yield new CommandReturnPosition(game, id);
            }
        };
    }

    private static void requireArgs(String[] arguments, int requiredLength, String msg)
            throws InvalidArgumentException {
        if (arguments.length != requiredLength) {
            throw new InvalidArgumentException(msg);
        }
    }

    private static void requireMinArgs(String[] arguments, int requiredLength, String msg)
            throws InvalidArgumentException {
        if (arguments.length < requiredLength) {
            throw new InvalidArgumentException(msg);
        }
    }

    private static int parseInt(String number, String msg)
            throws InvalidArgumentException {
        try {
            return Integer.parseInt(number);
        } catch (NumberFormatException e) {
            throw new InvalidArgumentException(msg);
        }
    }

    private static String joinFrom(String[] arguments, int noOfJoins) {
        if (noOfJoins >= arguments.length) {
            return "";
        }
        StringBuilder sb = new StringBuilder(arguments[noOfJoins]);
        for (int k = noOfJoins + 1; k < arguments.length; k++) {
            sb.append(SPACE).append(arguments[k]);
        }
        return sb.toString();
    }
}
