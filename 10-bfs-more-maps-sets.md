# Rudimentary BFS on a Graph Using Maps and Sets (10/23)

Let's try an initial search for name2 starting from name1 in a graph of friends, printing the distance away.

Precondition: every name (including `name1`) is a key in `friends`. Otherwise `friends.get` returns `null` and `addAll(null)` throws a NullPointerException.

```java
public static void showMatches(Map<String, Set<String>> friends, String name1, String name2) {
    Set<String> currentGroup = new TreeSet<>();
    currentGroup.addAll(friends.get(name1));
    int distance = 1;
    System.out.println("Starting with " + name1);
    while (!currentGroup.contains(name2)) {
        distance++;
        // update the next level of the search
        Set<String> nextGroup = new TreeSet<>();
        for (String friend : currentGroup) {
            nextGroup.addAll(friends.get(friend));
        }
        currentGroup = nextGroup;
        System.out.println("    " + distance + " away: " + currentGroup);
    }
    System.out.println("Found at a distance of " + distance);
}
```

This is a partly fixed version (original had bad initialization):
```java
public static void showMatches(Map<String, Set<String>> friends, String name1, String name2) {
    Set<String> currentGroup = new TreeSet<>();
    currentGroup.add(name1); // fixed
    int distance = 0; // fixed
    System.out.println("Starting with " + name1);
    while (!currentGroup.contains(name2)) {
        distance++;
        // update the next level of the search
        Set<String> nextGroup = new TreeSet<>();
        for (String friend : currentGroup) {
            nextGroup.addAll(friends.get(friend));
        }
        currentGroup = nextGroup;
        System.out.println("    " + distance + " away: " + currentGroup);
    }
    System.out.println("Found at a distance of " + distance);
}
```

But now we want to get rid of the double counting behavior for nodes n away (e.g., the starting node is both 0 and 2 nodes away from itself):
```java
public static void showMatches(Map<String, Set<String>> friends, String name1, String name2) {
    Set<String> currentGroup = new TreeSet<>();
    Set<String> alreadySeen = new TreeSet<>(); // keep track of nodes already visited
    currentGroup.add(name1);
    int distance = 0;
    System.out.println("Starting with " + name1);
    while (!currentGroup.contains(name2) && !currentGroup.isEmpty()) { // avoid infinite loop with second condition
        distance++;
        // update the next level of the search
        alreadySeen.addAll(currentGroup);
        Set<String> nextGroup = new TreeSet<>();
        for (String friend : currentGroup) {
            nextGroup.addAll(friends.get(friend));
        }
        currentGroup = nextGroup;
        currentGroup.removeAll(alreadySeen); // remove nodes already visited
        System.out.println("    " + distance + " away: " + currentGroup);
    }
    if (currentGroup.isEmpty()) {
        System.out.println("Not found");
    } else {
        System.out.println("Found at a distance of " + distance);
    }
}
```

