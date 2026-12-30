package edu.kit.kastel.model;

import java.io.IOException;
import java.io.Serial;

/**
 * Exception thrown when an invalid argument is provided to a command or method.
 * This is used across the program to signal invalid user input or invalid parameters.
 * @author uhqxi
 * @version 1.0
 */
public class InvalidArgumentException extends IOException {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Constructs a new InvalidArgumentException with the specified detail message.
     *
     * @param message the detail message explaining the cause of the exception
     */
    public InvalidArgumentException(String message) {
        super(message);
    }
}

