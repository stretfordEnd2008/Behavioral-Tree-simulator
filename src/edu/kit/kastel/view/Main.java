package edu.kit.kastel.view;

import edu.kit.kastel.model.Game;

/**
 * Main class to start the game application.
 * @author uhqxi
 *  @version 1
 */
public final class Main {

    private Main() {
    }

    /**
     * The entry point of the application.
     *
     * @param args the command line arguments
     */
    public static void main(String[] args) {


        BoardLoader boardLoader = new BoardLoader();
        OutputPrinter printer = new OutputPrinter();
        Game game = new Game();
        CommandFactory factory = new CommandFactory(boardLoader, printer, game);
        SimpleInputReader reader = new SimpleInputReader(factory);
        UserInterface userInterface = new UserInterface(reader, printer);
        userInterface.run();
    }
}
