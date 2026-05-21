# riv

A small declarative DSL for describing river / dam / water-flow networks, with a tree-walking interpreter implemented in Java.

I wrote `riv` to learn compiler front-end techniques end-to-end — lexer, parser, AST, and interpreter — applied to a domain I found interesting (water-flow modelling) rather than a generic calculator or expression evaluator.

## Example

```riv
river googong         flow 10 L/s after 1 mm;
river jerrabombarra   flow  8 L/s after 1 mm;
river upper_molongolo flow 12 L/s after 1 mm;

dam dam1;
dam dam2;

googong -> dam1;
dam1    -> queanbeyan;

combine central_molongolo from queanbeyan, upper_molongolo, jerrabombarra;
central_molongolo -> dam2;
dam2 -> lower_molongolo;

output lower_molongolo;
```

The program declares rivers (each with a flow rate and a rainfall threshold), dams, and `combine` nodes that merge multiple upstream sources into a single named flow. `->` wires nodes together, and `output` marks the terminal node whose total flow gets reported.

When the program runs, the interpreter doesn't just print the declared values — it simulates the network over a multi-day window, applying rainfall decay to river flows, tracking dam storage against capacity, and computing release rates day by day. The example above produces ten daily reports plus a summary of how much water each dam is holding at the end.

More examples live in [`examples/`](examples/).

## Architecture

| Stage          | File              | Responsibility                                              |
| -------------- | ----------------- | ----------------------------------------------------------- |
| Lexing         | `Lexer.java`      | Source string → list of `Token`s                            |
| Tokens         | `Token.java`, `TokenType.java` | Token data and the enum of recognised kinds    |
| Parsing        | `Parser.java`     | Recursive-descent parser; tokens → AST nodes                |
| AST            | `Ast.java`        | Statement nodes (`River`, `Dam`, `Combine`, `Output`, `Connection`) + a `Visitor<R>` interface |
| AST printing   | `AstPrinter.java` | Debug pretty-printer that walks the AST via the visitor     |
| Runtime state  | `Environment.java`| Tracks declared entities and their connections during execution |
| Interpretation | `Interpreter.java`| Tree-walking interpreter that traverses the AST and runs the multi-day flow simulation through the network |
| Entry point    | `Main.java`       | Loads a `.riv` file, runs the pipeline, reports errors      |

The AST uses the **visitor pattern** so passes (printing, interpretation) stay separate from the node definitions. Errors are reported with line numbers via a static error channel on `Main`, and the program exits with distinct codes for syntax (`65`) vs usage (`64`) errors.

## Building and running

Requires a Java 17+ JDK. From the repo root:

```bash
javac -d bin src/*.java
java -cp bin Main examples/example2.riv
```

Swap in `examples/example1.riv` or `examples/example3.riv` to try the other samples, or point `Main` at your own `.riv` file.

## Acknowledgements

The interpreter scaffolding — Lexer/Parser/AST/Interpreter pipeline, visitor pattern, the static `Main.error()` reporting channel, the `hadError` flag — follows the structure of the Lox interpreter in **Robert Nystrom's *[Crafting Interpreters](https://craftinginterpreters.com/)***. The language design (rivers, dams, combines, the connection operator, the flow semantics) and all the code in this repository are mine.

## Status

Working end-to-end on all three example programs. Possible extensions if I come back to it: more flow operators (split, lossy connections), static validation passes (unreachable nodes, cycles), a small REPL, configurable simulation length and rainfall events from inside the source language, and an LSP-style language server for editor tooling.
