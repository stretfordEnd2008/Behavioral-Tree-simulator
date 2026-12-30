package edu.kit.kastel.model;


import edu.kit.kastel.model.actionsandconditions.DoAction;

/**
 * Leaf node that performs an action on the {@link LadyBug}/{@link Game}.
 * Supported actions: move, turnLeft, turnRight, placeLeaf, takeLeaf, and fly(x,y).
 *
 * @author uhqxi
 * @version 1.0
 */
public class ActionNode implements Node {
    // Action names
    private static final String ACTION_MOVE = "move";
    private static final String ACTION_TURN_LEFT = "turnLeft";
    private static final String ACTION_TURN_RIGHT = "turnRight";
    private static final String ACTION_PLACE_LEAF = "placeLeaf";
    private static final String ACTION_TAKE_LEAF = "takeLeaf";
    private static final String ACTION_FLY = "fly";

    // Result and error messages
    private static final String SUCCESS = "SUCCESS";
    private static final String FAILURE = "FAILURE";
    private static final String ERROR_BAD_FLY_SYNTAX = "Error Bad fly syntax: ";
    private static final String ERROR_UNKNOWN_ACTION = "Error, Unknown action: ";
    private static final String ERROR_FLY_NEEDS_COORDS = "fly needs target coordinates";

    // Separators and brackets
    private static final String SEP_COMMA = ",";
    private static final String SEP_SPACE = " ";
    private static final char CHAR_LEFT_PAREN = '(';
    private static final char CHAR_RIGHT_PAREN = ')';
    private final Game game;
    private final LadyBug ladyBug;
    private String nodeid;
    private final String action;
    private final Integer targetX;
    private final Integer targetY;
    private boolean ranThisTick = false;

    /**
     * Creates an action node with a simple action token.
     *
     * @param game    game model
     * @param ladyBug target ladybug
     * @param nodeid  node identifier
     * @param action  action token (e.g., "move", "turnLeft")
     */
    public ActionNode(Game game, LadyBug ladyBug, String nodeid, String action) {
        this.game = game;
        this.ladyBug = ladyBug;
        this.nodeid = nodeid;
        this.action = action;
        this.targetX = null;
        this.targetY = null;
    }

    /**
     * Creates an action node with coordinates (used for {@code fly}).
     *
     * @param game    game model
     * @param ladyBug target ladybug
     * @param nodeid  node identifier
     * @param action  action token (e.g., "fly")
     * @param targetX x-coordinate (1-based)
     * @param targetY y-coordinate (1-based)
     */
    public ActionNode(Game game, LadyBug ladyBug, String nodeid, String action, int targetX, int targetY) {
        this.game = game;
        this.ladyBug = ladyBug;
        this.nodeid = nodeid;
        this.action = action;
        this.targetX = targetX;
        this.targetY = targetY;
    }

    /**
     * Factory used by the tree builder; parses tokens like {@code "move"}, {@code "turnLeft"},
     * {@code "fly 3,5"} or {@code "fly (3,5)"}.
     *
     * @param id     node id
     * @param action action token (optionally with coordinates for fly)
     * @param game   game model
     * @param bug    ladybug
     * @return a new {@code ActionNode}
     * @throws InvalidArgumentException if the token is unknown or malformed
     */
    public static ActionNode from(String id, String action, Game game, LadyBug bug) throws InvalidArgumentException {
        String actionToImplement = action.trim();


        if (actionToImplement.startsWith(ACTION_FLY)) {
            String rest = actionToImplement.substring(ACTION_FLY.length()).trim();

            if (rest.startsWith(String.valueOf(CHAR_LEFT_PAREN)) && rest.endsWith(String.valueOf(CHAR_RIGHT_PAREN))) {
                rest = rest.substring(1, rest.length() - 1).trim();
            }
            String[] bugCoordinates = rest.split(SEP_COMMA);
            if (bugCoordinates.length != 2) {
                throw new InvalidArgumentException(ERROR_BAD_FLY_SYNTAX + actionToImplement);
            }
            int xCoordinate = Integer.parseInt(bugCoordinates[0].trim());
            int yCoordinate = Integer.parseInt(bugCoordinates[1].trim());
            return new ActionNode(game, bug, id, ACTION_FLY, xCoordinate, yCoordinate);
        }
        switch (actionToImplement) {
            case ACTION_MOVE:
            case ACTION_TURN_LEFT:
            case ACTION_TURN_RIGHT:
            case ACTION_PLACE_LEAF:
            case ACTION_TAKE_LEAF:
                return new ActionNode(game, bug, id, actionToImplement);
            default:
                throw new InvalidArgumentException(ERROR_UNKNOWN_ACTION + action);
        }
    }

