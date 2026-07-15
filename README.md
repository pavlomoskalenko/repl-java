# repl-java

A POSIX-like shell written in Java.

## Features

- Interactive REPL built on [JLine](https://github.com/jline/jline3), with tab completion for commands and file paths
- Built-in commands: `cd`, `pwd`, `echo`, `type`, `exit`, `complete`, `jobs`
- External commands resolved via `PATH`
- Quoting and escaping: single quotes, double quotes, backslash
- I/O redirection: stdout/stderr redirects (`>`, `>>`, `2>`, `2>>`) and stdin (`<`)
- Background jobs: run any command with a trailing `&`, list them with `jobs`

## Requirements

- Java 25
- Maven

## Build & run

```sh
mvn compile exec:java -Dexec.mainClass=org.example.repl_java.Main
```

## Example

```
$ echo 'hello world' > out.txt
$ cat out.txt
hello world
$ sleep 5 &
[1] 12345
$ jobs
[1]  Running    sleep 5 &
```
