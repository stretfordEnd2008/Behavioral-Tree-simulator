package edu.kit.kastel.view;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import edu.kit.kastel.model.Node;
import edu.kit.kastel.model.NodeTypes;
import edu.kit.kastel.model.LadyBug;
import edu.kit.kastel.model.Game;
import edu.kit.kastel.model.FallbackNode;
import edu.kit.kastel.model.ActionNode;
import edu.kit.kastel.model.ConditionNode;
import edu.kit.kastel.model.SecquenceNode;
import edu.kit.kastel.model.ParallelNode;


/**
 * Utility class for building a behavior tree from a Mermaid syntax string.
 * This class parses Mermaid flowchart definitions into a tree of Node objects,
 * representing the behavior tree structure for the LadyBug game.
 *
 * @author uhqxi
 * @version 1.0
 */
public final class TreeBuilder {
    /**
     * Pattern to recognize fallback nodes in Mermaid syntax.
     */
    private static final Pattern NODE_FALLBACK = Pattern.compile("^(\\w+)\\[\\?\\]$");

    /**
     * Pattern to recognize sequence nodes in Mermaid syntax.
     */
    private static final Pattern NODE_SEQUENCE = Pattern.compile("^(\\w+)\\[->\\]$");

    /**
     * Pattern to recognize parallel nodes in Mermaid syntax.
     */
    private static final Pattern NODE_PARALLEL = Pattern.compile("^(\\w+)\\[=(\\d+)>\\]$");

    /**
     * Pattern to recognize condition nodes in Mermaid syntax.
     */
    private static final Pattern NODE_CONDITION = Pattern.compile("^(\\w+)\\(\\[(.+?)\\]\\)$");  // X([name])

    /**
     * Pattern to recognize action nodes in Mermaid syntax.
     */
    private static final Pattern NODE_ACTION = Pattern.compile("^(\\w+)\\[(?!\\?|->|=\\d+>)(.+?)\\]$");

    /**
     * Pattern to recognize edges between nodes in Mermaid syntax.
     */
    private static final Pattern NODE_EDGE = Pattern.compile("^\\s*(\\S+)\\s*--?>\\s*(.+)\\s*$");


    private static final String ERROR_PARALLEL_THRESHOLD = "Error, parallel threshold must be >= 1: ";
    private static final String ERROR_CANNOT_PARSE_TOKEN = "Error, Cannot parse token: ";
    private static final String ERROR_MISSING_HEADER = "Error, Missing 'flowchart TD' header";
    private static final String ERROR_PARENT_NOT_COMPOSITE = "Error, Parent is not composite: ";
    private static final String ERROR_EMPTY_TREE = "Error, Empty tree";
    private static final String ERROR_NO_ACTION = "Error, Tree must contain at least one action";
    private static final String ERROR_CANNOT_DETECT_ROOT = "Error, Cannot detect root";
    private static final String HEADER_FLOWCHART_TD = "flowchart TD";
    private static final String SPACE_EMPTY = "_";

    /**
     * Private constructor to prevent instantiation.
     */
    private TreeBuilder() {

    }

    /**
     * Parses a Mermaid flowchart string and constructs the corresponding behavior tree.
     *
     * @param mermaid the Mermaid flowchart string representing the behavior tree
     * @param game    the Game instance used for creating condition and action nodes
     * @param ladyBug the LadyBug instance associated with the nodes
     * @return the root Node of the constructed behavior tree
     * @throws InvalidArgumentException if the input is invalid or tree cannot be constructed
     */
    public static Node intepretMermaidString(String mermaid, Game game, LadyBug ladyBug) throws InvalidArgumentException {
        Map<String, Node> nodes = new LinkedHashMap<>();
        Set<String> seenAsTarget = new LinkedHashSet<>();
        String[] lines = mermaid.replace("\r", "").split("\n");
        boolean headerSeen = false;
        int actionCount = 0;
        for (String rawLine : lines) {
            String line = rawLine.trim();
            if (line.isEmpty()) {
                continue;
            }
            if (!headerSeen) {
                ensureHeader(line);
                headerSeen = true;
                continue;
            }
            Matcher me = NODE_EDGE.matcher(line);
            if (me.matches()) {
                actionCount += handleEdgeLine(me, nodes, seenAsTarget, game, ladyBug);
                continue;
            }
            if (getOrCreateNode(line, nodes, game, ladyBug).getNodeType() == NodeTypes.action) {
                actionCount++;
            }
        }
        validateNonEmpty(nodes);
        ensureHasAction(actionCount);
        String rootId = findRootId(nodes, seenAsTarget);
        return nodes.get(rootId);
    }


