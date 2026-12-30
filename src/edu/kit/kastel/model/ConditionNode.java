package edu.kit.kastel.model;


import edu.kit.kastel.model.actionsandconditions.AtEdge;
import edu.kit.kastel.model.actionsandconditions.LeafFront;
import edu.kit.kastel.model.actionsandconditions.MushroomFront;
import edu.kit.kastel.model.actionsandconditions.TreeFront;
import edu.kit.kastel.model.actionsandconditions.ExistsPathBetweenCells;
import edu.kit.kastel.model.actionsandconditions.ExistsPathToCondition;

/**
 * Condition node (leaf) that evaluates a textual condition against the {@link Game} and {@link LadyBug}.
 * Supported conditions include {@code leafFront}, {@code treeFront}, {@code mushroomFront}, {@code atEdge},
 * {@code existsPath X,Y}, and {@code existsPathBetween X1,Y1 X2,Y2}.
 *
 * @author uhqxi
 * @version 1.0
 */
public class ConditionNode implements Node {
    // --- Constants to avoid magic strings/characters ---
    private static final String COND_LEAF_FRONT = "leafFront";
    private static final String COND_TREE_FRONT = "treeFront";
    private static final String COND_MUSHROOM_FRONT = "mushroomFront";
    private static final String COND_AT_EDGE = "atEdge";

    private static final String KW_EXISTS_PATH = "existsPath";
    private static final String KW_EXISTS_PATH_WITH_SPACE = "existsPath ";
    private static final String KW_EXISTS_PATH_BETWEEN = "existsPathBetween";
    private static final String KW_EXISTS_PATH_BETWEEN_WITH_SPACE = "existsPathBetween ";
    private static final String FAILURE_WITH_SPACE = " FAILURE";
    private static final String LABEL_EXISTS_PATH = "existsPath";
    private static final String LABEL_EXISTS_PATH_BETWEEN = "existsPathBetween";

    private static final String SPACE = " ";
    private static final String EMPTY = "";

    private static final char CHAR_OPEN_PAREN = '(';
    private static final char CHAR_CLOSE_PAREN = ')';
    private static final char CHAR_COMMA = ',';

    private static final String REGEX_ONE_OR_MORE_SPACES = "\\s+";

    private static final String ERR_EXISTS_PATH = "Error Malformed coordinates for existsPath: ";
    private static final String ERR_EXISTS_PATH_BETWEEN = "Malformed coordinates for existsPathBetween: ";

    private static final int COORD_PAIR_LEN = 2;

    /**
     * Unique identifier of this condition node.
     */
    public String nodeId;
    /**
     * Normalized condition expression to evaluate.
     */
    public String condition;
    /**
     * Flag propagated from actions if needed; conditions normally keep this {@code false}.
     */
    public boolean occouredAction = false;
    /**
     * Game model used for condition checks.
     */
    protected final Game game;
    /**
     * Ladybug instance the condition refers to.
     */
    protected final LadyBug ladyBug;

    /**
     * Creates a condition node.
     *
     * @param game      game model
     * @param ladyBug   current ladybug
     * @param nodeId    node identifier
     * @param condition textual condition (will be normalized)
     */
    protected ConditionNode(Game game, LadyBug ladyBug, String nodeId, String condition) {
        this.game = game;
        this.ladyBug = ladyBug;
        this.nodeId = nodeId;
        this.condition = condition;
    }

    /**
     * Convenience constructor without id/condition (e.g., for factories).
     *
     * @param game    game model
     * @param ladyBug current ladybug
     */
    protected ConditionNode(Game game, LadyBug ladyBug) {
        this.game = game;
        this.ladyBug = ladyBug;
    }

    /**
     * returns Condition.
     *
     * @return {@link NodeTypes#condition}.
     */@Override
    public NodeTypes getNodeType() {
        return NodeTypes.condition;

    }

    /**
     * Factory method that normalizes spacing and creates a {@code ConditionNode}.
     *
     * @param id        node id
     * @param condition condition string
     * @param game      game model
     * @param bug       target ladybug
     * @return a new {@code ConditionNode}
     */
    public static ConditionNode from(String id, String condition, Game game, LadyBug bug) {
        // normalize spacing once
        String norm = condition == null ? EMPTY : condition.trim().replaceAll(REGEX_ONE_OR_MORE_SPACES, SPACE);
        return new ConditionNode(game, bug, id, norm);
    }

    /**
     * Sets the node identifier.
     *
     * @param id new id
     */@Override
    public void setNodeID(String id) {
        this.nodeId = id;
    }

