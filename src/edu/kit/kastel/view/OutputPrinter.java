package edu.kit.kastel.view;

/**
 * A class responsible for printing output messages to the console.
 * @author uhqxi
 * @version 1.0
 */
public class OutputPrinter {
    private static final String ERROR_MESSAGE = "Error, the expected step cannot be fulfilled";

    /**
     * Prints the given text to the standard output.
     *
     * @param text the text to be printed
     */
    public void print(String text) {
        System.out.println(text);
    }

    /**
     * Prints the string "Error" to the standard output.
     */
    public void printError() {
        System.out.println(ERROR_MESSAGE);
    }
}
