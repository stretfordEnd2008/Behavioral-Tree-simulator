package edu.kit.kastel.model;

import java.util.ArrayList;

/**
 * Represents a fallback node in the behavior tree.
 * <p>
 * A fallback node ticks its children in order until one succeeds, returning success.
 * If all children fail, it returns failure. It also manages tick resumption, sticky success,
 * and flush events for actions.
 *
 * @author uhqxi
 * @version 1.0
 */
public class FallbackNode implements Node {
    private static final String SPACE = " ";
    private static final String TOKEN_FALLBACK = "fallback";
    private static final String MSG_ENTRY_SUFFIX = SPACE + TOKEN_FALLBACK + SPACE + "ENTRY";
    private static final String MSG_SUCCESS_SUFFIX = SPACE + TOKEN_FALLBACK + SPACE + "SUCCESS";
    private static final String MSG_FAILURE_SUFFIX = SPACE + TOKEN_FALLBACK + SPACE + "FAILURE";
    private static final int NO_STICKY_INDEX = -1;
    private static final int RESET_INDEX = 0;
    private static final int INCREMENT_ONE = 1;
    /**
     * list of children of fallback node.
     */
    public ArrayList<Node> children;
    /**
     * returns if we have to reenter the node after restart.
     */
    public boolean restartFromLeftOnReentry = false;


    /**
     * id of the node.
     */
    String nodeId;
    /**
     * lady with which node is associated.
     */
    LadyBug ladyBug;


    /**
     * inde from where we should continiue parsing the children of fallback.
     */
    int resumeIdx = RESET_INDEX;
    /**
     * variable saves entry status in the node
     */
    boolean entryPrinted = false;
    private boolean actionHappenedThisTick = false;
    private boolean hasParent = false;
    private Node lastTickedChild = null;
    private int noOfFailures = 0;
    private boolean jumpedAChild = false;
    private int lastTried = RESET_INDEX;
    private int stickySuccessIdx = NO_STICKY_INDEX;
    /**
     * Constructs a new FallbackNode with the specified node ID and LadyBug reference.
     *
     * @param id      the unique identifier for this node
     * @param ladyBug the LadyBug instance associated with this node
     */
    public FallbackNode(String id, LadyBug ladyBug) {
        this.nodeId = id;
        this.children = new ArrayList<>();
        this.ladyBug = ladyBug;
    }

    /**
     * Ticks the fallback node, attempting to execute its children in order until one succeeds.
     * Handles sticky success, resumption, and flush events.
     *
     * @return the result of ticking this node (success or failure)
     * @throws InvalidArgumentException if a child node throws this exception during its tick
     */
    @Override
    public Result tick() throws InvalidArgumentException {
        applyReentryRule();
        printEntryIfNeeded();

        lastTickedChild = null;

        if (hasStickyChild()) {
            Result result = tickChild(stickySuccessIdx);
            Result out = handleOutcomeAfterTick(result, stickySuccessIdx,  true,  lastTried);
            if (out != null) {
                return out;
            }
        } else {
            stickySuccessIdx = NO_STICKY_INDEX;
        }

        int childrenListLength = children.size();
        int start = (childrenListLength == RESET_INDEX) ? RESET_INDEX : clampResume(resumeIdx, childrenListLength);
        int lastTriedLocal = start;

        for (int i = start; i < children.size(); i++) {
            lastTriedLocal = i;
            Result result = tickChild(i);
            resumeIdx = i + INCREMENT_ONE;
            Result out = handleOutcomeAfterTick(result, i,  false, lastTriedLocal);
            if (out != null) {
                return out;
            }
        }

        if (noOfFailures >= children.size()) {
            return flushOrPrintFailureAndFail();
        }

        return Result.failure();
    }

    private void applyReentryRule() {
        if (!restartFromLeftOnReentry) {
            return;
        }
        resumeIdx = RESET_INDEX;
        restartFromLeftOnReentry = false;
    }

    private void printEntryIfNeeded() {
        if (entryPrinted) {
            return;
        }
        System.out.println(ladyBug.getBugId() + SPACE + nodeId + MSG_ENTRY_SUFFIX);
        entryPrinted = true;
    }

    private boolean hasStickyChild() {
        return stickySuccessIdx >= RESET_INDEX && stickySuccessIdx < children.size();
    }

    private Result tickChild(int idx) throws InvalidArgumentException {
        lastTickedChild = children.get(idx);
        Result result = lastTickedChild.tick();
        actionHappenedThisTick = lastTickedChild.getActionThisTick();
        return result;
    }

