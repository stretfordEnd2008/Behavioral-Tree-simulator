package edu.kit.kastel.view;

/**
 * Class representing an input for the game interpreter.
 * It holds the command type and associated arguments parsed from an input line.
 * @author uhqxi
 * @version 1.0
 */
public final class InputForGameInterpreter {

    private CommandTypes type;
    private String[] args;

    /**
     * Constructs an InputForGameInterpreter with the specified command type and arguments.
     *
     * @param type the command type parsed from the input
     * @param args the arguments associated with the command
     */
    public InputForGameInterpreter(CommandTypes type, String[] args) {
        this.type = type;
        this.args = args;
    }

    /**
     * Returns the command type of this input.
     *
     * @return the command type
     */
    public CommandTypes getType() {
        return type;
    }

    /**
     * Returns the arguments associated with this command.
     *
     * @return an array of argument strings
     */
    public String[] getArgs() {
        return args;
    }
}

