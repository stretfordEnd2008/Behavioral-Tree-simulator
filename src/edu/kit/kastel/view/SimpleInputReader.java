package edu.kit.kastel.view;

/**
 * A simple implementation of the InputReader interface that converts input strings into Command objects.
 * @author uhqxi
 *  @version 1.0
 */
public class SimpleInputReader implements InputReader {
    /**
     * The command line interpreter used to parse input strings.
     */
    private final CommandLineIntepreter commandIntepreter;

    /**
     * The factory used to create Command objects.
     */
    private final CommandFactory factory;

    /**
     * Constructs a SimpleInputReader with the specified CommandFactory.
     *
     * @param factory the CommandFactory used to create Command objects
     */
    public SimpleInputReader(CommandFactory factory) {
        this.factory = factory;
        this.commandIntepreter = new CommandLineIntepreter();
    }

    /**
     * Converts a string input line into a Command object.
     *
     * @param line the input string to convert
     * @return the Command object created from the input line
     * @throws InvalidArgumentException if the input cannot be converted to a valid command
     */
    @Override
    public Command convert(String line) throws InvalidArgumentException {
        InputForGameIntepreter commandConverted = commandIntepreter.convertToCommand(line);
        return factory.create(commandConverted.getType(), commandConverted.getArgs());
    }
}

