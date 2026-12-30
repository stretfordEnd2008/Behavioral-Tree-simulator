package edu.kit.kastel.view;

/**
 * Enum representing the different types of commands available.
 * @author uhqxi
 * @version 1.0
 */
public enum CommandTypes {
    /**
     * Command to load the board.
     */
    COMMAND_LOAD_BOARD,
    /**
     * Command to load trees.
     */
    COMMAND_LOAD_TREES,
    /**
     * Command to list all ladybugs.
     */
    COMMAND_LIST_LADYBUGS,
    /**
     * Command to reset a tree.
     */
    COMMAND_RESET_TREE,
    /**
     * Command to jump to a specific location.
     */
    COMMAND_JUMP_TO,
    /**
     * Sets the current node of a ladybug to a specific ID.
     */
    COMMAND_HEAD,
    /**
     * Outputs the identifier of the current node of a ladybug.
     */
    COMMAND_ADD_SIBLING,
    /**
     * Adds a sibling node in the tree of a ladybug.
     */
    COMMAND_NEXT_ACTION,
    /**
     * Executes the next action for all ladybugs and returns the result.
     */
    COMMAND_RETURN_POSITION;
}

