Low down
- Principles of Java's evolution (the essence of Java)
- Original specification of the JVM 
- Java before Generics and the backward compatibility maintained
- Reason for type erasure 
- Modern JVM and how modern compilation works 

Principles of the Java's evolutions
- java has been around since 1996, and and the JVM spec has changed [https://docs.oracle.com/javase/specs/], java versions have changed
- So in the Ship of Theseus that is Java, what is the identity of Java?
- 1. the "write once run anywhere" contract, manifested in the JVM. JVM is a hardware abstraction layer (a bit like an interface which can be implemented by different hardware) so the setup of the JVM already contains a means of translation for translating Java Bytecode (of java) into machine code (of the target machine). The JVM decides all the device-to-device . Java code is decompiled into Java Bytecode. [https://docs.oracle.com/javase/specs/jls/se8/html/jls-13.html]
- 1.1 this has created a lot of the distinctive features of java - automatic memory management with tracing garbage collector, stack-based execution per thread. These are features baked into the JVM. also tracking by references instead of pointers enables garbage collection (see what can be reached by main and top level and GC everything else)
- 2. Java bytecode instruction set is never decreased, only added to
- 3. commitment to backward compatibility - java 1 code can run in java 25
- just like how a state is defined by its constitution and their implementation in terms of institutions, java is defined in terms of its commitments (write once run anywhere, backward compatibility) and its institutions (jvm, java bytecode) 

original jvm and java bytecode spec

JVM [https://www.freecodecamp.org/news/jvm-tutorial-java-virtual-machine-architecture-explained-for-beginners/]
- 1. class loader
- 1.1 Bootstrap CL: loads the basic java packages like java.lang
- 1.2 Extension class loader: loads the extensions of standard java libraries 
- 1.3 application class loader: loads the classes in the current path - the ones you made
- 2. runtime data area
- 2.1 method area (stores code data like run-time constant pool, fields, method data, method and constructor code)
- 2.2 stack
- 2.3 heap
- 2.4 program counter - needed for threads
- 2.5 native methods - needed for other language support 
- 3. execution engine 
- 3.1 interpreter - goes thru bytecode line by line but might be slow
- 3.2 JIT compiler - is like a secondary, which looks at hotspots in the code and optimises those
- 3.3 garbage collector - iteratively marks (objects that are not referenced by main and top level methods) and sweeps (deallocates the objects in memory)

Java bytecode [https://chat.deepseek.com/share/34t1ahlnqcl50mu3nk]
Instruction types
- 123, constants, loading, storing
- 4 stack ops (sequencing and duplicating instructions on stack)
- 5 arithmetic, 6 type conversion
- 7 comparison, 8 conditional execution
- 9 method invocation (crux of this analysis)
- 10 field and static method access
- 11 type check (isinstanceof, checkcast), new objects, array creation
- 12 array access
- 13 method return 
- 14 exception handling 
- 15 miscellamneous (no-op, breakpoint, etc)


_____________

Why does type erasure exist? 

TLDR: Backward Compatibility
```
package org.example;  
  
import java.util.ArrayList;  
  
class ProofOfErasure {  
    public static void main(String[] args) {  
        ArrayList<String> a = new ArrayList<String>();  
        ArrayList<Integer> b = new ArrayList<Integer>();  
        System.out.println(a.equals(b));  
    }  
}

// the first 2 lines of main throw errors in Java 3 (pre-generics)
// compiler states:
// Generics are not supported at language level '1.3'

// works fine in Java 19
// third line of main prints true, showing that types have been erased in java bytecode

```


bytecode
```
// this is the same in java 3 with a and b not given a type argument
// as in Java 19 

// class version 52.0 (52)
// access flags 0x20
class org/example/ProofOfErasure {

  // compiled from: Main.java

  // access flags 0x0
  <init>()V
   L0
    LINENUMBER 5 L0
    ALOAD 0
    INVOKESPECIAL java/lang/Object.<init> ()V
    RETURN
   L1
    LOCALVARIABLE this Lorg/example/ProofOfErasure; L0 L1 0
    MAXSTACK = 1
    MAXLOCALS = 1

  // access flags 0x9
  public static main([Ljava/lang/String;)V
   L0
    LINENUMBER 7 L0
    NEW java/util/ArrayList
    DUP
    INVOKESPECIAL java/util/ArrayList.<init> ()V
    ASTORE 1
   L1
    LINENUMBER 8 L1
    NEW java/util/ArrayList
    DUP
    INVOKESPECIAL java/util/ArrayList.<init> ()V
    ASTORE 2
   L2
    LINENUMBER 9 L2
    GETSTATIC java/lang/System.out : Ljava/io/PrintStream;
    ALOAD 1
    ALOAD 2
    INVOKEVIRTUAL java/util/ArrayList.equals (Ljava/lang/Object;)Z
    INVOKEVIRTUAL java/io/PrintStream.println (Z)V
   L3
    LINENUMBER 10 L3
    RETURN
   L4
    LOCALVARIABLE args [Ljava/lang/String; L0 L4 0
    LOCALVARIABLE a Ljava/util/ArrayList; L1 L4 1
    LOCALVARIABLE b Ljava/util/ArrayList; L2 L4 2
    MAXSTACK = 3
    MAXLOCALS = 3
}

```

Summary: Type erasure removes all information about the type argument (String) in the generic type (List<>), for backwards compatibility. Is removed before byte code is generated, with the type information you supplied becoming a comment in bytecode

Method signature vs declaration 
```
   //Java19 version
   L4
    LOCALVARIABLE args [Ljava/lang/String; L0 L4 0
    LOCALVARIABLE a Ljava/util/ArrayList; L1 L4 1
    // signature Ljava/util/ArrayList<Ljava/lang/String;>;
    // declaration: a extends java.util.ArrayList<java.lang.String>
    LOCALVARIABLE b Ljava/util/ArrayList; L2 L4 2
    // signature Ljava/util/ArrayList<Ljava/lang/Integer;>;
    // declaration: b extends java.util.ArrayList<java.lang.Integer>
    MAXSTACK = 3
    MAXLOCALS = 3
```
-  type = actual type, used to make bytecode
- Declaration = a way of printing out the signature, what you see in your error messages
- signature = apparent type

- signature is used in: 
- 1. used by compiler to know the generic types
- 2. used for reflection - good in debugging
- 3. bridge method generation
- 4. can be given to frameworks for analysis

vtable and itable
```
//questionable bash script
java VTableDemo.java &
PID=$!
sleep 2
jcmd $PID VM.class_hierarchy | grep -E "VTableTest|Animal|Flyable|Swimmable|Duck" -A10
kill $PID
```

actual code:
```
package org.example;  
  
public class VTableDemo {  
    interface Flyable {  
        void fly();  
        void land();  
    }  
  
    interface Swimmable {  
        void swim();  
    }  
  
    static class Animal {  
        public void breathe() { }  
        public void eat() {  
            System.out.println("eating");  
        }  
    }  
  
    static class Duck extends Animal implements Flyable, Swimmable {  
        @Override  
        public void fly() { }  
        @Override  
        public void land() {  
            System.out.println("land");  
        }  
        @Override  
        public void swim() { }  
        public void quack() { }  
    }  
  
    public static void main(String[] args) throws InterruptedException {  
        // Keep JVM alive to inspect  
        Duck duck = new Duck();  
        duck.land();  
        duck.eat();  
        Flyable UFO = new Duck();  
        UFO.fly();  
  
    }  
}
```

invokevirtual takes in the method id (from vtable)
invokeinterface takes in the interface id (from itable) + method id (from vtable)
- this is why interface is slower

```
javac VTableDemo.java
javap -c -s -p VTableDemo

//VTableDemo

public class org.example.VTableDemo {
  public org.example.VTableDemo();
    descriptor: ()V
    Code:
       0: aload_0
       1: invokespecial #1                  // Method java/lang/Object."<init>":()V
       4: return

  public static void main(java.lang.String[]) throws java.lang.InterruptedException;
    descriptor: ([Ljava/lang/String;)V
    Code:
       0: new           #2                  // class org/example/VTableDemo$Duck
       3: dup
       4: invokespecial #3                  // Method org/example/VTableDemo$Duck."<init>":()V
       7: astore_1
       8: aload_1
       9: invokevirtual #4                  // Method org/example/VTableDemo$Duck.land:()V
      12: aload_1
      13: invokevirtual #5                  // Method org/example/VTableDemo$Duck.eat:()V
      16: new           #2                  // class org/example/VTableDemo$Duck
      19: dup
      20: invokespecial #3                  // Method org/example/VTableDemo$Duck."<init>":()V
      23: astore_2
      24: aload_2
      25: invokeinterface #6,  1            // InterfaceMethod org/example/VTableDemo$Flyable.fly:()V
      30: return
}

//Flyable
Compiled from "VTableDemo.java"
interface org.example.VTableDemo$Flyable {
  public abstract void fly();
    descriptor: ()V

  public abstract void land();
    descriptor: ()V
}
```

bridge methods 
```
{
  org.example.BridgeExample$StringContainer();
    descriptor: ()V
    flags: (0x0000)
    Code:
      stack=1, locals=1, args_size=1
         0: aload_0
         1: invokespecial #1                  // Method org/example/BridgeExample$Container."<init>":()V
         4: return
      LineNumberTable:
        line 10: 0

  public void set(java.lang.String);
    descriptor: (Ljava/lang/String;)V
    flags: (0x0001) ACC_PUBLIC
    Code:
      stack=2, locals=2, args_size=2
         0: getstatic     #2                  // Field java/lang/System.out:Ljava/io/PrintStream;
         3: aload_1
         4: invokedynamic #3,  0              // InvokeDynamic #0:makeConcatWithConstants:(Ljava/lang/String;)Ljava/lang/String;
         9: invokevirtual #4                  // Method java/io/PrintStream.println:(Ljava/lang/String;)V
        12: aload_0
        13: aload_1
        14: invokespecial #5                  // Method org/example/BridgeExample$Container.set:(Ljava/lang/Object;)V
        17: return
      LineNumberTable:
        line 13: 0
        line 14: 12
        line 15: 17

  public java.lang.String get();
    descriptor: ()Ljava/lang/String;
    flags: (0x0001) ACC_PUBLIC
    Code:
      stack=1, locals=1, args_size=1
         0: aload_0
         1: invokespecial #6                  // Method org/example/BridgeExample$Container.get:()Ljava/lang/Object;
         4: checkcast     #7                  // class java/lang/String
         7: areturn
      LineNumberTable:
        line 19: 0

  public java.lang.Object get();
    descriptor: ()Ljava/lang/Object;
    flags: (0x1041) ACC_PUBLIC, ACC_BRIDGE, ACC_SYNTHETIC
    Code:
      stack=1, locals=1, args_size=1
         0: aload_0
         1: invokevirtual #8                  // Method get:()Ljava/lang/String;
         4: areturn
      LineNumberTable:
        line 10: 0

  public void set(java.lang.Object);
    descriptor: (Ljava/lang/Object;)V
    flags: (0x1041) ACC_PUBLIC, ACC_BRIDGE, ACC_SYNTHETIC
    Code:
      stack=2, locals=2, args_size=2
         0: aload_0
         1: aload_1
         2: checkcast     #7                  // class java/lang/String
         5: invokevirtual #9                  // Method set:(Ljava/lang/String;)V
         8: return
      LineNumberTable:
        line 10: 0
}
```

bridge getter and setter here
- they do the function of checking casts
- invoking the virtual method with the right input 
- preventing runtime errors and ensuring type safety
- which is important, or we will be able to put strings inside an array of integers (integer type erased)

covariance and contravariance 
- way to ensure we dont use a less capable person (class with less methods) to do a more capable class' job (class with more methods)
- PECS (underpromise and overdeliver)
- producer extends (covariance - if I take your objects, you should overdeliver)
- consumer super (contravariance - if you want my objects, i have to under-promise)
- this allows each class to maintain its own type safety 
- and allows type safety with generics

- covariance and contravariance is done with bridge methods - the checkcast instruction in bridge methods creates the cast relationship 

overriding vs overloading 

overriding
```

34: new           #2                  // class org/example/VTableDemo$Duck
37: dup
38: invokespecial #3                  // Method org/example/VTableDemo$Duck."<init>":()V
41: astore_3
42: aload_3
43: invokevirtual #8                  // Method org/example/VTableDemo$Animal.breathe:()V
46: return

Animal unknownAnimal = new Duck();  
unknownAnimal.breathe();

overriding invokes the Animal.breathe but prints "duck breathe" - the duck breath 

which means overriding happens at runtime
```

overloading 

```
public class Calculator {
    public int add(int a, int b) {
        return a + b;
    }
    
    public double add(double a, double b) {
        return a + b;
    }
    
    public int add(int a, int b, int c) {
        return a + b + c;
    }
}

public class org.example.Calculator {
  public org.example.Calculator();
    descriptor: ()V
    Code:
       0: aload_0
       1: invokespecial #1                  // Method java/lang/Object."<init>":()V
       4: return

  public int add(int, int);
    descriptor: (II)I
    Code:
       0: iload_1
       1: iload_2
       2: iadd
       3: ireturn

  public double add(double, double);
    descriptor: (DD)D
    Code:
       0: dload_1
       1: dload_3
       2: dadd
       3: dreturn

  public int add(int, int, int);
    descriptor: (III)I
    Code:
       0: iload_1
       1: iload_2
       2: iadd
       3: iload_3
       4: iadd
       5: ireturn
}

overloading looks at the descriptors and matches the correct one before running the function
this happens at compile time
```

BaseIC example
```
interface org.example.Base<T> {
  public abstract void set(T);
    descriptor: (Ljava/lang/Object;)V
}

interface org.example.I extends org.example.Base<java.lang.String> {
  public abstract void set(java.lang.String);
    descriptor: (Ljava/lang/String;)V

  public default void set(java.lang.Object);
    descriptor: (Ljava/lang/Object;)V
    //bridge method which checks cast to string 
    //invokeinterface
}

class org.example.C implements org.example.I {
  org.example.C();
    descriptor: ()V

  public void set(java.lang.String);
    descriptor: (Ljava/lang/String;)V

  public void set(java.lang.Object);
    descriptor: (Ljava/lang/Object;)V
    //bridge method which checks cast to string, as argument is string
    //invokeclass
}
```

- invokeinterface is if the class is initialised with an interface
- invokevirtual is if it is initialised as a class
