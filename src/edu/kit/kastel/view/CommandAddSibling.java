package edu.kit.kastel.view;


import edu.kit.kastel.model.FallbackNode;
import edu.kit.kastel.model.Game;
import edu.kit.kastel.model.SequenceNode;
import edu.kit.kastel.model.ParallelNode;
import edu.kit.kastel.model.LadyBug;
import edu.kit.kastel.model.Node;
import edu.kit.kastel.model.NodeTypes;
import edu.kit.kastel.model.ActionNode;
import edu.kit.kastel.model.ConditionNode;
import edu.kit.kastel.model.InvalidArgumentException;
import edu.kit.kastel.model.FlushQueue;
import edu.kit.kastel.model.FlushEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


/**
 * Command to add a sibling node to a node in the behavior tree.
 *
 * @author uhqxi
 * @version 1.0
 */
public final class CommandAddSibling implements Command {
    private static final String ERR_LADYBUG_NOT_FOUND_FMT = "Error, LadyBug %d not found";
    private static final String ERR_NO_BEHAVIOR_FMT = "Error, No behavior loaded for LadyBug %d";
    private static final String ERR_NODE_NOT_FOUND_FMT = "Error, Could not find node '%s' in behavior tree";
    private static final String ERR_COULD_NOT_BUILD_FMT = "Error, could not build node from definition: '%s' (%s)";
    private static final String ERR_NODE_ID_EXISTS_FMT = "Error, node id '%s' already exists";
    private static final String ERR_EMPTY_NODE_DEF = "Error, empty node definition";
    private static final String ERR_UNSUPPORTED_NODE_LITERAL_FMT = "Error, Unsupported node literal: %s";
    private static final String ROUND_OPEN = "(";
    private static final String ROUND_CLOSE = ")";
    private static final String SQUARE_OPEN = "[";
    private static final String SQUARE_CLOSE = "]";
    private static final String COMMA = ",";
    private static final String REGEX_SEQ = "^\\s*([A-Za-z0-9_]+)\\s*\\[->]\\s*$";
    private static final String REGEX_PAR = "^\\s*([A-Za-z0-9_]+)\\s*\\[=\\s*([0-9]+)\\s*>]\\s*$";
    private static final String REGEX_COND = "^\\s*([A-Za-z0-9_]+)\\s*\\(\\s*\\[?\\s*(.+?)\\s*\\]?\\s*\\)\\s*$";
    private static final String REGEX_ACT = "^\\s*([A-Za-z0-9_]+)\\s*\\[\\s*(.+?)\\s*]\\s*$";

    private static final Pattern PATTERN_SEQUENCE = Pattern.compile(REGEX_SEQ);
    private static final Pattern PATTERN_PARALLEL = Pattern.compile(REGEX_PAR);
    private static final Pattern PATTERN_CONDITION = Pattern.compile(REGEX_COND);
    private static final Pattern PATTERN_ACTION = Pattern.compile(REGEX_ACT);

    private final Game game;
    private final int ladybugId;
    private final String siblingOfNodeId;
    private final String nodeDefinition; // the new node spec (e.g., "action moveForward")

    /**
     * Constructs the command to add a sibling node.
     *
     * @param game            the game instance
     * @param ladybugId       the ID of the ladybug
     * @param siblingOfNodeId the node ID to add a sibling for
     * @param nodeDefinition  the definition of the new node
     */
    public CommandAddSibling(Game game, int ladybugId, String siblingOfNodeId, String nodeDefinition) {
        this.game = game;
        this.ladybugId = ladybugId;
        this.siblingOfNodeId = siblingOfNodeId;
        this.nodeDefinition = nodeDefinition;
    }

