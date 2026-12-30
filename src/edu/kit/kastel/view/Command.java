package edu.kit.kastel.view;
/**
 * Represents a command that can be executed.
 * @author uhqxi
 * @version 1.0
 */
public interface Command {
    /**
     * Executes the command.
     * @throws InvalidArgumentException if the command arguments are invalid
     *                               or the command cannot be executed properly
     */

    void run() throws InvalidArgumentException;
}

