package edu.kit.kastel.model;

/**
 * Represents an event that occurs when a flush action is performed in the view.
 * This event contains information about the {@link LadyBug} involved, the {@link Node} affected,
 * and the result of the flush operation.
 * @author uhqxi
 * @version 1.0
 */
public class FlushEvent {

    /**
     * The {@link LadyBug} involved in the flush event.
     */
    public final LadyBug bug;
    /**
     * The {@link Node} affected by the flush event.
     */
    public final Node node;
    /**
     * The result of the flush operation.
     */
    public final ResultTypes result;

    /**
     * Constructs a new {@code FlushEvent} with the specified ladybug, node, and result type.
     *
     * @param bug    the {@link LadyBug} involved in the event
     * @param node   the {@link Node} affected by the event
     * @param result the result of the flush operation
     */
    public FlushEvent(LadyBug bug, Node node, ResultTypes result) {
        this.bug = bug;
        this.node = node;
        this.result = result;
    }
}


