# Intro to Maps (10/21)
## Definition
Maps are a type of ADT (abstract data type) with keys and values. A key maps to at most one value and a map cannot contain duplicate keys. We declare maps using the syntax
```java
Map<K, V>
```
where `K` is the key type and `V` is the value type.
We start by implementing Maps as TreeMaps, which keep keys in sorted order, like TreeSets.

**Usually we have to do something different the first time something is added to a Map.**
e.g.,
```java
Map<String, Integer> count = new TreeMap<>();
while (input.hasNext()) {
    String next = input.next().toLowerCase();
    if (!count.containsKey(next)) {
        count.put(next, 1);                     // add the new key to the dictionary with count 1
    } else {
        count.put(next, count.get(next) + 1);   // increment the count
    }
}

// You cannot iterate over a Map directly with a for-each loop; loop over its keySet() instead
for (String word : count.keySet()) {
    System.out.println(count.get(word) + "\t" + word);
}
```

Another example:
```java
public static void addTo(Map<String, Set<String>> friends, String name1, String name2) {
    if (!friends.containsKey(name1)) {
        Set<String> theFriends = new TreeSet<>();
        friends.put(name1, theFriends);
        theFriends.add(name2);
    } else {
        Set<String> theFriends = friends.get(name1);
        theFriends.add(name2);
    }

    System.out.println("friends " + friends);
}
```

Note that we can simplify this code considerably:
```java
public static void addTo(Map<String, Set<String>> friends, String name1, String name2) {
    if (!friends.containsKey(name1)) {
        friends.put(name1, new TreeSet<>()); // type inference is done from the method header
    }
    friends.get(name1).add(name2);

    System.out.println("friends " + friends);
}
```
