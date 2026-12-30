package edu.kit.kastel.model;

import java.util.ArrayList;

/**
 * Parallel composite node (round-robin).
 *
 * @author uhqxi
 * @version 1.0
 */
public class ParallelNode implements Node {

    private static final String SPACE = " ";
    private static final String WORD_PARALLEL = "parallel";
    private static final String WORD_ENTRY = "ENTRY";
    private static final String WORD_SUCCESS = "SUCCESS";
    private static final String WORD_FAILURE = "FAILURE";

    private static final int ZERO = 0; // prefer readable names over bare literals
    private static final int ONE = 1;
    /**
     * list of children of paralllel Node.
     */
    public ArrayList<Node> children = new ArrayList<>();
    String id;
    /**
     * returns no of successes recquired so that parallel node is true.
     */
    int noOfSuccesses;
    private boolean entryPrinted = false;
    private int successes = 0;
    private int nextIndex = 0;
    private ResultTypes pendingResult = ResultTypes.FAILURE;
    private LadyBug bug;
    private boolean hasParent = false;
    private boolean justPrintedSuccessAtRoot = false;
    private boolean successThisCycle = false;
    private boolean deferRootFlushOnce = false;
    private boolean deferParentFlushOnce = false;
    private boolean childDidActionThisTick = false;
    private boolean parallelActionThisTrick = false;
    private boolean jumpedAChild = false;

    /**
     * constructs a parallle node.
     *
     * @param id            node id @param noOfSuccesses required successes @param bug ladybug
     * @param noOfSuccesses no of children needed to succed
     * @param bug           which bug does the node belong to
     */
    public ParallelNode(String id, int noOfSuccesses, LadyBug bug) {
        this.id = id;
        this.noOfSuccesses = noOfSuccesses;
        this.bug = bug;
    }


    /**
     * Ticks one child in a round-robin fashion and aggregates the number of successful child executions.
     * Returns {@code Result.success()} if the required number of child nodes have succeeded,
     * otherwise returns {@code Result.failure()}.
     *
     * @return the result of ticking this parallel node, indicating success or failure.
     * @throws InvalidArgumentException if a child node encounters an invalid argument during its tick.
     */
    @Override
    public Result tick() throws InvalidArgumentException {
        if (!entryPrinted) {
            System.out.println(bug.getBugId() + SPACE + id + SPACE + WORD_PARALLEL + SPACE + WORD_ENTRY);
            entryPrinted = true;
        }
        if (children.isEmpty()) {
            System.out.println(bug.getBugId() + SPACE + id + SPACE + WORD_PARALLEL + SPACE + WORD_FAILURE);
            return Result.failure();
        }
        int lastIdx = children.size() - ONE;
        boolean wrappedThisTick = (nextIndex == lastIdx);
        Node child = children.get(nextIndex);
        Result result = child.tick();
        childDidActionThisTick = child.getActionThisTick();
        if (jumpedAChild) {
            jumpedAChild = false;
            return Result.failure();
        }
        if (result.getResult() == ResultTypes.SUCCESS) {
            successes++;
            successThisCycle = true;
        }
        if (childDidActionThisTick) {
            parallelActionThisTrick = true;
            boolean isLeafAction = (child.getNodeType() == NodeTypes.action);
            boolean childReturnedSuccess = (result.getResult() == ResultTypes.SUCCESS || result.getResult() == ResultTypes.RUNNING);
            boolean revisitSameChild = childReturnedSuccess && !isLeafAction;
            if (!revisitSameChild) {
                nextIndex = (nextIndex + ONE) % children.size();
            }
            if (successes >= noOfSuccesses && wrappedThisTick && result.getResult() != ResultTypes.RUNNING) {
                bug.getFlushQueue().enqueue(new FlushEvent(bug, this, ResultTypes.SUCCESS));
                return Result.success();
            }
            return Result.running();
        }
        if (wrappedThisTick) {
            if (successes >= noOfSuccesses) {
                if (hasParent) {
                    System.out.println(bug.getBugId() + SPACE + id + SPACE + WORD_PARALLEL + SPACE + WORD_SUCCESS);
                    successes = ZERO;
                    return Result.success();
                } else {
                    System.out.println(bug.getBugId() + SPACE + id + SPACE + WORD_PARALLEL + SPACE + WORD_SUCCESS);
                    successes = ZERO;
                    successThisCycle = false;
                    return Result.success();
                }
            } else {
                System.out.println(bug.getBugId() + SPACE + id + SPACE + WORD_PARALLEL + SPACE + WORD_FAILURE);
                successes = ZERO;
                successThisCycle = false;
                return Result.failure();
            }
        }
        if (result.getResult() != ResultTypes.RUNNING) {
            nextIndex = (nextIndex + ONE) % children.size();
        }
        return Result.running();
    }