    private Result handleOutcomeAfterTick(Result result, int childIdx, boolean isSticky, int lastTriedLocal) {
        if (jumpedAChild) {
            jumpedAChild = false;
            return Result.failure();
        }
        if (result.getResult() == ResultTypes.FAILURE) {
            noOfFailures++;
            if (actionHappenedThisTick) {
                int next = isSticky ? (childIdx + INCREMENT_ONE) : (lastTriedLocal + INCREMENT_ONE);
                resumeIdx = clampToLastTried(next);
                restartFromLeftOnReentry = false;
                return Result.running();
            }
            return null;
        }

        if (result.getResult() == ResultTypes.SUCCESS) {
            if (actionHappenedThisTick) {
                enqueueFlush(ResultTypes.SUCCESS);
                resumeIdx = isSticky ? childIdx : clampToLastTried(lastTriedLocal);
                restartFromLeftOnReentry = false;
            } else {
                System.out.println(ladyBug.getBugId() + SPACE + nodeId + MSG_SUCCESS_SUFFIX);
                restartFromLeftOnReentry = true;
            }
            stickySuccessIdx = childIdx;
            return Result.success();
        }

        if (result.getResult() == ResultTypes.RUNNING) {
            if (actionHappenedThisTick) {
                resumeIdx = clampToLastTried(lastTriedLocal);
                restartFromLeftOnReentry = false;
                return Result.running();
            }
            return null; // non-action RUNNING → keep scanning
        }

        return null;
    }

    private int clampResume(int resume, int number) {
        int last = Math.max(number - INCREMENT_ONE, RESET_INDEX);
        if (resume < RESET_INDEX) {
            return RESET_INDEX;
        }
        if (resume > last) {
            return last;
        }
        return resume;
    }

    private int clampToLastTried(int lastTriedLocal) {
        int last = Math.max(children.size() - INCREMENT_ONE, RESET_INDEX);
        if (lastTriedLocal < RESET_INDEX) {
            return RESET_INDEX;
        }
        if (lastTriedLocal > last) {
            return last;
        }
        return lastTriedLocal;
    }

    private void enqueueFlush(ResultTypes rt) {
        ladyBug.getFlushQueue().enqueue(new FlushEvent(ladyBug, this, rt));
    }

    private Result flushOrPrintFailureAndFail() {
        if (actionHappenedThisTick) {
            enqueueFlush(ResultTypes.FAILURE);
        } else {
            System.out.println(ladyBug.getBugId() + SPACE + nodeId + MSG_FAILURE_SUFFIX);
        }
        return Result.failure();
    }


    /**
     * Returns whether an action occurred during this tick.
     *
     * @return true if an action occurred in this tick, false otherwise
     */
    @Override
    public boolean getActionThisTick() {
        return actionHappenedThisTick;
    }

    /**
     * Adds a child node to this fallback node.
     *
     * @param child the child node to add
     */
    @Override
    public void addChild(Node child) {
        children.add(child);
    }

    /**
     * Returns the unique node ID of this node.
     *
     * @return the node ID string
     */
    @Override
    public String getNodeID() {
        return nodeId;
    }

    /**
     * Returns the type of this node.
     *
     * @return the node type (fallback)
     */
    @Override
    public NodeTypes getNodeType() {
        return NodeTypes.fallback;
    }

    /**
     * Sets the node ID for this node.
     *
     * @param id the new node ID
     */
    @Override
    public void setNodeID(String id) {
        nodeId = id;
    }

    /**
     * Resets the fallback node and all its children to their initial state.
     */
    @Override
    public void reset() {
        entryPrinted = false;
        stickySuccessIdx = NO_STICKY_INDEX;
        lastTickedChild = null;
        restartFromLeftOnReentry = true;

        for (Node currentNode : children) {
            currentNode.reset();
        }
    }


    /**
     * Sets the parent status for this node.
     *
     * @param parentStatus true if this node has a parent, false otherwise
     */
    @Override
    public void setHasParent(boolean parentStatus) {
        this.hasParent = parentStatus;
    }

    /**
     * Returns whether this node has a parent.
     *
     * @return true if this node has a parent, false otherwise
     */
    @Override
    public boolean hasParent() {
        return hasParent;
    }

    /**
     * Handles the event when a sibling node is inserted after the specified index.
     * Updates the resume index and entry state accordingly.
     *
     * @param index the index after which a sibling was inserted
     */
    @Override
    public void onSiblingInsertedAfter(int index) {
        this.resumeIdx = index + INCREMENT_ONE;
        if (resumeIdx >= INCREMENT_ONE) {
            entryPrinted = false;
        } else {
            this.entryPrinted = true;
        }
    }

    /**
     * Adjusts the internal execution pointer of this composite node so that
     * the next tick starts at the specified child jumpIndex.
     * <p>
     * This method is used by the {@code jump to} command to "fast-forward"
     * a composite node directly to one of its children. Depending on the type
     * of composite, children skipped before {@code jumpIndex} are treated as if they
     * had already returned a fixed result:
     *
     * @param jumpIndex the jumpIndex of the child to resume execution from; values less than 0
     *                  are clamped to 0, values greater than the number of children
     *                  are clamped to the last child.
     */
    public void jumpToChildIndex(int jumpIndex) {
        int childIndex = jumpIndex;
        if (childIndex < RESET_INDEX) {
            childIndex = RESET_INDEX;
        }
        if (childIndex > children.size()) {
            childIndex = children.size();
        }
        this.stickySuccessIdx = NO_STICKY_INDEX;
        this.resumeIdx = childIndex;
        this.restartFromLeftOnReentry = false;
        this.entryPrinted = true;
        jumpedAChild = true;
    }


}
