// This file lives in the folder (package) called dsa.
package dsa;

// Borrow the ready-made ArrayDeque from Java so we can use it here.
import java.util.ArrayDeque;
// Borrow the ready-made Deque from Java so we can use it here.
import java.util.Deque;
// Borrow the ready-made LinkedHashMap from Java so we can use it here.
import java.util.LinkedHashMap;
// Borrow the ready-made LinkedHashSet from Java so we can use it here.
import java.util.LinkedHashSet;
// Borrow the ready-made List from Java so we can use it here.
import java.util.List;
// Borrow the ready-made Map from Java so we can use it here.
import java.util.Map;
// Borrow the ready-made Objects from Java so we can use it here.
import java.util.Objects;
// Borrow the ready-made Queue from Java so we can use it here.
import java.util.Queue;
// Borrow the ready-made Set from Java so we can use it here.
import java.util.Set;

// A graph: dots (vertices) joined by lines (edges); <E> means dots can be any type.
public class Graph<E> {
    // Are the lines one-way (directed)? "final" means it never changes.
    private final boolean directed;
    // For each dot, the set (no repeats) of dots it links to; this map is kept in the order added.
    private final Map<E, Set<E>> adjacency = new LinkedHashMap<>();
    // How many edges there are.
    private int edgeCount;

    // Constructor (builds the graph) with no choice given.
    public Graph() {
        // Default to two-way lines.
        this(false);
    // End of the method Graph.
    }

    // Constructor where you choose one-way or two-way.
    public Graph(boolean directed) {
        // Remember the choice.
        this.directed = directed;
    // End of the method Graph.
    }

    // Ask whether lines are one-way.
    public boolean isDirected() {
        // Return the answer.
        return directed;
    // End of the method isDirected.
    }

    // How many dots?
    public int vertexCount() {
        // The number of entries in the map.
        return adjacency.size();
    // End of the method vertexCount.
    }

    // How many lines?
    public int edgeCount() {
        // Return the count.
        return edgeCount;
    // End of the method edgeCount.
    }

    // Add a dot.
    public boolean addVertex(E vertex) {
        // Null (nothing) is not allowed.
        Objects.requireNonNull(vertex, "Vertex cannot be null");
        // Is the dot already there?
        if (adjacency.containsKey(vertex)) {
            // Then nothing is added.
            return false;
        // End of the if block.
        }
        // Add it with an empty set of neighbours.
        adjacency.put(vertex, new LinkedHashSet<>());
        // Say it was added.
        return true;
    // End of the method addVertex.
    }

    // Remove a dot and all its lines.
    public boolean removeVertex(E vertex) {
        // Take the dot out of the map and keep its neighbour set.
        Set<E> outgoing = adjacency.remove(vertex);
        // Was the dot not there?
        if (outgoing == null) {
            // Say nothing was removed.
            return false;
        // End of the if block.
        }
        // Subtract the lines that started at this dot.
        edgeCount -= outgoing.size();
        // Look at every other dot's neighbours (a loop repeats steps).
        for (Set<E> neighbors : adjacency.values()) {
            // If it pointed to the removed dot, and lines are one-way...
            if (neighbors.remove(vertex) && directed) {
                // ...that was a separate line, so count it off too.
                edgeCount--;
            // End of the if block.
            }
        // End of the loop.
        }
        // Say it was removed.
        return true;
    // End of the method removeVertex.
    }

    // Draw a line from one dot to another.
    public boolean addEdge(E from, E to) {
        // The start must not be null.
        Objects.requireNonNull(from, "Vertex cannot be null");
        // The end must not be null.
        Objects.requireNonNull(to, "Vertex cannot be null");
        // Make sure the start dot exists.
        addVertex(from);
        // Make sure the end dot exists.
        addVertex(to);
        // Record the link; false if it was already there.
        boolean added = adjacency.get(from).add(to);
        // Was it new?
        if (added) {
            // For two-way lines (and not a loop to itself)...
            if (!directed && !from.equals(to)) {
                // ...record the link backwards too.
                adjacency.get(to).add(from);
            // End of the if block.
            }
            // Count the new line.
            edgeCount++;
        // End of the if block.
        }
        // Say whether it was added.
        return added;
    // End of the method addEdge.
    }

    // Erase a line.
    public boolean removeEdge(E from, E to) {
        // Get the start dot's neighbours.
        Set<E> neighbors = adjacency.get(from);
        // If the dot is unknown or the line does not exist...
        if (neighbors == null || !neighbors.remove(to)) {
            // ...say nothing was removed.
            return false;
        // End of the if block.
        }
        // For two-way lines that are not self-loops...
        if (!directed && !from.equals(to)) {
            // ...erase the backward link too.
            adjacency.get(to).remove(from);
        // End of the if block.
        }
        // One line fewer.
        edgeCount--;
        // Say it was removed.
        return true;
    // End of the method removeEdge.
    }

    // Is this dot in the graph?
    public boolean hasVertex(E vertex) {
        // Check the map.
        return adjacency.containsKey(vertex);
    // End of the method hasVertex.
    }

