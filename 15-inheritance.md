# Inheritance (11/2)

Note: no lecture on Friday 11/6. However, there will be a lecture on Friday 11/13, the day of the midterm. Today's lecture is the last of the content which will be on the midterm.

## Concept
- **is-a** relationships are when something is *lower on the inheritance chain* or *can fill the role* of a more general object (a `legal secretary` is a `secretary`; a `LinkedList<E>` is a `List<E>` and a `Queue<E>`). Another way of thinking about it is that one object *can substitute for* another (e.g., a Honda Accord LX might substitute for a Honda Accord).
- **has-a** relationships are when one object *contains another as a field* instead of being a subtype of it (also called *composition*). For example, a `Car` has an `Engine`, and a `LinkedIntList` has a `ListNode front`. Use inheritance only when "B is an A" is actually true; otherwise, give B a field of type A.

## Syntax
```java
public class TypeA {
    ...
}

public class TypeB extends TypeA {  // TypeB is a subclass of TypeA (inheritance relationship)
    // inherits the state and behavior of TypeA ("get it for free")
}
```
There are two catches to "getting it for free":
- **Private fields are inherited but not directly accessible.** `TypeB` objects have `TypeA`'s private fields, but code in `TypeB` can't refer to them by name; it has to go through `TypeA`'s methods or constructor.
- **Constructors are not inherited.** A subclass constructor calls the superclass constructor with `super(...)`, which must be its first statement. If you leave it out, Java inserts `super()` for you, which fails to compile if `TypeA` has no zero-argument constructor.
```java
public class TypeB extends TypeA {
    public TypeB() {
        super(); // calls TypeA's zero-argument constructor (Java would insert this line if we left it out)
    }
}
```
If `TypeA`'s constructor took parameters, you would pass them through, e.g., `super(value);`.\
A subclass can only extend one superclass, but it may implement multiple interfaces. When both are applicable, we write
```java
public class TypeC extends TypeA implements TypeX {
    ...
}
```
Every class implicitly extends `Object`, as if you wrote:
```java
public class MyObject extends Object {
    // though we never explicitly write extends Object
    ...
}
```
`java.lang.Object` is the only class in Java which doesn't have a superclass.

## A type of question which will be on the midterm
From the code blocks above, let's consider:
```java
TypeA x = new TypeB(); // questions about this will be on the midterm
TypeB y = new TypeA(); // this cannot be compiled
```
On the LHS, you have a variable being declared (the *declared type* of x is `TypeA`). On the RHS, there is an object being constructed (the *actual type* of x is `TypeB`).
If you declare variable `x` to be of `TypeA`, you can only call methods that `TypeA` has (declared in `TypeA` or inherited by it), even if the actual object has more. For example, with `Queue<Integer> q = new LinkedList<>();` you *can* call `q.add(5)`, since `add` is part of `Queue`. But you cannot call `q.get(0)`: `get` belongs to `List`, not `Queue`, so it won't compile, even though the object really is a `LinkedList`.

### Contracts
A **contract** is the set of methods a type promises to provide. A superclass or interface defines a contract, and every subclass or implementing class must honor it (by inheriting or implementing those methods). The declared type tells the compiler which contract `x` satisfies, and that is all the compiler checks against: it doesn't know the actual type, so it only lets you call methods in the declared type's contract.

### Type casting as a workaround
If you know the actual object is more specific, you can **cast** the reference so the compiler uses that type's contract instead:
```java
Queue<Integer> q = new LinkedList<>();
q.get(0);                         // does not compile: get isn't in Queue's contract
((LinkedList<Integer>) q).get(0); // compiles: q is treated as a LinkedList for this call
```
- Casting doesn't change the object; it only changes which type the compiler treats the reference as.
- Mind the parentheses: `(LinkedList<Integer>) q.get(0)` casts the *result* of `q.get(0)`, so it still doesn't compile.
- The cast is checked when the program runs. If the actual object isn't that type, you get a `ClassCastException`:
```java
TypeA a = new TypeA();
TypeB b = (TypeB) a; // compiles, but throws ClassCastException at runtime
```
- Casting between classes that aren't in the same inheritance chain doesn't compile at all (e.g., `(String) x` where `x` is declared as `TypeA`).

