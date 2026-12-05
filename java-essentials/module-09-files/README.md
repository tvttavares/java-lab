# Module 9: Files and Text I/O

This module explores `File`, `Scanner`, `FileReader`, `BufferedReader`,
`FileWriter`, `BufferedWriter`, `IOException`, and try-with-resources. It also
introduces `Path` and `Files`, the modern Java NIO file API. Examples read and
write **text**, using UTF-8 explicitly; binary files require byte streams.
See [Module 8](../module-08-exceptions/README.md) for exception fundamentals.

## Setup and running examples

Install JDK 25 as described in the [Java Essentials setup](../README.md#setup).
From `java-essentials` in PowerShell, create a new, uniquely named temporary
directory and a sample input file:

```powershell
$demoDir = Join-Path $env:TEMP ("java-lab-files-" + [guid]::NewGuid().ToString("N"))
New-Item -ItemType Directory -Path $demoDir | Out-Null
$inputPath = Join-Path $demoDir "input.txt"
$outputPath = Join-Path $demoDir "output.txt"
[System.IO.File]::WriteAllText($inputPath, "First line`nSecond line", [System.Text.UTF8Encoding]::new($false))
```

Run the examples from the same directory, keeping the quoted paths inside
`--args` so Gradle passes paths with spaces as a single application argument:

```powershell
.\gradlew.bat :module-09-files:runExample "-PmainClass=lab.essentials.files.reading.ScannerFileExample" --args="'$inputPath'"
.\gradlew.bat :module-09-files:runExample "-PmainClass=lab.essentials.files.reading.ReaderExamples" --args="'$inputPath'"
.\gradlew.bat :module-09-files:runExample "-PmainClass=lab.essentials.files.paths.NioPathExample" --args="'$inputPath'"
.\gradlew.bat :module-09-files:runExample "-PmainClass=lab.essentials.files.paths.FilePathExample" --args="'$demoDir'"
.\gradlew.bat :module-09-files:runExample "-PmainClass=lab.essentials.files.writing.WriterExamples" --args="append '$outputPath'"
.\gradlew.bat :module-09-files:test
```

The writer creates the output file if necessary and **appends** two lines on
every run. Its other mode is `overwrite`, which replaces existing contents:
use it only with a disposable output file. The temporary directory and its
files remain after running these commands for inspection; remove them when no
longer needed. On macOS/Linux use `sh gradlew` and supply paths using your
shell's quoting rules.

Examples take paths as application arguments. Invalid arguments and I/O
failures are not silently ignored: exceptions propagate to the launcher. The
test suite uses isolated temporary directories and never needs a fixed
machine-specific path.

## Files, paths, and text

`new File("notes.txt")` creates a **path representation**, not a file on disk.
Relative paths are interpreted relative to the Java process's working
directory, which may differ between Gradle, an IDE, and a terminal. Absolute
paths identify locations independently of the working directory. Use
`getAbsolutePath()` to see the resolved absolute spelling.

Text on disk is bytes encoded using a charset. A `Reader` decodes bytes into
Java characters; a `Writer` encodes characters into bytes. These examples use
UTF-8 in both directions. Mismatched encodings can produce incorrect text.
Line-oriented APIs remove line terminators when reading; they do not preserve
the exact original newline sequence.

```text
bytes on disk -> charset decoder -> Reader -> characters
characters -> Writer -> charset encoder -> bytes on disk
```

## File and Scanner

`ScannerFileExample` opens a `File` with `Scanner`, loops using `hasNextLine()`
and `nextLine()`, and closes the scanner using try-with-resources. Scanner can
also tokenize input and parse numbers with methods such as `nextInt()`; its
delimiter and locale affect token and numeric parsing. Mixing token methods
with `nextLine()` requires care because a token read may leave a newline
unconsumed.

**Important:** when the underlying input throws an `IOException`, Scanner
treats it as end-of-input and records the exception. Check
`scanner.ioException()` after reading and propagate it, as the example does;
otherwise a partial read can look successful. Scanner also records rather than
throws an `IOException` from closing its input. The example checks again after
closing and, if both reading and closing fail, preserves the close failure as a
suppressed exception on the read failure. This is different from handling
exceptions thrown when opening a missing file. Closing a scanner closes its
underlying closeable input; do not close a scanner over `System.in` if other
code still needs that stream.

## FileReader and BufferedReader

`FileReader` reads decoded characters from a file. `read()` returns a UTF-16
code unit as an `int`, or `-1` at end of input. Reading one character per call
is easy to follow but is often less efficient than reading chunks or using a
buffer.

`BufferedReader` wraps another `Reader` and buffers characters, reducing
underlying reads. It also supplies `readLine()`, which returns a line without
its terminator or `null` at end of input. An empty line is `""`, not `null`.
`ReaderExamples` demonstrates both approaches; it closes the outer buffered
reader, which also closes the wrapped `FileReader`. For a concise modern
alternative, `Files.newBufferedReader(path, UTF_8)` returns a buffered reader,
as shown by `NioPathExample`.

## IOException and error handling

`IOException` is a checked exception for I/O failures. Opening a nonexistent
file, reading, writing, flushing, or closing can fail; failure is not limited
to the moment a file is opened. `FileNotFoundException` and
`NoSuchFileException` are examples of I/O failures exposed by different APIs.
Methods here declare `throws IOException`, allowing the caller or launcher to
report a failure rather than returning an empty list or claiming success.
Other failures are possible too: malformed arguments, permissions, and
security checks are not necessarily represented by the same exception type.

If a caller catches an exception, handle it at a boundary that can report or
recover, and preserve the original cause when adding context. A successful
`File.exists()` check is not a guarantee that a later read or write will
succeed: the filesystem can change between the check and the operation.

## Try-with-resources in depth

Objects that implement `AutoCloseable` can be declared in a
try-with-resources header. Java closes each successfully initialized resource
when the block exits, including on exceptions or early returns. Resources are
closed in **reverse order** of declaration:

```java
try (BufferedReader reader = new BufferedReader(
        new FileReader(input, StandardCharsets.UTF_8))) {
    System.out.println(reader.readLine());
}
```

If initialization of a later resource fails, earlier resources already
initialized are closed. Here the outer reader also closes its wrapped reader;
declaring only the outer wrapper makes ownership clear. An effectively-final
existing variable can also appear in the
header (`try (resource)`). A `null` resource is not closed.

If the body throws and `close()` also throws, the body exception remains the
primary exception and the close failure is available from `getSuppressed()`.
If the body succeeds but closing fails, the close failure propagates.
`finally` still executes after resource closing and associated catches, but
avoid throwing or returning from `finally`, which can mask another outcome.
See Module 8's `ResourceExample` and tests for a runnable suppression example.

Closing is important even when no exception occurs: a writer may have
buffered data, and open resources can hold operating-system handles. Calling
`flush()` pushes buffered data to the underlying stream while keeping it open;
it does not guarantee durable storage on physical media. Neither `flush()` nor
`close()` replaces explicit error handling.

## FileWriter and BufferedWriter

`FileWriter` writes characters using a charset. The constructor's `append`
argument controls whether existing content is appended (`true`) or truncated
(`false`); a missing target file is created if its parent directory exists.
`WriterExamples.writeText` writes characters directly;
`WriterExamples.writeLines` wraps a `FileWriter` in `BufferedWriter` and uses
`newLine()`, which writes the platform's line separator. `write()` does not
add a newline automatically.

Appending adds characters at the end; it does not first insert a separator.
If an existing file lacks a final newline, the first appended line begins on
the same line. Overwriting is destructive, and either mode can leave a
partially written file if writing or closing fails. For important data,
consider a separate temporary file and an appropriate move/replacement
strategy; filesystem operations and atomic-move support vary by provider.
These simple examples do not implement transactional writes.

## Path manipulation with File

`FilePathExample` demonstrates `getPath()`, `getAbsolutePath()`,
`getCanonicalPath()`, `getName()`, `getParent()`, `isDirectory()`, and
`listFiles()`. `new File(parent, child)` joins path components without
manually inserting platform-specific separators. `getParent()` can return
`null`, for example for a simple relative filename or a root path.

`getCanonicalPath()` can perform filesystem-dependent resolution, including
symbolic links; it may throw `IOException`. `listFiles()` may return `null` if
the path is not a directory or an I/O error prevents listing. The example
reports this explicitly rather than treating it as an empty directory.
`mkdir()` creates one directory, while `mkdirs()` creates missing parents;
both return `false` on failure, so check the result. Listing order is not
guaranteed, so this example sorts names for predictable output.

## Modern Path and Files

`Path.of(...)` represents a path; it does not create a file.
`path.resolve("child.txt")` joins components and `path.normalize()` removes
redundant `.` and `..` segments lexically. Normalization alone does not resolve
symbolic links, guarantee a path stays inside a trusted directory, or make
untrusted input safe. `toRealPath()` accesses the filesystem, resolves the
actual path, and can fail if it does not exist.

`Files` offers operations such as `newBufferedReader`, `readString`,
`createDirectories`, `copy`, and `move`, which generally report I/O errors as
exceptions. `Files.readAllLines` and `readString` load the entire file into
memory; prefer streaming for large inputs. `File.toPath()` and `Path.toFile()`
bridge the APIs for paths on the default filesystem.