## BFS as usually written in interviews
The version above builds a whole new `Set` for each level. In interviews, BFS is almost always written with a single `Queue` and a `visited` set:
- Take a node off the front of the queue, and add its unvisited neighbors to the back.
- **Mark a node visited when you add it to the queue**, not when you take it off. Otherwise the same node can be added several times before it's processed.
- Use `HashSet`/`HashMap` instead of the Tree versions. Their operations are O(1) and order doesn't matter here.
- For the queue, `Queue<String> queue = new LinkedList<>();` (the same queue we've used in class) works. See [Queues from the ground up](#queues-from-the-ground-up) below for why, and for Python.

The whole search runs in O(V + E) time: every node is added to the queue once and every edge is checked once.

### Shortest distance
To track the distance, process the queue one level at a time. The queue's size at the start of a level is exactly the number of nodes on that level.
```java
// pre: every name is a key in friends
// post: returns the distance from name1 to name2, or -1 if name2 can't be reached
public static int distance(Map<String, Set<String>> friends, String name1, String name2) {
    Queue<String> queue = new LinkedList<>();
    Set<String> visited = new HashSet<>();
    queue.add(name1);
    visited.add(name1);
    int distance = 0;
    while (!queue.isEmpty()) {
        int levelSize = queue.size();
        for (int i = 0; i < levelSize; i++) {
            String current = queue.remove();
            if (current.equals(name2)) {
                return distance;
            }
            for (String friend : friends.get(current)) {
                if (!visited.contains(friend)) {
                    visited.add(friend);    // mark when enqueued
                    queue.add(friend);
                }
            }
        }
        distance++;
    }
    return -1;
}
```

### Shortest path
Interviewers often ask for the path itself, not just its length. Store each node's `parent` (the node it was reached from) in a `Map`. The parent map also does the job of the `visited` set. When you reach the target, follow the parents back to the start.
```java
// pre: every name is a key in friends
// post: returns the shortest path from name1 to name2, or an empty list if there is none
public static List<String> path(Map<String, Set<String>> friends, String name1, String name2) {
    Queue<String> queue = new LinkedList<>();
    Map<String, String> parent = new HashMap<>();
    queue.add(name1);
    parent.put(name1, null);
    while (!queue.isEmpty()) {
        String current = queue.remove();
        if (current.equals(name2)) {
            // walk back from name2 to name1, adding each name to the front
            LinkedList<String> result = new LinkedList<>();
            String step = name2;
            while (step != null) {
                result.addFirst(step);
                step = parent.get(step);
            }
            return result;
        }
        for (String friend : friends.get(current)) {
            if (!parent.containsKey(friend)) {
                parent.put(friend, current);
                queue.add(friend);
            }
        }
    }
    return new LinkedList<>();
}
```

### Grids
Many interview problems (mazes, "number of islands", shortest path in a matrix) use a 2D grid instead of a `Map`. The pattern is the same. A node is a `(row, col)` pair, its neighbors are the 4 adjacent cells, and you check that each neighbor is inside the grid and not a wall before adding it.
```java
// grid[r][c] == 1 means a wall
// post: returns the fewest steps from (sr, sc) to (tr, tc), or -1 if it can't be reached
public static int gridDistance(int[][] grid, int sr, int sc, int tr, int tc) {
    int[][] directions = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
    boolean[][] visited = new boolean[grid.length][grid[0].length];
    Queue<int[]> queue = new LinkedList<>();
    queue.add(new int[] {sr, sc});
    visited[sr][sc] = true;
    int distance = 0;
    while (!queue.isEmpty()) {
        int levelSize = queue.size();
        for (int i = 0; i < levelSize; i++) {
            int[] cell = queue.remove();
            if (cell[0] == tr && cell[1] == tc) {
                return distance;
            }
            for (int[] d : directions) {
                int r = cell[0] + d[0];
                int c = cell[1] + d[1];
                if (r >= 0 && r < grid.length && c >= 0 && c < grid[0].length
                        && grid[r][c] == 0 && !visited[r][c]) {
                    visited[r][c] = true;
                    queue.add(new int[] {r, c});
                }
            }
        }
        distance++;
    }
    return -1;
}
```

### Queues from the ground up
BFS depends on one thing from its queue: **adding to the back and removing from the front must both be O(1).** Every node goes in and comes out once, so if either step is slow, the whole search is slow.

**Stack vs. queue.** A stack is last-in, first-out (LIFO): you add and remove at the same end, like a stack of plates. A queue is first-in, first-out (FIFO): you add at the back and remove at the front, like a line at a store. BFS needs a queue so that nodes come out in the order they were found, which means closer nodes first.

**Java.** `Queue` is an interface, so you pick a class that implements it. `LinkedList` keeps references to both its first and last nodes, so:
- `queue.add(x)` links a new node onto the back: O(1).
- `queue.remove()` unlinks the front node: O(1).

So `Queue<String> queue = new LinkedList<>();` gives you exactly what BFS needs. You'll often see `new ArrayDeque<>()` in interview solutions. It's a circular array that's a bit faster in practice, but the Big-O is the same and the code is otherwise identical.

**Python: why a list works as a stack.** A Python list is an array. `append(x)` and `pop()` both work at the *end*, and nothing else has to move, so both are O(1). That's why a list makes a good stack:
```python
stack = []
stack.append(1)
stack.append(2)
stack.pop()     # 2 (last in, first out)
```

**Python: why a list is a bad queue.** To use a list as a queue, you'd remove from the front with `pop(0)`. But in an array, removing the first element means every other element shifts left one slot to fill the gap. That's O(n) per removal, so BFS becomes O(V^2) instead of O(V + E).
```
before pop(0):  [a, b, c, d, e]
after:          [b, c, d, e]     <- b, c, d, e each moved one slot
```

**Python: `collections.deque`.** A deque ("deck", short for double-ended queue) is built to add and remove at *both* ends in O(1), much like Java's `LinkedList`. It's in the standard library, so you only have to import it:
```python
from collections import deque

queue = deque()
queue.append("a")   # add to the back
queue.append("b")
queue.popleft()     # "a": remove from the front, O(1)
len(queue) == 0     # True when the queue is empty
```

| Operation | Java `Queue` (`LinkedList`) | Python `deque` | Python `list` |
|---|---|---|---|
| add to back | `add(x)`, O(1) | `append(x)`, O(1) | `append(x)`, O(1) |
| remove from front | `remove()`, O(1) | `popleft()`, O(1) | `pop(0)`, **O(n)** |
| is empty? | `isEmpty()` | `not queue` | `not queue` |

**Python BFS.** This is the same as the Java `distance` method above. A dict of sets plays the role of `Map<String, Set<String>>`:
```python
from collections import deque

# pre: every name is a key in friends
def distance(friends, name1, name2):
    queue = deque([name1])
    visited = {name1}
    distance = 0
    while queue:
        for _ in range(len(queue)):     # one level at a time
            current = queue.popleft()
            if current == name2:
                return distance
            for friend in friends[current]:
                if friend not in visited:
                    visited.add(friend)     # mark when enqueued
                    queue.append(friend)
        distance += 1
    return -1
```
If you can't use `deque`, you can keep a list and an index `front` that points at the next item to remove. Instead of calling `pop(0)`, read `queue[front]` and do `front += 1`. Nothing shifts, so it's O(1), at the cost of never freeing the used slots.

### Common mistakes
- Marking nodes visited when they're removed from the queue instead of when they're added.
- Using a `Stack` instead of a `Queue`. That turns it into depth-first search, which doesn't find shortest paths.
- Using BFS for shortest paths when edges have different weights. BFS only works when every edge counts as 1; weighted graphs need Dijkstra's algorithm.
