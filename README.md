# 🐞 Behavioral Tree Simulator

A Java SE 21 command-line simulator that controls ladybugs (Kara) on a 2D grid using Behavior Trees defined in **Mermaid flowchart syntax**. 

## ✨ Features

* **Behavior Tree Engine:** Supports hierarchical behavior modeling with:
  * **Fallback Nodes (`[?]`)** — Executes children left-to-right until one returns `SUCCESS`.
  * **Sequence Nodes (`[->]`)** — Executes children left-to-right until one returns `FAILURE`.
  * **Parallel Nodes (`[=M>]`)** — Evaluates all children and succeeds if at least $M$ children return `SUCCESS`.
  * **Condition Nodes (`([condition])`)** — Leaf nodes evaluating the ladybug's environment (`leafFront`, `treeFront`, `mushroomFront`, `atEdge`, `existsPath`).
  * **Action Nodes (`[action]`)** — Leaf nodes triggering actions (`move`, `turnLeft`, `turnRight`, `placeLeaf`, `takeLeaf`, `fly`).
* **Interactive CLI:** Load custom boards and behavior trees, inspect ladybug positions, modify trees dynamically at runtime (`add sibling`, `jump to`, `reset tree`), and step through execution tick-by-tick (`next action`).
* **Mermaid-Compatible Syntax:** Behavior trees are defined using standard `flowchart TD` syntax, making them easy to visualize with tools like Mermaid Live.
* **Clean Architecture:** Organized into a clear Model-View separation (`edu.kit.kastel.model` and `edu.kit.kastel.view`) following KIT Checkstyle standards.

## 📂 Project Structure

```text
behavioral-tree-simulator/
├── pom.xml                                        # Maven build configuration
├── qodana.yaml                                    # Static analysis configuration
├── src/
│   └── edu/kit/kastel/
│       ├── model/                                 # Core simulation & tree logic
│       │   ├── Game.java
│       │   ├── GameState.java
│       │   ├── GamePawns.java
│       │   ├── LadyBug.java
│       │   ├── Direction.java
│       │   ├── Node.java & NodeTypes.java
│       │   ├── FallbackNode.java
│       │   ├── SequenceNode.java
│       │   ├── ParallelNode.java
│       │   ├── ConditionNode.java
│       │   ├── ActionNode.java
│       │   ├── Result.java & ResultTypes.java
│       │   ├── FlushEvent.java & FlushQueue.java
│       │   └── actionsandconditions/              # Leaf node implementations
│       │       ├── AtEdge.java
│       │       ├── LeafFront.java
│       │       ├── MushroomFront.java
│       │       ├── TreeFront.java
│       │       ├── ExistsPathToCondition.java
│       │       ├── ExistsPathBetweenCells.java
│       │       └── DoAction.java
│       └── view/                                  # CLI, parsing & rendering
│           ├── Main.java                          # Application entry point
│           ├── UserInterface.java
│           ├── CommandLineInterpreter.java
│           ├── CommandFactory.java
│           ├── BoardLoader.java & BoardRenderer.java
│           ├── TreeLoader.java & TreeBuilder.java
│           └── Command*.java                      # Individual CLI commands
└── README.md
```

## 🚀 Getting Started

### Prerequisites

* **Java SE 21** (JDK 21)
* *(Optional)* **Apache Maven** if building via `pom.xml`

### Build & Run

1. **Clone the repository:**
   ```bash
   git clone https://github.com/himansneha14/behavioral-tree-simulator.git
   cd behavioral-tree-simulator
   ```

2. **Compile with `javac`:**
   ```bash
   javac -d out $(find src -name "*.java")
   ```

3. **Run the simulator:**
   ```bash
   java -cp out edu.kit.kastel.view.Main
   ```

## 💻 Supported CLI Commands

| Command | Description |
| :--- | :--- |
| `load board <path>` | Loads, validates, and prints a 2D board file. |
| `load trees <path...>` | Loads one or more Mermaid behavior tree files for the ladybugs on the board. |
| `list ladybugs` | Lists the IDs of all active ladybugs. |
| `print position <ladybug>` | Prints the current `(X, Y)` coordinates of the specified ladybug. |
| `head <ladybug>` | Prints the ID of the current active node in the ladybug's tree. |
| `reset tree <ladybug>` | Resets the ladybug's active node back to the tree root. |
| `jump to <ladybug> <id>` | Manually moves execution focus to a specific node ID. |
| `add sibling <ladybug> <id> <node>` | Dynamically inserts a new sibling node to the right of `<id>`. |
| `next action` | Executes the next action for each ladybug in order and renders the updated board. |
| `quit` | Exits the simulator. |

## 🗺️ Board Symbols

* `#` — Tree (obstacle)
* `*` — Leaf (collectible / placeable)
* `o` — Mushroom (pushable)
* `.` — Empty cell
* `^`, `>`, `v`, `<` — Ladybug facing up, right, down, or left

## 📝 Notes

* **Cleanup Tip:** The repository currently tracks compiled output folders (`out/`, `target/`) and IDE files (`.idea/`). Adding these to a `.gitignore` file will keep the repository clean and lightweight.