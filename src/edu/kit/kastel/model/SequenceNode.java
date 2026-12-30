package edu.kit.kastel.model;

import java.util.ArrayList;

/**
 * Represents a sequence node that executes child nodes in order.
 * @author uhqxi
 * @version 1.0
 */

public class SequenceNode implements Node {

    private static final String SEQUENCE_ENTRY = "sequence ENTRY";
    private static final String SEQUENCE_SUCCESS = "sequence SUCCESS";
    private static final String SEQUENCE_FAILURE = "sequence FAILURE";
    private static final int INDEX_RESET = 0;
    private static final int INDEX_INCREMENT = 1;
    /**
     * List of child nodes.
     */
    public ArrayList<Node> children;
    /**
     * Identifier for this node.
     */
    String nodeId;
    /**
     * Associated LadyBug instance.
     */
    LadyBug ladyBug;
    /**
     * Flag indicating if entry message has been printed.
     */
    boolean entryPrinted = false;
    /**
     * Current index of child being processed.
     */
    int currentIndex = INDEX_RESET;
    private boolean hasParent = false;
    private boolean actionSucceededThisTick = false;
    private ResultTypes pendingResult = null;
    private boolean jumpedAChild = false;



    /**
     * Constructs a sequence node with the given ID and LadyBug.
     *
     * @param id      id of the Node
     * @param ladyBug is the ladybug whose sequence node is getting processed
     */
    public SequenceNode(String id, LadyBug ladyBug) {
        this.nodeId = id;
        this.children = new ArrayList<>();
        this.ladyBug = ladyBug;
    }

    /**
     * Ticks the sequence node, processing children in order.
     *
     * @return result of the child when ticked
     * @throws InvalidArgumentException returns error if hild cannot be ticked
     */@Override
    public Result tick() throws InvalidArgumentException {
        actionSucceededThisTick = false;
        if (!entryPrinted) {
            System.out.println(ladyBug.getBugId() + " " + nodeId + " " + SEQUENCE_ENTRY);
            entryPrinted = true;
        }
        if (currentIndex >= children.size()) {
            System.out.println(ladyBug.getBugId() + " " + nodeId + " " + SEQUENCE_SUCCESS);
            currentIndex = INDEX_RESET;
            return Result.success();
        }
        while (currentIndex < children.size()) {
            Node child = children.get(currentIndex);
            Result result = child.tick();
            actionSucceededThisTick = child.getActionThisTick();

            if (result.getResult() == ResultTypes.FAILURE) {
                currentIndex = INDEX_RESET;       // reset for next time
                if (actionSucceededThisTick) {
                    ladyBug.getFlushQueue().enqueue(new FlushEvent(ladyBug, this, ResultTypes.FAILURE));
                } else {
                    System.out.println(ladyBug.getBugId() + " " + nodeId + " " + SEQUENCE_FAILURE);
                }
                return Result.failure();               // child's FAILURE already printed
            }
            // Child SUCCESS
            if (result.getResult() != ResultTypes.RUNNING) {
                currentIndex += INDEX_INCREMENT;
            }
            if (actionSucceededThisTick) {
                if (currentIndex >= children.size()) {
                    pendingResult = ResultTypes.SUCCESS;

                    ladyBug.getFlushQueue().enqueue(new FlushEvent(ladyBug, this, ResultTypes.SUCCESS));
                    currentIndex = INDEX_RESET; // prepare for clean re-entry
                    return Result.success();
                }
                ladyBug.setCurrentHeadId(children.get(currentIndex).getNodeID());
                return Result.running();
            }
        }
        if (currentIndex >= children.size() && actionSucceededThisTick) {
            pendingResult = ResultTypes.SUCCESS;
            ladyBug.getFlushQueue().enqueue(new FlushEvent(ladyBug, this, pendingResult));
            currentIndex = INDEX_RESET;
            return Result.success();
        }
        if (currentIndex >= children.size() && !actionSucceededThisTick) {
            System.out.println(ladyBug.getBugId() + " " + nodeId + " " + SEQUENCE_SUCCESS);
            currentIndex = INDEX_RESET;
            return Result.success();
        }
        return Result.success();
    }

    /**
     * Returns whether an action succeeded in this tick.
     */
    @Override
    public boolean getActionThisTick() {
        return actionSucceededThisTick;
    }


    /**
     * Adds a child node to this sequence.
     *
     * @param child The child node to add.
     */@Override
    public void addChild(Node child) {
        children.add(child);
    }

    /**
     * Returns the node ID.
     */
    @Override
    public String getNodeID() {
        return nodeId;
    }

    /**
     * Returns the node type.
     */
    @Override
    public NodeTypes getNodeType() {
        return NodeTypes.sequence;
    }

    /**
     * Sets the node ID.
     *
     * @param id New ID to set.
     */
    @Override
    public void setNodeID(String id) {
        nodeId = id;
    }

    /**
     * Resets the node state and its children.
     */
    @Override
    public void reset() {
        entryPrinted = false;
        currentIndex = INDEX_RESET;
        actionSucceededThisTick = false;
        for (Node thisNode : children) {
            thisNode.reset();
        }
    }

    /**
     * Sets whether this node has a parent.
     *
     * @param parentStatus true if it has a parent, false otherwise.
     */@Override
    public void setHasParent(boolean parentStatus) {
        this.hasParent = parentStatus;
    }

    /**
     * Returns whether this node has a parent.
     *
     * @return if the node has a parent
     */@Override
    public boolean hasParent() {
        return hasParent;
    }


    /**
     * checks if new node is at index+1.
     *
     * @param index index after whoch sibling is going to be added
     */
    @Override
    public void onSiblingInsertedAfter(int index) {
        boolean newNodeAtEnd = ladyBug.consumeNewNodeAtEnd();
        if (newNodeAtEnd) { // new node is at index+1; we want to execute it on the next tick
            this.currentIndex = index + INDEX_INCREMENT;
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
     * @param index the jumpIndex of the child to resume execution from; values less than 0
     *              are clamped to 0, values greater than the number of children
     *              are clamped to the last child.
     */
    public void jumpToChildIndex(int index) {
        int childIndex = index;
        if (childIndex < INDEX_RESET) {
            childIndex = INDEX_RESET;
        }
        if (childIndex > children.size()) {
            childIndex = children.size();
        }
        this.currentIndex = childIndex;
        this.entryPrinted = true;
        jumpedAChild = true;

    }
}