### Compiler vs. runtime, with and without casting
Every method call is checked twice, and the two checks look at different types:
- **Compile time: the compiler looks at the declared type** (or the cast type, if there is a cast). It only asks "does this type's contract have this method?" If not, it's a **compiler error** and the program never runs.
- **Runtime: Java looks at the actual type** of the object. If the subclass **overrides** the method (writes its own version with the same name and parameters), the subclass's version runs, no matter what the declared type or cast says.

Example, giving the classes from above some methods:
```java
public class TypeA {
    public void method1() { System.out.println("A 1"); }
}

public class TypeB extends TypeA {
    public void method1() { System.out.println("B 1"); } // overrides TypeA's method1
    public void method2() { System.out.println("B 2"); } // only TypeB has this
}

TypeA x = new TypeB(); // declared type TypeA, actual type TypeB
TypeA z = new TypeA(); // declared type TypeA, actual type TypeA
```

| Statement | Compile time | Runtime |
|---|---|---|
| `x.method1();` | OK: `TypeA` has `method1` | prints `B 1` (actual type's version) |
| `x.method2();` | **compiler error**: `TypeA` has no `method2` | never runs |
| `((TypeB) x).method2();` | OK: the cast type `TypeB` has `method2` | prints `B 2` (the object really is a `TypeB`) |
| `((TypeA) x).method1();` | OK | prints `B 1`: a cast never changes which version runs |
| `((TypeB) z).method2();` | OK: `TypeA` and `TypeB` are related, so the cast might work | **`ClassCastException`**: the object is only a `TypeA` |
| `((String) x).length();` | **compiler error**: `TypeA` and `String` are unrelated | never runs |

**Without a cast:** the declared type decides whether the call compiles, and the actual type decides which version runs.\
**With a cast:** the cast type replaces the declared type for the compiler's check (and the compiler rejects casts between unrelated types). At runtime, Java first checks that the object really is the cast type, throwing a `ClassCastException` if it isn't; then the actual type's version runs, same as without a cast.\
So a cast can only turn a *compiler error* into working code (or into a *runtime error*); it can never change the output of a call that already compiled.

To answer a midterm question about a call, go in order:
1. Does the declared (or cast) type have the method? If not, it's a compiler error.
2. If there's a cast, is the actual object really that type? If not, it's a `ClassCastException`.
3. Otherwise, run the actual type's version of the method.

## Polymorphism
**Polymorphism** ("many forms") is the ability of the same code to behave differently depending on the actual type of the object it's working with. It's the runtime rule above put to use: you write code once against a general type, and each object runs its own version of the methods.
```java
public static void callIt(TypeA obj) { // accepts a TypeA or any subclass of TypeA
    obj.method1();
}

callIt(new TypeA()); // prints A 1
callIt(new TypeB()); // prints B 1: same code, different behavior

TypeA[] arr = {new TypeA(), new TypeB()};
for (TypeA a : arr) {
    a.method1(); // prints A 1, then B 1
}
```
The same idea works with interfaces: a method with a `List<Integer>` parameter works whether it's passed an `ArrayList` or a `LinkedList`, and each list runs its own version of `add`, `get`, and so on.

**Watch out for this on the midterm:** the actual type is used for *every* call, including calls a superclass makes to its own methods. Suppose `TypeA` also had
```java
public void method3() {
    method1(); // really this.method1(), so it uses the actual type's version
}
```
`TypeB` inherits `method3`, so `x.method3()` runs `TypeA`'s code, but its call to `method1()` prints `B 1`, since `x` is actually a `TypeB`.\
To deliberately run the superclass's version from inside a subclass, use `super.method1()`.
