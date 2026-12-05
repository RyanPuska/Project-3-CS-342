# Anthony Alfaro and Ryan Puska
## Run the server JavaFX application
From this directory:
```bash
mvn clean compile exec:java -Dexec.mainClass=edu.uic.cs342.server.ServerApp
```

## Run the client JavaFX application
In a second terminal:
```bash
mvn compile exec:java -Dexec.mainClass=edu.uic.cs342.client.ClientApp
```

## Run client TestFX tests
```bash
mvn test
```
Because multiple worker threads may access this collection concurrently, students must implement an appropriate
thread-safety strategy. Acceptable approaches include:
• Synchronized methods or blocks.
• A suitable concurrent collection such as ConcurrentHashMap.
• Explicit locking mechanisms.
Students must explain their chosen strategy in the README. The solution must protect all operations that depend on
shared mutable state, not merely individual collection method calls. The server must also ensure that game sessions
belonging to different players do not interfere with one another.

18. Why are worker threads necessary in both applications?
19. How does the client prevent networking operations from blocking JavaFX?
20. How does the server manage multiple simultaneous clients?
21. Which server objects contain shared mutable state?
22. What thread-safety strategy was used for the client registry?
23. Why would an unprotected HashMap be unsafe?
24. How are unexpected client disconnections handled?
25. How were the TestFX tests designed to avoid dependence on unpredictable network behavior?