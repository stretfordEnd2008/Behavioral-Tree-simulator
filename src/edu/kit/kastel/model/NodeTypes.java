package edu.kit.kastel.model;

/**
 * Node types for behavior trees.
 * @author uhqxi
 * @version 1.0
 * */
public enum NodeTypes {
    /** Fallback node. */
    fallback,
    /** Sequence node. */
    sequence,
    /** Parallel node. */
    parallel,
    /** Condition node. */
    condition,
    /** Action node. */
    action;
}

