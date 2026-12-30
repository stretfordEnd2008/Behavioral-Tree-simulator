package edu.kit.kastel.model.actionsandconditions;

import edu.kit.kastel.model.ConditionNode;
import edu.kit.kastel.model.Game;
import edu.kit.kastel.model.LadyBug;

/**
 * Condition node that checks if there exists a path between two given coordinates on the board.
 * Evaluates to SUCCESS if a path exists, otherwise FAILURE.
 * @version 1.0
 * @author uhqxi
 */
public class ExistsPathBetweenCells extends ConditionNode {

    /** Reference to the game model. */
    Game game;
    /** Reference to the ladybug (not directly used for evaluation). */
    LadyBug bug;

    private int firstElementX;
    private int firstElementY;
    private int secondElementX;
    private int secondElementY;

    /**
     * Creates a new ExistsPathBetweenCells condition.
     * @param game the game model
     * @param bug the ladybug reference
     * @param firstElementX the x-coordinate of the first cell
     * @param firstElementY the yCoordinate-coordinate of the first cell
     * @param secondElementX the x-coordinate of the second cell
     * @param secondElementY the yCoordinate-coordinate of the second cell
     */
    public ExistsPathBetweenCells(Game game, LadyBug bug, int firstElementX, int firstElementY, int secondElementX, int secondElementY) {
        super(game, bug);
        this.firstElementX = firstElementX;
        this.firstElementY = firstElementY;
        this.secondElementX = secondElementX;
        this.secondElementY = secondElementY;
        this.game = game;

    }

    /**
     * Evaluates whether a path exists between the two specified cells.
     * @return SUCCESS if a path exists, otherwise FAILURE
     */
    @Override
    public Result tick() {
        Result pathExists = game.existsPath(firstElementX, firstElementY, secondElementX, secondElementY);
        return pathExists;
    }
}
