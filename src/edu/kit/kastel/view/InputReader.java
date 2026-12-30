package edu.kit.kastel.view;

/**
 * Interface for reading and converting input lines into Command objects.
 * @author uhqxi
 * @version 1.0
 */
public interface InputReader {
    /**
     * Converts a given input line into a Command.
     *
     * @param line the input line to convert
     * @return the Command object corresponding to the input line
     * @throws InvalidArgumentException if the input line is invalid or cannot be converted
     */
    Command convert(String line) throws InvalidArgumentException;
}

