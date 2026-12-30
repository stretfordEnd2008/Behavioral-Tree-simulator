package edu.kit.kastel.view;

import java.util.List;
import java.util.ArrayList;

import edu.kit.kastel.model.InvalidArgumentException;

/**
 * Converts input lines into commands.
 *
 * @author uhqxi
 * @version 1.0
 */

public class CommandLineInterpreter {
    // Command keywords
    private static final String CMD_LOAD_BOARD = "load board";
    private static final String CMD_LOAD_TREES = "load trees";
    private static final String CMD_RESET_TREE = "reset tree";
    private static final String CMD_JUMP_TO = "jump to";
    private static final String CMD_NEXT_ACTION = "next action";
    private static final String CMD_PRINT_POSITION = "print position";
    private static final String CMD_LIST_LADYBUGS = "list ladybugs";
    private static final String CMD_ADD_SIBLING = "add sibling";
    private static final String CMD_HEAD = "head";

    // Regex and bracket characters
    private static final String REGEX_WHITESPACE = "\\s+";
    private static final char BRACKET_ROUND_OPEN = '(';
    private static final char BRACKET_ROUND_CLOSE = ')';
    private static final char BRACKET_SQUARE_OPEN = '[';
    private static final char BRACKET_SQUARE_CLOSE = ']';

    // Messages
    private static final String MSG_EMPTY = "Empty";
    private static final String MSG_INVALID = "invalid ";
    private static final int ARG_COUNT_ONE = 1;
    private static final int ARG_COUNT_TWO = 2;
    private static final int ARG_COUNT_THREE = 3;
    private static final int ARG_COUNT_ZERO = 0;
    /**
     * Creates the interpreter.
     */
    public CommandLineInterpreter() {
    }

    /**
     * Parses input into a command with args.
     *
     * @param command input line
     * @return parsed command
     * @throws InvalidArgumentException if invalid
     */
    public InputForGameInterpreter convertToCommand(String command) throws InvalidArgumentException {
        String[] tokens = smartSplit(command);
        if (tokens.length == 0 || tokens[0].isEmpty()) {
            throw new InvalidArgumentException(MSG_EMPTY);
        }
        String oneLower = tokens[0].toLowerCase();
        String twoLower = (tokens.length >= 2)
                ? oneLower + " " + tokens[1].toLowerCase()
                : oneLower;

        CommandTypes type = toType(oneLower, twoLower);
        int headWords = headWords(twoLower);
        int minArgs = minArgs(twoLower, oneLower);
        int maxArgs = maxArgs(twoLower, oneLower);

        int actualArgs = Math.max(0, tokens.length - headWords);
        if (actualArgs < minArgs || actualArgs > maxArgs) {
            throw new InvalidArgumentException(MSG_INVALID + "argument count for '" + twoLower + "'");
        }


        String[] args = drop(tokens, headWords);
        return new InputForGameInterpreter(type, args);
    }
    private static CommandTypes toType(String oneLower, String twoLower) throws InvalidArgumentException {
        switch (twoLower) {
            case CMD_LOAD_BOARD:
                return CommandTypes.COMMAND_LOAD_BOARD;
            case CMD_LOAD_TREES:
                return CommandTypes.COMMAND_LOAD_TREES;
            case CMD_RESET_TREE:
                return CommandTypes.COMMAND_RESET_TREE;
            case CMD_JUMP_TO:
                return CommandTypes.COMMAND_JUMP_TO;
            case CMD_NEXT_ACTION:
                return CommandTypes.COMMAND_NEXT_ACTION;
            case CMD_PRINT_POSITION:
                return CommandTypes.COMMAND_RETURN_POSITION;
            case CMD_LIST_LADYBUGS:
                return CommandTypes.COMMAND_LIST_LADYBUGS;
            case CMD_ADD_SIBLING:
                return CommandTypes.COMMAND_ADD_SIBLING;
            default:
                if (CMD_HEAD.equals(oneLower)) {
                    return CommandTypes.COMMAND_HEAD;
                }
                throw new InvalidArgumentException(MSG_INVALID + twoLower);
        }
    }

    private static int headWords(String twoLower) {
        if (CMD_HEAD.equals(twoLower) || twoLower.startsWith(CMD_HEAD + " ")) {
            return 1;
        }
        return twoLower.contains(" ") ? 2 : 1;
    }

    private static int minArgs(String twoLower, String oneLower) throws InvalidArgumentException {
        switch (twoLower) {
            case CMD_LOAD_BOARD:
                return ARG_COUNT_ONE;
            case CMD_LOAD_TREES:
                return ARG_COUNT_ONE;
            case CMD_RESET_TREE:
                return ARG_COUNT_ONE;
            case CMD_JUMP_TO:
                return ARG_COUNT_TWO;
            case CMD_NEXT_ACTION:
                return ARG_COUNT_ZERO;
            case CMD_PRINT_POSITION:
                return ARG_COUNT_ONE;
            case CMD_LIST_LADYBUGS:
                return ARG_COUNT_ZERO;
            case CMD_ADD_SIBLING:
                return ARG_COUNT_THREE;
            default:
                return CMD_HEAD.equals(oneLower) ? ARG_COUNT_ONE : err(twoLower);
        }
    }

    private static int maxArgs(String twoLower, String oneLower) throws InvalidArgumentException {
        switch (twoLower) {
            case CMD_LOAD_BOARD:
                return 1;
            case CMD_LOAD_TREES:
                return Integer.MAX_VALUE;
            case CMD_RESET_TREE:
                return ARG_COUNT_ONE;
            case CMD_JUMP_TO:
                return ARG_COUNT_TWO;
            case CMD_NEXT_ACTION:
                return ARG_COUNT_ZERO;
            case CMD_PRINT_POSITION:
                return ARG_COUNT_ONE;
            case CMD_LIST_LADYBUGS:
                return 0;
            case CMD_ADD_SIBLING:
                return 3;
            default:
                return CMD_HEAD.equals(oneLower) ? 1 : err(twoLower);
        }
    }

    private static int err(String twoLower) throws InvalidArgumentException {
        throw new InvalidArgumentException(MSG_INVALID + twoLower);
    }

    private static String[] drop(String[] dropString, int num) {
        if (num >= dropString.length) {
            return new String[0];
        }
        String[] newDropString = new String[dropString.length - num];
        System.arraycopy(dropString, num, newDropString, 0, newDropString.length);
        return newDropString;
    }


    private static String[] smartSplit(String stringToSplit) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        int round = 0;
        int square = 0;
        for (int i = 0; i < stringToSplit.length(); i++) {
            char ch = stringToSplit.charAt(i);

            // track bracket nesting
            if (ch == BRACKET_ROUND_OPEN) {
                round++;
            } else if (ch == BRACKET_ROUND_CLOSE && round > 0) {
                round--;
            } else if (ch == BRACKET_SQUARE_OPEN) {
                square++;
            } else if (ch == BRACKET_SQUARE_CLOSE && square > 0) {
                square--;
            }

            if (Character.isWhitespace(ch) && round == 0 && square == 0) {
                if (!cur.isEmpty()) {
                    out.add(cur.toString());
                    cur.setLength(0);
                }
            } else {
                cur.append(ch);
            }
        }
        if (!cur.isEmpty()) {
            out.add(cur.toString());
        }
        return out.toArray(new String[0]);
    }
}
