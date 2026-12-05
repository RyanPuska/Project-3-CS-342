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
    Since both of the application utilize a FXML files to showcase their functionality, if we did not have worker threads to split up the work we would encounter cases where our UI would "Freeze" due to the main Application blocking in instances in which we encounter heavy work. Thus, worker threads are necessary in order to avoid the "Freeze" conflict and allow for seemless user interactivity.
19. How does the client prevent networking operations from blocking JavaFX?
The client never performs any of the networking operations on the Java Application thread. Instead, we delegate this work to our virtual threads in order to avoid blocking from occuring.
20. How does the server manage multiple simultaneous clients?
Through the utilization of a ConcurrentHashMap in which is thread safe as stated in Java Documentation, we are able to give a Key=ID which is an AtomicInteger to ensure thread safeness followed by a client thread which acts as the thread for the client. We can remove a client by simpling removing their instance utilizing their Key and the ID naturally increments as we get more clients.
21. Which server objects contain shared mutable state?
The main server objects shared are Concurrent HashMap and our ID both of which were designed to be threadsafe in order to avoid thread interference with each other. The threads utilize these variables in order to be able to reference their own sockets.
22. What thread-safety strategy was used for the client registry?
The utilization of a Thread-safe hashmap followed by a Thread-safe ID was utilized so threads dont begin to interfere with each others data.
23. Why would an unprotected HashMap be unsafe?
There could be instances in which two threads overwrite each others works leading to cases in which it could possibly be hard for us to debug and or not understand why we are getting certain results. And overall just doesnt work for correct implementation.
24. How are unexpected client disconnections handled?
    The clientHandler is constantly reading for client input in a loop so when the client disconnects through QUIT it returns false for that switch case terminating our loop. When it is unexpected our Exceptions handle this as they throw an error. We also have a finally clause to always ensure clients are removed from our registry and not dependent on quit.
25. How were the TestFX tests designed to avoid dependence on unpredictable network behavior?
Through a mock provider we dont need and should not utilize a live network since it could cause unpredictable behavior. Thus it was essential for us to mock a network so we would not have to worry about it and focus on the implementation of our logic.