    /**
     * Evaluates the configured condition and returns SUCCESS/FAILURE.
     * Prints the required trace lines according to the assignment.
     *
     * @return evaluation result
     * @throws InvalidArgumentException if parsing/validation fails
     */@Override
    public Result tick() throws InvalidArgumentException {
        if (condition == null || condition.isBlank()) {
            System.out.println(ladyBug.getBugId() + " " + nodeId + " " + condition + " " + FAILURE_WITH_SPACE);
            return Result.failure();
        }
        String condition = this.condition.trim();
        condition = condition.replaceAll(REGEX_ONE_OR_MORE_SPACES, SPACE);
        if (condition.equals(COND_LEAF_FRONT)) {
            Result leafFront = new LeafFront(game, ladyBug).tick();
            ladyBug.setCurrentHeadId(nodeId);
            System.out.println(ladyBug.getBugId() + " " + nodeId + " " + condition + " " + leafFront.getResult());
            return leafFront;
        } else if (condition.equals(COND_TREE_FRONT)) {
            Result treeFront = new TreeFront(game, ladyBug).tick();
            ladyBug.setCurrentHeadId(nodeId);
            System.out.println(ladyBug.getBugId() + " " + nodeId + " " + condition + " " + treeFront.getResult());
            return treeFront;
        } else if (condition.equals(COND_MUSHROOM_FRONT)) {
            Result mushroomFront = new MushroomFront(game, ladyBug).tick();
            ladyBug.setCurrentHeadId(nodeId);
            System.out.println(ladyBug.getBugId() + " " + nodeId + " " + condition + " " + mushroomFront.getResult());
            return mushroomFront;
        } else if (condition.equals(COND_AT_EDGE)) {
            Result atEdge = new AtEdge(game, ladyBug).tick();
            ladyBug.setCurrentHeadId(nodeId);
            System.out.println(ladyBug.getBugId() + " " + nodeId + " " + condition + " " + atEdge.getResult());
            return atEdge;
        }
        if (condition.startsWith(KW_EXISTS_PATH_BETWEEN_WITH_SPACE)) {
            int[] path = parseMultipleSpaces(condition.substring(KW_EXISTS_PATH_BETWEEN_WITH_SPACE.length()));
            Result existsPathBetweenCells = new ExistsPathBetweenCells(game, ladyBug, path[0], path[1], path[2], path[3]).tick();
            ladyBug.setCurrentHeadId(nodeId);
            System.out.println(ladyBug.getBugId() + " " + nodeId
                    + " " + LABEL_EXISTS_PATH_BETWEEN + " " + existsPathBetweenCells.getResult());
            return existsPathBetweenCells;
        }
        if (condition.startsWith(KW_EXISTS_PATH_WITH_SPACE)) {
            int[] path = parseSingleSpace(condition.substring(KW_EXISTS_PATH_WITH_SPACE.length()));
            Result existsPathToCondition = new ExistsPathToCondition(game, ladyBug, path[0], path[1]).tick();
            ladyBug.setCurrentHeadId(nodeId);
            System.out.println(ladyBug.getBugId() + " " + nodeId + " " + LABEL_EXISTS_PATH + " "
                    + path[0] + CHAR_COMMA + path[1] + " " + existsPathToCondition.getResult());
            return existsPathToCondition;
        }
        if (condition.startsWith(KW_EXISTS_PATH)) {
            String rest = condition.substring(KW_EXISTS_PATH.length()).trim();
            if (!rest.isEmpty()) {
                int[] path = parseSingleSpace(rest);
                Result existsPathToCondition = new ExistsPathToCondition(game, ladyBug, path[0], path[1]).tick();
                ladyBug.setCurrentHeadId(nodeId);
                System.out.println(ladyBug.getBugId() + " " + nodeId + " " + LABEL_EXISTS_PATH + " "
                        + path[0] + CHAR_COMMA + path[1] + " " + existsPathToCondition.getResult());
                return existsPathToCondition;
            }
        }
        System.out.println(ladyBug.getBugId() + " " + nodeId + " " + condition + " " + FAILURE_WITH_SPACE);
        return Result.failure();
    }


    /**
     * Helper to convert a boolean into a {@link Result}.
     *
     * @param condition boolean outcome
     * @return {@link Result#success()} if true, otherwise {@link Result#failure()}
     */
    protected Result conditionResult(boolean condition) {
        return condition ? Result.success() : Result.failure();

    }

    /**
     * returns Id of the node.
     *
     * @return node identifier
     */@Override
    public String getNodeID() {
        return nodeId;
    }


    /**
     * Resets transient state; conditions have no internal state to reset.
     */@Override
    public void reset() {
    }



    private static int[] parseSingleSpace(String line) {
        String trimmed = line.trim();
        if (trimmed.startsWith(String.valueOf(CHAR_OPEN_PAREN)) && trimmed.endsWith(String.valueOf(CHAR_CLOSE_PAREN))) {
            trimmed = trimmed.substring(1, trimmed.length() - 1).trim();
        }
        String[] parts = trimmed.split(String.valueOf(CHAR_COMMA));
        if (parts.length != COORD_PAIR_LEN) {
            throw new IllegalArgumentException(ERR_EXISTS_PATH + line);
        }
        int xCoordinates = Integer.parseInt(parts[0].trim());
        int yCoordinates = Integer.parseInt(parts[1].trim());
        return new int[]{xCoordinates, yCoordinates};
    }


    private static int[] parseMultipleSpaces(String inputLine) {
        String trimmed = inputLine.trim();
        String[] pairs = trimmed.split(SPACE);
        if (pairs.length != COORD_PAIR_LEN) {
            throw new IllegalArgumentException(ERR_EXISTS_PATH_BETWEEN + inputLine);
        }
        int[] p1 = parseSingleSpace(pairs[0]);
        int[] p2 = parseSingleSpace(pairs[1]);
        return new int[]{p1[0], p1[1], p2[0], p2[1]};
    }

    /**
     * Conditions do not perform actions.
     *
     * @return always {@code false}
     */
    @Override
    public boolean getActionThisTick() {
        return false;
    }



}
