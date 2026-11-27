# Module 1: Fundamentals and Environment

This module follows a small Java program from source code to execution. It
introduces the tools and concepts you'll use in the later modules; it is not
intended to cover every JVM or class-file detail.

## What happens when Java runs?

```text
HelloWorld.java --javac--> HelloWorld.class --JVM--> program output
```

1. A `.java` file contains human-readable Java source code.
2. The Java compiler (`javac`), included in the JDK, checks the source and
   generates one or more `.class` files.
3. Each `.class` file contains JVM bytecode, along with information such as
   method signatures and references to other classes. It is not native machine
   code for a particular processor.
4. The JVM loads classes when they are needed, checks their bytecode, and
   executes it. Depending on the JVM and how the program runs, code can be
   interpreted, compiled to native machine code at runtime (JIT), or both.

The bytecode format lets the same compiled classes run on different operating
systems and processor architectures that have a compatible JVM. The JVM and
operating system handle the platform-specific work.

### JDK, JVM, and runtime

- **JDK (Java Development Kit):** tools for developing Java applications,
  including the compiler, launcher and runtime components.
- **JVM (Java Virtual Machine):** loads, checks and executes class files.
- **Runtime:** the JVM plus the libraries and other components needed to run
  applications. A separate JRE download used to be a common way to distribute
  the runtime; current JDK distributions often provide the runtime without a
  separately installed JRE.

Java SE is the standard platform for the language and core libraries.
Jakarta EE defines additional enterprise specifications built on Java SE; it is
not a different Java compiler. Java ME is aimed at constrained and embedded
devices. Java releases introduce language and platform changes; some are
designated long-term support (LTS) releases.

## Reading the regular Hello World

See `src/main/java/lab/essentials/fundamentals/HelloWorld.java`:

- The `package` declaration puts the class in a namespace. In Gradle's Java
  source layout, its package path matches its directories.
- `import` lets source code use a type by its short name. It doesn't copy or
  download a library; the type must already be on the compiler's classpath.
- `public class HelloWorld` declares a class. In this example, the public class
  name matches the `.java` filename.
- `public static void main(String[] args)` is the traditional application
  entry point. The launcher passes command-line arguments in `args`.
- The program calls `System.out.printf` to print formatted output.

The class and the file are related, but they are not the same thing: a source
file can declare multiple types, and compiling it can produce multiple class
files (for example, for nested classes). A package is also not a special
directory at runtime; it is part of each class's name.

`CompactHello.java` shows Java 25's compact source-file form: it omits the
explicit class and `main` declaration. It is a useful beginner-friendly entry
point, but the traditional form is still important for understanding normal
class files and larger applications.

## Observe the compiler output

From the `java-essentials` directory, compile the traditional example with
Gradle:

```powershell
.\gradlew.bat :module-01-fundamentals:clean :module-01-fundamentals:classes
```

The generated class file is located at:

```text
module-01-fundamentals/build/classes/java/main/lab/essentials/fundamentals/HelloWorld.class
```

Build output is generated and should not be committed. To inspect the methods
and bytecode with `javap` (included in the JDK):

```powershell
javap -p -c -classpath module-01-fundamentals/build/classes/java/main lab.essentials.fundamentals.HelloWorld
```

Look for `main` and its bytecode instructions. The output is a readable
disassembly, not Java source and not native processor instructions. A debugger
usually presents the corresponding source lines, while `javap` shows the
compiled class.

### Compile and launch it directly

The Gradle example above is the recommended project workflow. To see the Java
tools themselves, run these PowerShell commands from `java-essentials`:

```powershell
New-Item -ItemType Directory -Force build/manual-classes
javac -d build/manual-classes module-01-fundamentals/src/main/java/lab/essentials/fundamentals/HelloWorld.java
java -cp build/manual-classes lab.essentials.fundamentals.HelloWorld Ada
javap -p -c -classpath build/manual-classes lab.essentials.fundamentals.HelloWorld
```

`javac` writes `HelloWorld.class` under the output directory, following the
package path. `java -cp` tells the launcher where to find that class and invokes
its `main` method with `Ada` as `args[0]`. This minimal example uses only JDK
classes; programs with external dependencies also need those dependencies on
the compiler and runtime classpaths. The generated `build` directory is
temporary and should not be committed.

## Run the examples

From the `java-essentials` directory:

```powershell
.\gradlew.bat :module-01-fundamentals:runExample -PmainClass=lab.essentials.fundamentals.HelloWorld
.\gradlew.bat :module-01-fundamentals:runExample -PmainClass=lab.essentials.fundamentals.HelloWorld --args="Ada"
.\gradlew.bat :module-01-fundamentals:runExample -PmainClass=CompactHello
```

Gradle compiles the source and starts the JVM for you. The second command
passes `Ada` as `args[0]`. This project uses Gradle for repeatable builds; the
`javac` and `.class` explanation describes what the Java toolchain does beneath
the build.

## Try it

1. Run `java --version` and `javac --version`. Confirm they report the JDK 25
   installation required by this project.
2. Run each Hello World example and compare the source forms.
3. Pass your own name to the regular example and find where the argument is
   read.
4. Build the module and inspect the resulting class file with `javap`.
5. Put a breakpoint on the `printf` line and step through the program in your
   IDE's debugger.