    // Is there a line from one dot to another?
    public boolean hasEdge(E from, E to) {
        // Get the start dot's neighbours.
        Set<E> neighbors = adjacency.get(from);
        // True if the dot exists and links to the target.
        return neighbors != null && neighbors.contains(to);
    // End of the method hasEdge.
    }

    // List all the dots.
    public List<E> vertices() {
        // Return a copy of them as a list.
        return new java.util.ArrayList<>(adjacency.keySet());
    // End of the method vertices.
    }

    // List the neighbours of a dot.
    public List<E> neighbors(E vertex) {
        // Look them up.
        Set<E> neighbors = adjacency.get(vertex);
        // Unknown dot?
        if (neighbors == null) {
            // Stop with an error.
            throw new IllegalArgumentException("Unknown vertex: " + vertex);
        // End of the if block.
        }
        // Return a copy as a list.
        return new java.util.ArrayList<>(neighbors);
    // End of the method neighbors.
    }

    // Visit dots level by level from a start dot (breadth-first).
    public List<E> breadthFirstTraversal(E start) {
        // The start dot must exist.
        requireVertex(start);
        // The list of dots in the order visited.
        List<E> order = new ArrayList<>();
        // Dots already seen, so none is done twice.
        Set<E> visited = new LinkedHashSet<>();
        // A queue (first in, first out line) of dots to visit.
        Queue<E> queue = new ArrayDeque<>();
        // Mark the start as seen.
        visited.add(start);
        // Put it in line.
        queue.add(start);
        // While dots are waiting...
        while (!queue.isEmpty()) {
            // ...take the next one.
            E current = queue.remove();
            // Record it.
            order.add(current);
            // Look at each of its neighbours.
            for (E neighbor : adjacency.get(current)) {
                // Is this neighbour new? (add returns true only then)
                if (visited.add(neighbor)) {
                    // Line it up.
                    queue.add(neighbor);
                // End of the if block.
                }
            // End of the loop.
            }
        // End of the loop.
        }
        // Return the visit order.
        return order;
    // End of the method breadthFirstTraversal.
    }

    // Go as deep as possible along one path before trying others (depth-first).
    public List<E> depthFirstTraversal(E start) {
        // The start dot must exist.
        requireVertex(start);
        // The visit order.
        List<E> order = new ArrayList<>();
        // Dots already visited.
        Set<E> visited = new LinkedHashSet<>();
        // A stack (last in, first out pile) of dots to visit.
        Deque<E> stack = new ArrayDeque<>();
        // Put the start on the pile.
        stack.push(start);
        // While the pile has dots...
        while (!stack.isEmpty()) {
            // ...take the top one.
            E current = stack.pop();
            // Visit it only if new.
            if (visited.add(current)) {
                // Record it.
                order.add(current);
                // Copy its neighbours into a list.
                List<E> neighbors = new java.util.ArrayList<>(adjacency.get(current));
                // Go through them backwards, so the first ends up on top.
                for (int i = neighbors.size() - 1; i >= 0; i--) {
                    // Not visited yet?
                    if (!visited.contains(neighbors.get(i))) {
                        // Put it on the pile.
                        stack.push(neighbors.get(i));
                    // End of the if block.
                    }
                // End of the loop.
                }
            // End of the if block.
            }
        // End of the loop.
        }
        // Return the visit order.
        return order;
    // End of the method depthFirstTraversal.
    }

    // Can we get from one dot to another?
    public boolean hasPath(E from, E to) {
        // The start must exist.
        requireVertex(from);
        // The goal must exist.
        requireVertex(to);
        // Already at the goal?
        if (from.equals(to)) {
            // Then yes.
            return true;
        // End of the if block.
        }
        // Dots already seen.
        Set<E> visited = new LinkedHashSet<>();
        // A line of dots to explore.
        Queue<E> queue = new ArrayDeque<>();
        // Mark the start as seen.
        visited.add(from);
        // Put it in line.
        queue.add(from);
        // While dots are waiting...
        while (!queue.isEmpty()) {
            // Look at each neighbour of the next dot.
            for (E neighbor : adjacency.get(queue.remove())) {
                // Is it the goal?
                if (neighbor.equals(to)) {
                    // Yes, there is a path.
                    return true;
                // End of the if block.
                }
                // Is it new?
                if (visited.add(neighbor)) {
                    // Line it up.
                    queue.add(neighbor);
                // End of the if block.
                }
            // End of the loop.
            }
        // End of the loop.
        }
        // No path was found.
        return false;
    // End of the method hasPath.
    }

    // Empty the graph.
    public void clear() {
        // Forget all dots and links.
        adjacency.clear();
        // No lines left.
        edgeCount = 0;
    // End of the method clear.
    }

    // Helper: complain if a dot is missing.
    private void requireVertex(E vertex) {
        // Is it missing?
        if (!adjacency.containsKey(vertex)) {
            // Stop with an error.
            throw new IllegalArgumentException("Unknown vertex: " + vertex);
        // End of the if block.
        }
    // End of the method requireVertex.
    }
// End of the class Graph.
}
