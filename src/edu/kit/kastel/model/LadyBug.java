package edu.kit.kastel.model;

/**
 * Represents a ladybug on the game board with position, direction, ID, and state flags.
 * Each ladybug has coordinates, a facing direction, a unique bug ID, and can be linked
 * with a behavior tree. It also manages a flush queue for tick results and tracks if new
 * nodes were appended at the end of its behavior.
 *
 * @author uhqxi
 * @version 1.0
 */
public class LadyBug {
    // Constants
    private static final int UNASSIGNED_BUG_ID = 0;
    private static final int MIN_VALID_BUG_ID = 0;
    private static final int DEFAULT_COORDINATE = 0;

    private static final String ERROR_INVALID_BUG_ID = "Error bugId must be >= 0";
    /**
     * returns the current head node hwne a action has been executed.
     */
    public String currentHeadId;
    private int xCoordinate; // 1-based
    private int yCoordinate; // 1-based
    private Direction direction;
    private int bugId;
    private boolean allowImmediateRootReentry = true;
    private FlushQueue flushQueue = new FlushQueue();
    private boolean newNodeAtEnd = false;
    private int initialYCoordinate = DEFAULT_COORDINATE;
    private int initialXCoordinate = DEFAULT_COORDINATE;
    private Direction initialDirection = null;

    /**
     * Constructs a LadyBug with specified position and direction.
     *
     * @param bugXCoordinate         the bugXCoordinate-coordinate (1-based)
     * @param bugYCoordinate         the bugYCoordinate-coordinate (1-based)
     * @param direction the initial direction
     * @throws InvalidArgumentException returns error if anything wrong in ladybug
     */
    public LadyBug(int bugXCoordinate, int bugYCoordinate, Direction direction) throws InvalidArgumentException {
        this(UNASSIGNED_BUG_ID, bugXCoordinate, bugYCoordinate, direction);
    }


    /**
     * Constructs a LadyBug with the specified ID, position, and direction.
     *
     * @param bugId       the bug's ID (must be >= 0)
     * @param xCoordinate the x-coordinate (1-based)
     * @param yCoordinate the y-coordinate (1-based)
     * @param direction   the initial direction
     * @throws InvalidArgumentException returns if bug cannot be added
     */
    public LadyBug(int bugId, int xCoordinate, int yCoordinate, Direction direction) throws InvalidArgumentException {
        if (bugId < MIN_VALID_BUG_ID) {
            throw new InvalidArgumentException(ERROR_INVALID_BUG_ID);
        }
        this.xCoordinate = xCoordinate;
        this.yCoordinate = yCoordinate;
        this.direction = direction;
        this.bugId = bugId;
        this.initialXCoordinate = xCoordinate;
        this.initialYCoordinate = yCoordinate;
        this.initialDirection = direction;
    }

    /**
     * Gets the current x-coordinate.
     *
     * @return the x-coordinate (1-based)
     */
    public int getXCoordinate() {
        return xCoordinate;
    }

    /**
     * Gets the bug's ID.
     *
     * @return the bug ID
     */
    public int getBugId() {
        return bugId;
    }


    /**
     * Gets the current y-coordinate.
     *
     * @return the y-coordinate (1-based)
     */
    public int getYCoordinate() {
        return yCoordinate;
    }

    /**
     * Sets the x-coordinate.
     *
     * @param newXCoordinate the new x-coordinate (1-based)
     */
    public void setXCoordinate(int newXCoordinate) {
        xCoordinate = newXCoordinate;
    }

    /**
     * Sets the y-coordinate.
     *
     * @param newYCoordinate the new y-coordinate (1-based)
     */
    public void setYCoordinate(int newYCoordinate) {
        yCoordinate = newYCoordinate;
    }

    /**
     * Gets the current direction.
     *
     * @return the current direction
     */
    public Direction getDirection() {
        return direction;
    }

    /**
     * Sets the current direction.
     *
     * @param newDirection the new direction
     */
    public void setDirection(Direction newDirection) {
        this.direction = newDirection;
    }
    // allow one auto-restart ever

    /**
     * Checks if immediate root reentry is allowed.
     *
     * @return true if allowed, false otherwise
     */
    public boolean isAllowImmediateRootReentry() {
        return allowImmediateRootReentry;
    }

    /**
     * Sets whether immediate root reentry is allowed.
     *
     * @param allow true to allow, false otherwise
     */
    public void setAllowImmediateRootReentry(boolean allow) {
        this.allowImmediateRootReentry = allow;
    }

    /**
     * Gets the flush queue.
     *
     * @return the flush queue
     */
    public FlushQueue getFlushQueue() {
        return flushQueue;
    }

    /**
     * Gets the current head ID.
     *
     * @return the current head ID
     */
    public String getCurrentHeadId() {
        return currentHeadId;
    }

    /**
     * Sets the current head ID.
     *
     * @param returnedHeadId the new head ID
     */
    public void setCurrentHeadId(String returnedHeadId) {
        currentHeadId = returnedHeadId;
    }

    /**
     * Marks that a new node has been added at the end.
     * Sets the internal flag indicating a new node is present at the end.
     */
    public void markNewNodeAtEnd() {
        this.newNodeAtEnd = true;
    }

    /**
     * Consumes the new node at end flag and resets it.
     *
     * @return true if a new node was present at the end, false otherwise
     */
    public boolean consumeNewNodeAtEnd() {
        boolean returnNodeAtEnd = newNodeAtEnd;
        newNodeAtEnd = false;
        return returnNodeAtEnd;
    }

    /**
     * resets the position of the lady back to position it had when board was iniatialized for the first time.
     */
    public void resetBug() {
        setYCoordinate(initialYCoordinate);
        setXCoordinate(initialXCoordinate);
        setDirection(initialDirection);
    }

}
