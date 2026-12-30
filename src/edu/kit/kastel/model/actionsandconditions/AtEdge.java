package edu.kit.kastel.model.actionsandconditions;

import edu.kit.kastel.model.LadyBug;
import edu.kit.kastel.model.ConditionNode;
import edu.kit.kastel.model.Game;

/**
 * Condition node that checks whether a ladybug is currently at the edge of the game board.
 * Evaluates to SUCCESS if the ladybug is on the border; otherwise FAILURE.
 * @author uhqxi
 * @version 1.0
 */
public final class AtEdge extends ConditionNode {
    /**
     * Creates a new AtEdge condition node.
     * @param game the game model
     * @param bug the ladybug to evaluate
     */
    public AtEdge(Game game, LadyBug bug) {
        super(game, bug);
    }

    /**
     * Evaluates whether the ladybug is at the edge of the board.
     * @return SUCCESS if the ladybug is at the edge, otherwise FAILURE
     */
    @Override
    public Result tick() {
        int xCoordinateForEdge = ladyBug.getXCoordinate();
        int yCoordinateForEdge = ladyBug.getYCoordinate();
        boolean edge = (xCoordinateForEdge == 1 || yCoordinateForEdge == 1
                ||
                xCoordinateForEdge == game.getWidth() || yCoordinateForEdge == game.getHeight());
        return conditionResult(edge);
    }
}