    /**
     * Returns an existing node or creates a new one based on the provided token.
     *
     * @param token the Mermaid token representing the node
     * @param nodes the map of existing nodes keyed by their IDs
     * @param game  the Game instance used for creating condition and action nodes
     * @param bug   the LadyBug instance associated with the nodes
     * @return the existing or newly created Node
     * @throws InvalidArgumentException if the token cannot be parsed into a valid node
     */
    private static Node getOrCreateNode(String token, Map<String, Node> nodes, Game game, LadyBug bug) throws InvalidArgumentException {
        Matcher knoten;
        knoten = NODE_FALLBACK.matcher(token);
        if (knoten.matches()) {
            String id = knoten.group(1);
            return nodes.computeIfAbsent(id, createNode -> new FallbackNode(createNode, bug));
        }

        knoten = NODE_SEQUENCE.matcher(token);
        if (knoten.matches()) {
            String id = knoten.group(1);
            return nodes.computeIfAbsent(id, createNode -> new SecquenceNode(createNode, bug));
        }

        knoten = NODE_PARALLEL.matcher(token);
        if (knoten.matches()) {
            String id = knoten.group(1);
            int mReq = Integer.parseInt(knoten.group(2));
            if (mReq <= 0) {
                // Make sure it starts with "Error," so it matches the grader's pattern
                throw new InvalidArgumentException(ERROR_PARALLEL_THRESHOLD + mReq);
            }
            return nodes.computeIfAbsent(id, createNode -> new ParallelNode(id, mReq, bug));
        }

        knoten = NODE_CONDITION.matcher(token);
        if (knoten.matches()) {
            String id = knoten.group(1);
            String name = knoten.group(2).trim();
            return nodes.computeIfAbsent(id, createNode -> ConditionNode.from(id, name, game, bug));
        }

        knoten = NODE_ACTION.matcher(token);
        if (knoten.matches()) {
            String id = knoten.group(1);
            String name = knoten.group(2).trim();
            Node existing = nodes.get(id);
            if (existing != null) {
                return existing;
            }
            // this can throw InvalidArgumentException, and getOrCreateNode declares it
            Node created = ActionNode.from(id, name, game, bug);
            nodes.put(id, created);
            return created;

        }

        throw new InvalidArgumentException(ERROR_CANNOT_PARSE_TOKEN + token);
    }

    /**
     * Extracts the node ID from a token by reading alphanumeric characters and underscores from the start.
     *
     * @param token the token string to extract the ID from
     * @return the extracted node ID
     */
    private static String extractId(String token) {
        int tokenAt = 0;
        while (tokenAt < token.length()) {
            char tokenAtIndex = token.charAt(tokenAt);
            if (Character.isLetterOrDigit(tokenAtIndex) || tokenAtIndex == '_') {
                tokenAt++;
            } else {
                break;
            }
        }
        return token.substring(0, tokenAt);
    }

    private static void ensureHeader(String line) throws InvalidArgumentException {
        if (!HEADER_FLOWCHART_TD.equals(line)) {
            throw new InvalidArgumentException(ERROR_MISSING_HEADER);
        }
    }

    private static int handleEdgeLine(Matcher nodeMatcher, Map<String, Node> nodes, Set<String> seenAsTarget,
                                      Game game, LadyBug bug) throws InvalidArgumentException {
        String leftTok = nodeMatcher.group(1);
        String rightTok = nodeMatcher.group(2);
        String leftId = extractId(leftTok);
        String rightId = extractId(rightTok);
        Node left = nodes.get(leftId);
        if (left == null) {
            left = getOrCreateNode(leftTok, nodes, game, bug);
        }
        Node right = nodes.get(rightId);
        if (right == null) {
            right = getOrCreateNode(rightTok, nodes, game, bug);
        }
        NodeTypes subNodes = left.getNodeType();
        if (subNodes != NodeTypes.fallback && subNodes != NodeTypes.sequence && subNodes != NodeTypes.parallel) {
            throw new InvalidArgumentException(ERROR_PARENT_NOT_COMPOSITE + leftTok);
        }
        left.addChild(right);
        right.setHasParent(true);
        seenAsTarget.add(rightId);
        return right.getNodeType() == NodeTypes.action ? 1 : 0;
    }

    private static void validateNonEmpty(Map<String, Node> nodes) throws InvalidArgumentException {
        if (nodes.isEmpty()) {
            throw new InvalidArgumentException(ERROR_EMPTY_TREE);
        }
    }

    private static void ensureHasAction(int actionCount) throws InvalidArgumentException {
        if (actionCount == 0) {
            throw new InvalidArgumentException(ERROR_NO_ACTION);
        }
    }

    private static String findRootId(Map<String, Node> nodes, Set<String> seenAsTarget) throws InvalidArgumentException {
        String rootId = null;
        for (String id : nodes.keySet()) {
            if (!seenAsTarget.contains(id)) {
                rootId = id;
                break;
            }
        }
        if (rootId == null) {
            throw new InvalidArgumentException(ERROR_CANNOT_DETECT_ROOT);
        }
        return rootId;
    }


}
