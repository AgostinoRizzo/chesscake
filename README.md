# Chesscake
The project implements a desktop application for playing chess.
It features a logic-based AI agent as chess engine, based on the Answer Set Programming (ASP) [^1] [^2] declarative paradigm.
Different ASP modules (included at the directory `ASP-Modules/`) are utilized as reasoning encodings during the search of moves made by the AI agent.
In particular, searching algorithms such as the *alpha-beta pruning* are employed to explore the game tree down to a maximum depth.
ASP modules, encoding game knowledge in terms of tactics and strategies, are utilized to evaluate the states (or nodes), and analyze different moves to reduce the branching factor of the search, hence leading the agent to perform clever moves in reasonable time.
A specific ASP module, utilized in the initial stage of the game, encodes the most famous opening moves known in the game's literature such as *Italian Game*, *Ruy Lopez*, *London System*, etc. 

The application, conceived as an [Apache Maven](https://maven.apache.org/) project, is primarily written in Java using [JavaFX](https://openjfx.io/) to realize the desktop GUI, and ASP for the reasoning modules integrated by the [EmbASP](https://github.com/DeMaCS-UNICAL/EmbASP) framework.
To compute the semantics of the ASP modules, the [DLV](https://www.dlvsystem.it/dlvsite/) logic-based solver is employed.

The project was realized in the context of the *Artificial Intelligence* course during the bachelor's degree in Computer Science.

![Human-Machine Gameplay](./figures/gameplay.png "Human-Machine Gameplay")


### Usage
Once cloned the git repository, the project can directly be built and run via Maven.
For a successful compilation, the EmbASP framework, provided as a *jar* external library inside the `lib/` directory, has to properly be installed as a Maven local repository.
To this end, at the root of the repository, please run:
```shell
mvn org.apache.maven.plugins:maven-install-plugin:2.5.2:install-file \
    -Dfile=lib/embasp_3.1.0.jar \
    -DgroupId=asp \
    -DartifactId=embasp \
    -Dversion=3.1.0 \
    -Dpackaging=jar \
    -DlocalRepositoryPath=lib
```

After the preliminary step above, the application can then be built and run by the following command:
```shell
mvn clean javafx:run
```
Maven will do the rest!



### References
[^1]: Gelfond andV, M. "Lifschitz. The stable model semantics for logic programming." R. Kowalski andK. Bowen, editors, LogicProgramming: Proc. of theFifth International Conference and Symposium. 1988.

[^2]: Gelfond, Michael, and Vladimir Lifschitz. "Classical negation in logic programs and disjunctive databases." New generation computing 9.3 (1991): 365-385.