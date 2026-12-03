# Abstract Classes (12/2)

Let's say that we have classes that define all kinds of shapes, but they share an `area()` method. We want to compare different types of shapes using `compareTo()` by their area, but we can't do this without defining some kind of inheritance hierarchy or an interface.

The rule of thumb is to use an interface wherever possible. So we write:
```java
public interface Shape {
    public double area();
}

// classes
public class Rectangle implements Comparable<Shape> {
    ...
    public double area() {
        ...
    }

    public String toString() {
        return "rectangle of area " + area();
    }

    public int compareTo(Shape other) {
        // return Double.compare(area(), other.area());
        // does the exact same thing
        double difference = area() - other.area();
        if (difference < 0) {
            return -1;
        } else if (difference == 0) {
            return 0;
        }
        return 1;
    }
}

public class Circle implements Comparable<Shape> {
    ...
    public double area() {...}
    public String toString() {
        return "circle of area " + area();
    }
    public int compareTo(Shape other) {...}
}

public class Square implements Comparable<Shape> {...}
... // and so on with classes implementing the same compareTo(Shape other)
```

But none of these classes actually implement `Shape`! That means a `Rectangle` is not a `Shape`, so it can't be passed into `compareTo(Shape other)`, and we can't put rectangles, circles, and squares together in a `List<Shape>` to sort them. So we might write:
```java
public class Rectangle implements Shape, Comparable<Shape> {...}
public class Circle implements Shape, Comparable<Shape> {...}
public class Square implements Shape, Comparable<Shape> {...}
...
```
or, let's try:
```java
public interface Shape extends Comparable<Shape> {...} // write extends, not implements
                                                       // an interface extends another interface,
                                                       // only classes implement interfaces

// all of these still need to have the compareTo method
public class Rectangle implements Shape {...}
public class Circle implements Shape {...}
public class Square implements Shape {...}
...
```
Now every `Shape` is automatically `Comparable<Shape>`, so something like `Collections.sort(shapes)` works on a `List<Shape>`. But every class still has to write the *same* `compareTo` body, which is a lot of duplicated code.

We use an **abstract class** when we want something in between a complete class (all filled in) and an interface (all hollow). Unlike an interface, an abstract class can also have fields and constructors (like `name` below). (Strictly, since Java 8, interfaces can contain `default` and `static` methods with bodies, so they aren't *completely* hollow.)

We rewrite:
```java
// any class containing abstract methods must itself be declared abstract, and we now write
// implements Comparable<Shape> instead of extends since this is a class now.
// note: an abstract class cannot be instantiated: new Shape("x") is a compile error
public abstract class Shape implements Comparable<Shape> {
    private String name;                            // field for toString()

    public Shape(String name) {                     // superclass constructor
        this.name = name;
    }

    public abstract double area();                  // left for subclasses to implement

    public final int compareTo(Shape other) {       // we want subclasses to have access to this method,
                                                    // but not be able to override it, so we make it final
        double difference = area() - other.area();
        if (difference < 0) {
            return -1;
        } else if (difference == 0) {
            return 0;
        }
        return 1;
    }

    // we could take advantage of Java's reflection capabilities to write this,
    // but we want to let someone define a different name for toString() than the class name
    // we also don't want subclasses to override it
    public final String toString() {
        return name + " of area " + area();
    }
}

// remove the compareTo and toString methods from each class; each class implements area() and writes its
// own constructor (constructors aren't inherited, so they can't be overridden) that calls super(name)
public class Rectangle extends Shape {
    private int length;
    private int width;

    public Rectangle(int length, int width) {
        // a child class always calls the constructor of its superclass by default.
        // here, since the Shape() constructor requires an argument, we cannot have Java
        // call it implicitly as super(). So, we call it explicitly and pass it an argument
        // to set the name for this Shape used in its toString() method.
        super("rectangle");
        this.length = length;
        this.width = width;
    }

    public double area() {
        return length * width;
    }
}

public class Circle extends Shape {...}
public class Square extends Shape {...}
```

Note that we don't generally write `Square extends Rectangle` due to the **Liskov Substitution principle**: while it is true that a square *is-a* rectangle, a square cannot *substitute for* a rectangle, e.g., its length and width cannot be mutated separately in the case that `Rectangle` has setters like `setLength` and `setWidth`.