    /**
     * returns Action.
     *
     * @return {@link NodeTypes#action}.
     */
    @Override
    public NodeTypes getNodeType() {
        return NodeTypes.action;
    }

    /**
     * Executes the configured action exactly once per tick and prints the trace line.
     *
     * @return {@link Result#success()} or {@link Result#failure()} depending on the action outcome
     * @throws InvalidArgumentException for invalid parameters (e.g., missing fly coordinates)
     */
    @Override
    public Result tick() throws InvalidArgumentException {
        ranThisTick = false;
        switch (this.action) {
            case ACTION_TURN_LEFT:
                DoAction.turnLeft(game, ladyBug);
                ladyBug.setCurrentHeadId(nodeid);
                System.out.println(ladyBug.getBugId() + SEP_SPACE + nodeid + SEP_SPACE + ACTION_TURN_LEFT + SEP_SPACE + SUCCESS);
                ranThisTick = true;

                return Result.success();
            case ACTION_TURN_RIGHT:
                DoAction.turnRight(game, ladyBug);
                ladyBug.setCurrentHeadId(nodeid);
                System.out.println(ladyBug.getBugId() + SEP_SPACE + nodeid + SEP_SPACE + ACTION_TURN_RIGHT + SEP_SPACE + SUCCESS);
                ranThisTick = true;

                return Result.success();
            case ACTION_PLACE_LEAF:
                Result placeLeaf = Result.resultDecider(DoAction.placeLeafAt(game, ladyBug));
                ladyBug.setCurrentHeadId(nodeid);
                System.out.println(ladyBug.getBugId() + SEP_SPACE
                        + nodeid + SEP_SPACE + ACTION_PLACE_LEAF + SEP_SPACE + placeLeaf.getResult());
                ranThisTick = true;

                return placeLeaf;
            case ACTION_TAKE_LEAF:
                Result takeLeaf = Result.resultDecider(DoAction.takeLeafAt(game, ladyBug));
                ladyBug.setCurrentHeadId(nodeid);
                System.out.println(ladyBug.getBugId() + SEP_SPACE
                        + nodeid + SEP_SPACE + ACTION_TAKE_LEAF + SEP_SPACE + takeLeaf.getResult());
                ranThisTick = true;

                return takeLeaf;
            case ACTION_MOVE:
                Result move = Result.resultDecider(DoAction.moveForwardOrPush(game, ladyBug));
                ladyBug.setCurrentHeadId(nodeid);
                System.out.println(ladyBug.getBugId() + SEP_SPACE + nodeid + SEP_SPACE + ACTION_MOVE + SEP_SPACE + move.getResult());
                ranThisTick = true;

                return move;
            case ACTION_FLY:
                if (targetX == null || targetY == null) {
                    throw new InvalidArgumentException(ERROR_FLY_NEEDS_COORDS);
                }
                Result fly = Result.resultDecider(DoAction.flyToIfEmpty(game, ladyBug, targetX, targetY));
                ladyBug.setCurrentHeadId(nodeid);
                System.out.println(ladyBug.getBugId() + SEP_SPACE + nodeid
                        + SEP_SPACE + ACTION_FLY + SEP_SPACE + targetX + SEP_COMMA + targetY + SEP_SPACE + fly.getResult());
                ranThisTick = true;

                return fly;
            default:
                System.out.println(ladyBug.getBugId() + SEP_SPACE + nodeid + SEP_SPACE + FAILURE);
                ranThisTick = false;

                return Result.failure();
        }
    }

    /**
     * return NodeId of the node.
     *
     * @return node identifier.
     */
    @Override
    public String getNodeID() {
        return nodeid;
    }

    /**
     * Sets the node identifier.
     *
     * @param setId new node id
     */
    @Override
    public void setNodeID(String setId) {
        nodeid = setId;
    }

    /**
     * Resets transient flags so the node appears idle before the next tick.
     */@Override
    public void reset() {
        ranThisTick = false;
    }


    /**
     * Indicates whether this node executed an action during the last tick.
     *
     * @return true if the action ran in this tick
     */
    @Override
    public boolean getActionThisTick() {
        return ranThisTick;
    }

}
