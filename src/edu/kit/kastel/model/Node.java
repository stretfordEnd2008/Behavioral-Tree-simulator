package edu.kit.kastel.model;

/**
 * Represents a node in a tree structure with various behaviors and properties.
 * @author uhqxi
 * @version 1.0
 */
public interface Node {
    /**
     * Returns the type of this node.
     *
     * @return the node type
     */

    NodeTypes getNodeType();

    /**
     * Performs a tick operation on this node.
     *
     * @return the result of the tick operation
     * @throws InvalidArgumentException if an invalid argument is encountered during the tick
     */

    Result tick() throws InvalidArgumentException;

    /**
     * Returns the ID of this node.
     *
     * @return the node ID
     */
    String getNodeID();

    /**
     * Sets the ID of this node.
     *
     * @param id the new ID to set
     */
    void setNodeID(String id);

    /**
     * Resets the state of this node.
     */
    void reset();

    /**
     * Adds a child node to this node.
     *
     * @param child the child node to add
     * @throws UnsupportedOperationException if this node cannot have children
     */
    default void addChild(Node child) {
        throw new UnsupportedOperationException("Leaf nodes cannot have children");
    }

    /**
     * Sets whether this node has a parent.
     *
     * @param hasParent true if the node has a parent, false otherwise
     */
    default void setHasParent(boolean hasParent) {
    }

    /**
     * Returns whether this node has a parent.
     *
     * @return true if the node has a parent, false otherwise
     */
    default boolean hasParent() {
        return false;
    }

    /**
     * Returns whether an action occurred during this tick.
     *
     * @return true if an action occurred this tick, false otherwise
     */
    default boolean getActionThisTick() {
        return false;
    }

    /**
     * Indicates if a new node was added at the end.
     *
     * @return true if a new node was added at the end, false otherwise
     */
    default boolean newNodeAtEnd() {
        return false;
    }

    /**
     * Sets the new node at the end status.
     *
     * @return true if the new node at end status is set, false otherwise
     */
    default boolean setNewNodeAtEnd() {
        return newNodeAtEnd();
    }

    /**
     * Called when a sibling node is inserted after the specified index.
     *
     * @param index the index after which the sibling was inserted
     */
    default void onSiblingInsertedAfter(int index) {
    }

}