    /**
     * Adds a child.
     *
     * @param child adds chid to parallle Node
     */
    @Override
    public void addChild(Node child) {
        children.add(child);
    }

    /**
     * returns Identity of the Parallel node.
     *
     * @return node id
     */
    @Override
    public String getNodeID() {
        return id;
    }

    /**
     * returns Parallel.
     *
     * @return parallel
     */
    @Override
    public NodeTypes getNodeType() {
        return NodeTypes.parallel;
    }

    /**
     * Sets node id.
     */
    @Override
    public void setNodeID(String id) {
        this.id = id;
    }

    /**
     * Resets internal state and children.
     */
    @Override
    public void reset() {
        entryPrinted = false;
        pendingResult = ResultTypes.FAILURE;
        successes = ZERO;
        nextIndex = ZERO;
        successThisCycle = false;
        deferRootFlushOnce = false;
        deferParentFlushOnce = false;
        childDidActionThisTick = false;
        for (Node currentNode : children) {
            currentNode.reset();
        }
    }

    /**
     * Sets parent flag.
     *
     * @param parentStatus sets status to the parent node
     */
    @Override
    public void setHasParent(boolean parentStatus) {
        this.hasParent = parentStatus;
    }

    /**
     * returns if parallel node has a parent.
     *
     * @return true if has parent
     */@Override
    public boolean hasParent() {
        return hasParent;
    }

    /**
     * returns if a child acted in its tick.
     *
     * @return true if a child acted this tick
     */
    @Override
    public boolean getActionThisTick() {
        return childDidActionThisTick;
    }


    /**
     * checks if new node is at index+1.
     *
     * @param index index after whoch sibling is going to be added
     */
    @Override
    public void onSiblingInsertedAfter(int index) {

        boolean newNodeAtEnd = bug.consumeNewNodeAtEnd();
        if (newNodeAtEnd) { // new node is at index+1; we want to execute it on the next tick
            this.nextIndex = index + ONE;
        }
    }

    /**
     * Adjusts the internal execution pointer of this composite node so that
     * the next tick starts at the specified child index.
     * <p>
     * This method is used by the {@code jump to} command to "fast-forward"
     * a composite node directly to one of its children. Depending on the type
     * of composite, children skipped before {@code index} are treated as if they
     * had already returned a fixed result:
     *
     * @param index the index of the child to resume execution from; values less than 0
     *              are clamped to 0, values greater than the number of children
     *              are clamped to the last child.
     */
    public void jumpToChildIndex(int index) {
        int childIndex = index;
        if (children.isEmpty()) {
            this.nextIndex = ZERO;
            return;
        }
        if (childIndex < ZERO) {
            childIndex = ZERO;
        }
        if (childIndex >= children.size()) {
            childIndex = children.size() - ONE;
        }
        this.nextIndex = childIndex;
        this.successThisCycle = false;
        this.childDidActionThisTick = false;
        this.entryPrinted = true;
        jumpedAChild = true;
    }
}
