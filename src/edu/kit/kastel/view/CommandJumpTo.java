package edu.kit.kastel.view;


import edu.kit.kastel.model.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Collections;

/**
 * Command to jump to a specified node for a given ladybug in the game.
 *
 * @author uhqxi
 * @version 1.0
 */
public final class CommandJumpTo implements Command {
    // --- Constants to avoid magic strings/numbers ---
    private static final String ERROR_NO_BOARD = "Error, no board loaded";
    private static final String ERROR_NO_BEHAVIOR = "Error, no behavior loaded for ladybug ";
    private static final String ERROR_NODE_NOT_FOUND = "Error, node ";
    private static final String ERROR_NODE_SUFFIX = " not found";
    private static final String ERROR_LADYBUG_NOT_FOUND = "Error, LadyBug ";
    private static final String ERROR_LADYBUG_SUFFIX = " not found";

    private static final int INDEX_NOT_FOUND = -1;
    private final Game game;
    private final int ladybugId;
    private final String targetNodeId;

    /**
     * Creates a new command to jump to a node.
     *
     * @param game         the game instance
     * @param ladybugId    the ID of the ladybug
     * @param targetNodeId the ID of the target node
     */
    public CommandJumpTo(Game game, int ladybugId, String targetNodeId) {
        this.game = game;
        this.ladybugId = ladybugId;
        this.targetNodeId = targetNodeId;
    }

    /**
     * Executes the jump to the specified node.
     */
    @Override
    public void run() {
        if (game.getLadyBugsList() == null || game.getLadyBugsList().isEmpty()) {
            System.out.println(ERROR_NO_BOARD);
            return;
        }
        LadyBug bug = game.getLadyBugById(ladybugId);
        if (bug == null) {
            System.out.println(ERROR_LADYBUG_NOT_FOUND + ladybugId + ERROR_LADYBUG_SUFFIX);
            return;
        }
        Node root = game.behaviorOf(bug);
        if (root == null) {
            System.out.println(ERROR_NO_BEHAVIOR + ladybugId);
            return;
        }
        Map<String, Node> index = new LinkedHashMap<>();
        Map<Node, Node> parent = new HashMap<>();
        buildIndex(root, null, index, parent);

        Node target = index.get(targetNodeId);
        if (target == null) {
            System.out.println(ERROR_NODE_NOT_FOUND + targetNodeId + ERROR_NODE_SUFFIX);
            return;
        }
        List<Node> path = new ArrayList<>();
        for (Node curent = target; curent != null; curent = parent.get(curent)) {
            path.add(curent);
        }
        Collections.reverse(path);

        resetAll(root);
        for (int i = 0; i < path.size() - 1; i++) {
            Node ancestor = path.get(i);
            Node child = path.get(i + 1);
            int idx = childIndexOf(ancestor, child);

            if (ancestor instanceof SequenceNode seq) {
                // Vorherige Kinder gelten als SUCCESS → starte bei idx
                seq.jumpToChildIndex(idx);
            } else if (ancestor instanceof FallbackNode fb) {
                // Vorherige Kinder gelten als FAILURE → resume bei idx
                fb.jumpToChildIndex(idx);
            } else if (ancestor instanceof ParallelNode par) {
                // Übersprungene Kinder = FAILURE → successes nicht erhöhen; nächster Slot = idx
                par.jumpToChildIndex(idx);
            } else {
                // Blatt als „Eltern“ gibt es nicht, aber defensiv:
                // nichts zu tun
            }
        }
        bug.setCurrentHeadId(target.getNodeID());
    }

    private static void buildIndex(Node nodeBefore, Node nodeAfter,
                                   Map<String, Node> idx,
                                   Map<Node, Node> parent) {
        if (idx.putIfAbsent(nodeBefore.getNodeID(), nodeBefore) != null) {
            return;
        }
        if (nodeAfter != null) {
            parent.put(nodeBefore, nodeAfter);
        }
        if (nodeBefore instanceof SequenceNode secquenceNode) {
            for (Node currentNode : secquenceNode.children) {
                buildIndex(currentNode, nodeBefore, idx, parent);
            }
        } else if (nodeBefore instanceof FallbackNode fallbackNode) {
            for (Node currentNode : fallbackNode.children) {
                buildIndex(currentNode, nodeBefore, idx, parent);
            }
        } else if (nodeBefore instanceof ParallelNode parallelNode) {
            for (Node currentNode : parallelNode.children) {
                buildIndex(currentNode, nodeBefore, idx, parent);
            }
        }
    }

    private static void resetAll(Node node) {
        node.reset();
        if (node instanceof SequenceNode secquenceNode) {
            for (Node currentNode : secquenceNode.children) {
                resetAll(currentNode);
            }
        } else if (node instanceof FallbackNode fallbackNode) {
            for (Node current : fallbackNode.children) {
                resetAll(current);
            }
        } else if (node instanceof ParallelNode parallelNode) {
            for (Node currentNode : parallelNode.children) {
                resetAll(currentNode);
            }
        }
    }

    private static int childIndexOf(Node parent, Node child) {
        if (parent instanceof SequenceNode secquenceNode) {
            for (int i = 0; i < secquenceNode.children.size(); i++) {
                if (secquenceNode.children.get(i) == child) {
                    return i;
                }
            }
        } else if (parent instanceof FallbackNode fallbackNode) {
            for (int i = 0; i < fallbackNode.children.size(); i++) {
                if (fallbackNode.children.get(i) == child) {
                    return i;
                }
            }
        } else if (parent instanceof ParallelNode parallelNode) {
            for (int i = 0; i < parallelNode.children.size(); i++) {
                if (parallelNode.children.get(i) == child) {
                    return i;
                }
            }
        }
        return INDEX_NOT_FOUND;
    }

}

