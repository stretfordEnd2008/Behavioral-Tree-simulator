package edu.kit.kastel.model.actionsandconditions;
import edu.kit.kastel.model.ConditionNode;
import edu.kit.kastel.model.Game;
import edu.kit.kastel.model.LadyBug;

/**
 * Condition node that checks if there exists a path from the ladybug's current position
 * to a specified target coordinate on the game board.
 * @version 1.0
 * @author uhqxi
 */
public class ExistsPathToCondition extends ConditionNode {

    /** Reference to the game model. */
    Game game;
    /** Reference to the ladybug to evaluate from. */
    LadyBug bug;
    private int xCoordinate;
    private int yCoordinate;

    /**
     * Creates a new ExistsPathToCondition node.
     * @param game the game model
     * @param bug the ladybug to evaluate from
     * @param xCoordinate the target xCoordinate-coordinate
     * @param yCoordinate the target yCoordinate-coordinate
     */
    public ExistsPathToCondition(Game game, LadyBug bug, int xCoordinate, int yCoordinate) {
        super(game, bug);
        this.xCoordinate = xCoordinate;
        this.yCoordinate = yCoordinate;
        this.game = game;
        this.bug = bug;
    }

    /**
     * Evaluates whether a path exists from the ladybug's current position to the target (xCoordinate,yCoordinate).
     * @return SUCCESS if a path exists, otherwise FAILURE
     */
    @Override
    public Result tick() {
        Result pathExists = game.existsPath(bug.getXCoordinate(), bug.getYCoordinate(), xCoordinate, yCoordinate);
        return pathExists;
    }
}
