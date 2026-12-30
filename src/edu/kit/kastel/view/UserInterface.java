package edu.kit.kastel.view;

import java.util.Scanner;

/**
 * The {@code UserInterface} class provides the interactive
 * command-line interface for the application.
 * <p>
 * It continuously reads user input from {@link System#in},
 * parses it into {@link Command} objects using
 * {@link SimpleInputReader}, and executes them.
 * Errors in the input format or invalid arguments are
 * caught and reported to the user.
 * </p>
 *
 * @author uhqxi
 * @version 1.0
 */

public class UserInterface {
    private static final String PROMPT = "";
    private static final String QUIT_COMMAND = "quit";
    private final SimpleInputReader simpleInputReader;
    private final OutputPrinter printer;


    /**
     * Constructs a new {@code UserInterface}.
     *
     * @param simpleInputReader the input reader responsible for parsing user commands
     * @param printer           the output printer for printing results and error messages
     */
    public UserInterface(SimpleInputReader simpleInputReader, OutputPrinter printer) {
        this.printer = printer;
        this.simpleInputReader = simpleInputReader;
    }

    /**
     * Starts the interactive command loop.
     * <ul>
     *   <li>Prompts the user with {@code > }.</li>
     *   <li>Reads and parses commands using {@link SimpleInputReader}.</li>
     *   <li>Executes the corresponding {@link Command}.</li>
     *   <li>Stops when the user enters {@code quit} or input ends.</li>
     *   <li>Prints an error if the input is invalid.</li>
     * </ul>
     */
    public void run() {

        while (true) {
            Scanner scanner = new Scanner(System.in);
            System.out.print(PROMPT);
            if (!scanner.hasNextLine()) {
                System.out.println();
                break;
            }
            String input = scanner.nextLine().trim();

            if (input.equals(QUIT_COMMAND)) {
                break;
            }
            try {
                Command inputcommandd = simpleInputReader.convert(input);
                inputcommandd.run();

            } catch (InvalidArgumentException e) {
                printer.printError();
            }


        }

    }
}
