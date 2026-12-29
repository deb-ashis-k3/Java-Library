## Getting Started

Welcome to the VS Code Java world. Here is a guideline to help you get started to write Java code in Visual Studio Code.

## Folder Structure

The workspace contains two folders by default, where:

- `src`: the folder to maintain sources
- `lib`: the folder to maintain dependencies

Meanwhile, the compiled output files will be generated in the `bin` folder by default.

> If you want to customize the folder structure, open `.vscode/settings.json` and update the related settings there.

## Data Structures and Algorithms

The `java/src/dsa` package contains generic implementations of data structures. The first collection phase adds:

- `ArrayList`: resizable-array storage, indexed operations, capacity controls, cloning, and array conversion.
- `LinkedList`: doubly linked list with indexed operations, list iterators, deque/queue/stack operations, and a live reversed view.
- `Vector`: synchronized resizable-array operations, legacy enumeration and element methods, and configurable capacity growth.
- `Stack`: synchronized LIFO operations and one-based search.
- `CopyOnWriteArrayList`: copy-on-write mutation, atomic absent-element operations, and snapshot iterators.

The set phase adds:

- `HashSet`: hash-bucket storage, duplicate detection, resizing, and fail-fast iteration.
- `LinkedHashSet`: hash lookup with insertion-ordered iteration.
- `TreeSet`: AVL-tree ordering, navigable operations, and backed range/descending views.
- `EnumSet`: enum-ordinal bit-vector storage with range, complement, and copy factories.
- `CopyOnWriteArraySet`: duplicate-free set operations backed by snapshot iteration.
- `ConcurrentSkipListSet`: sorted skip-list storage with synchronized operations and navigable views.

The map phase adds:

- `HashMap`, `LinkedHashMap` (insertion or access order), `IdentityHashMap`, `WeakHashMap` and `EnumMap`.
- `TreeMap`: balanced-tree ordering with navigable, backed views.
- `Hashtable`: synchronized hash table.
- `ConcurrentHashMap`: segment locking and weakly consistent iterators.
- `ConcurrentSkipListMap`: sorted skip list with lock-free reads and a single write lock.

The queue phase adds:

- `ArrayDeque` and `PriorityQueue`.
- `ArrayBlockingQueue`, `LinkedBlockingQueue`, `LinkedBlockingDeque`, `PriorityBlockingQueue`, `DelayQueue`, `SynchronousQueue` and `LinkedTransferQueue`: blocking, timed and interruptible operations.
- `ConcurrentLinkedQueue` (lock-free) and `ConcurrentLinkedDeque` (lock-based).

The utility phase adds `BitSet`, `StringBuilder`, `StringBuffer`, `Arrays` and `Collections`. They cover the commonly used operations, not the whole JDK API (for example, there are no parallel array methods or checked/sorted collection wrappers).

Inside package `dsa`, an unimported name such as `StringBuilder` or `HashMap` refers to the `dsa` class, not the JDK one.

These are educational implementations in `dsa`, not replacements for the JDK classes. The interfaces and common collection operations are supported, but JDK-specific serialization compatibility and internal performance characteristics are not promised. In particular, `ConcurrentSkipListSet` uses synchronized operations and snapshot iterators rather than the JDK implementation's lock-free/weakly-consistent approach.

The package also contains:

- `DynamicArray`: a compact resizable array with indexed access/update, insertion/removal, search, iteration, and conversion to an array.
- `SinglyLinkedList` and `DoublyLinkedList`: linked lists with front/back and indexed access, insertion/removal by index or value, search, iteration, and clearing.
- `DsaHashMap`: key/value insertion, lookup/removal, key/value checks, key/value snapshots, and clearing. Null keys and values are supported.
- `BinarySearchTree`: insertion/removal, lookup, min/max, height, clearing, and in-order, pre-order, post-order, and level-order traversals. Duplicate and null values are not accepted.
- `Graph`: directed or undirected edges, vertex/edge management, neighbors, BFS/DFS traversals, and path search. Adding an edge creates missing vertices.

For example:

```java
import dsa.ArrayList;
import dsa.Graph;

ArrayList<Integer> numbers = new ArrayList<>();
numbers.add(10);
numbers.add(20);

Graph<String> graph = new Graph<>(); // Undirected by default
graph.addEdge("A", "B");
System.out.println(graph.breadthFirstTraversal("A"));
```

Compile the package from the `java` directory with `javac -d bin src/dsa/*.java`.

## Dependency Management

The `JAVA PROJECTS` view allows you to manage your dependencies. More details can be found [here](https://github.com/microsoft/vscode-java-dependency#manage-dependencies).