    /**
     * Executes the command to add a sibling node.
     */
    @Override
    public void run() {
        LadyBug bug = game.getLadyBugById(ladybugId);
        if (bug == null) {
            System.out.println(String.format(ERR_LADYBUG_NOT_FOUND_FMT, ladybugId));
            return;
        }

        Node root = game.behaviorOf(bug);
        if (root == null) {
            System.out.println(String.format(ERR_NO_BEHAVIOR_FMT, ladybugId));
            return;
        }

        ParentHit hit = findParent(root, siblingOfNodeId);
        if (hit == null) {
            System.out.println(String.format(ERR_NODE_NOT_FOUND_FMT, siblingOfNodeId));
            return;
        }
        Node newNode;
        try {
            newNode = buildSingleNode(nodeDefinition, game, bug);
        } catch (InvalidArgumentException ex) {
            System.out.println(String.format(ERR_COULD_NOT_BUILD_FMT, nodeDefinition, ex.getMessage()));
            return;
        }

        if (findNodeById(root, newNode.getNodeID()) != null) {
            System.out.println(String.format(ERR_NODE_ID_EXISTS_FMT, newNode.getNodeID()));
            return;
        }
        boolean atEnd = (hit.index == hit.list.size() - 1);
        int insertAt = hit.index + 1;
        hit.list.add(insertAt, newNode);
        boolean nodePurged = purgePendingFlushForParent(bug.getFlushQueue(), hit.parent);
        if (atEnd && nodePurged) {
            bug.markNewNodeAtEnd();
        }
        hit.parent.onSiblingInsertedAfter(hit.index);
        newNode.setHasParent(true);
    }

    private final class ParentHit {
        Node parent;
        List<Node> list;
        int index;
    }

    private ParentHit findParent(Node root, String targetId) {
        List<Node> kids = childrenOf(root);
        if (kids == null) {
            return null;
        }
        for (int i = 0; i < kids.size(); i++) {
            Node child = kids.get(i);
            if (targetId.equals(child.getNodeID())) {
                ParentHit hit = new ParentHit();
                hit.parent = root;
                hit.list = kids;
                hit.index = i;
                return hit;
            }
            ParentHit deeper = findParent(child, targetId);
            if (deeper != null) {
                return deeper;
            }
        }
        return null;
    }

    private List<Node> childrenOf(Node node) {

        switch (node.getNodeType()) {
            case fallback:
                return ((FallbackNode) node).children;
            case sequence:
                return ((SecquenceNode) node).children;
            case parallel:
                return ((ParallelNode) node).children;
            default:
                return null;
        }

    }

    private Node buildSingleNode(String spec, Game game, LadyBug bug) throws InvalidArgumentException {
        if (spec == null || spec.trim().isEmpty()) {
            throw new InvalidArgumentException(ERR_EMPTY_NODE_DEF);
        }
        String literal = spec.trim();


        Matcher matchSeq = PATTERN_SEQUENCE.matcher(literal);


        Matcher matchParallel = PATTERN_PARALLEL.matcher(literal);


        Matcher matchCondition = PATTERN_CONDITION.matcher(literal);

        Matcher matchAction = PATTERN_ACTION.matcher(literal);
        if (matchSeq.matches()) {
            String id = matchSeq.group(1);
            return new SecquenceNode(id, bug);
        }
        if (matchParallel.matches()) {
            String id = matchParallel.group(1);
            int num = Integer.parseInt(matchParallel.group(2));
            return new ParallelNode(id, num, bug);
        }
        if (matchCondition.matches()) {
            String id = matchCondition.group(1);
            String expr = matchCondition.group(2).trim();
            return ConditionNode.from(id, expr, game, bug);
        }
        if (matchAction.matches()) {
            String id = matchAction.group(1);
            String inner = matchAction.group(2).trim();
            return ActionNode.from(id, inner, game, bug);
        }

        throw new InvalidArgumentException(String.format(ERR_UNSUPPORTED_NODE_LITERAL_FMT, literal));


    }

    private Node findNodeById(Node node, String id) {
        if (id.equals(node.getNodeID())) {
            return node;
        }
        List<Node> kids = childrenOf(node);
        if (kids == null) {
            return null;
        }
        for (Node cNode : kids) {
            Node hit = findNodeById(cNode, id);
            if (hit != null) {
                return hit;
            }
        }
        return null;
    }


    private boolean purgePendingFlushForParent(FlushQueue queue, Node parent) {
        boolean found = false;
        boolean foundSequence = false;
        List<FlushEvent> temp = new ArrayList<>();
        while (!queue.isEmpty()) {
            FlushEvent event = queue.poll();
            if (event.node == parent) {
                if (parent.getNodeType() == NodeTypes.sequence || parent.getNodeType() == NodeTypes.parallel) {
                    foundSequence = true;
                }
                found = true;
            }
            temp.add(event);
        }
        if (found) {
            return foundSequence;
        }
        for (FlushEvent iniatial : temp) {
            queue.enqueue(iniatial);
        }
        return foundSequence;
    }

}
