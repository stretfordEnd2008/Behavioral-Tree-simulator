package edu.kit.kastel.view;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


import edu.kit.kastel.model.Game;
import edu.kit.kastel.model.LadyBug;
import edu.kit.kastel.model.Node;

/**
 * Utility class responsible for loading behavior trees from Mermaid diagram files
 * and associating them with LadyBug instances in the game.
 * <p>
 * This class provides methods to load multiple behavior trees from a list of Mermaid files,
 * as well as loading a single behavior tree from a single Mermaid file.
 * The loaded trees are represented as Node structures linked to the corresponding LadyBug.
 *
 * @author uhqxi
 * @version 1.0
 */
public final class TreeLoader {

    private static final String ERROR_MERMAID_FILES_NULL_OR_EMPTY = "Error, mermaidFiles must not be null or empty";
    private static final String ERROR_TOO_MANY_MERMAID_FILES = "Error Number of mermaid files must not exceed number of ladybugs";

    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private TreeLoader() {

    }

    /**
     * Loads behavior trees from a list of Mermaid files and associates each tree with a corresponding LadyBug.
     *
     * @param mermaidFiles a list of paths to Mermaid files representing behavior trees; must not be null or empty
     * @param game         the game instance to which the behavior trees belong
     * @param ladybugs     a list of LadyBug instances to associate with the loaded behavior trees;
     *                     the number of Mermaid files must not exceed the number of LadyBugs
     * @return a map associating each LadyBug with its corresponding root Node of the loaded behavior tree
     * @throws IOException              if an I/O error occurs reading from the Mermaid files
     * @throws IllegalArgumentException if mermaidFiles is null or empty, or if there are more Mermaid files than LadyBugs
     */
    public static Map<LadyBug, Node> loadTrees(List<Path> mermaidFiles, Game game, List<LadyBug> ladybugs) throws IOException {
        if (mermaidFiles == null || mermaidFiles.isEmpty()) {
            throw new IllegalArgumentException(ERROR_MERMAID_FILES_NULL_OR_EMPTY);
        }
        if (mermaidFiles.size() > ladybugs.size()) {
            throw new IllegalArgumentException(ERROR_TOO_MANY_MERMAID_FILES);
        }

        Map<LadyBug, Node> result = new LinkedHashMap<>();
        for (int i = 0; i < mermaidFiles.size(); i++) {
            Path file = mermaidFiles.get(i);
            String mermaid = Files.readString(file, StandardCharsets.UTF_8);
            if (!mermaid.endsWith("\n")) {
                mermaid += "\n";
            }
            System.out.print(mermaid);
            LadyBug bug = ladybugs.get(i);
            Node node = TreeBuilder.intepretMermaidString(mermaid, game, bug);
            result.put(bug, node);


        }
        return result;
    }

}
