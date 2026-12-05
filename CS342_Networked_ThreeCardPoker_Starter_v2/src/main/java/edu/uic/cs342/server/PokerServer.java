package edu.uic.cs342.server;
import java.io.*;
import java.net.*;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

/**
 * TODO: Implement the server using ServerSocket.
 * Keep networking independent of JavaFX controller code.
 */
public class PokerServer {
    private final int port;
    private AtomicInteger counter = new AtomicInteger(0);
    private volatile ServerSocket listener;
    private Consumer<String> logger;
    private final Consumer<List<String>> onClientsChanged;
    private ConcurrentHashMap<Integer, Socket> clients = new ConcurrentHashMap<>();
    //ServerController controller;
    public PokerServer(int port, Consumer<String> logger, Consumer<List<String>> onClientsChanged) {
        this.port = port;
        this.logger = logger;
        this.onClientsChanged = onClientsChanged;
    }
    public void start() {
        // TODO: Create ServerSocket and accept multiple clients.
        // TODO: Handle each accepted Socket on its own worker thread.
        // TODO: Track connected clients in a shared, thread-safe data structure.
        // TODO: Notify the controller when clients connect/disconnect.
        try{
        listener =  new ServerSocket(port);
        logger.accept(String.format("Listening on port %d", port));
            while (true) {
                Socket client = listener.accept(); // blocks until a client connects
                int id = counter.incrementAndGet();
                clients.put(id, client);
                Thread.startVirtualThread(new ClientHandler(client,id,this));
                logger.accept(String.format("Connected to server client %d", id));
                //controller.log("Client " + client.getInetAddress().getHostName() + " connected.");
                publishClients();
            }
        } catch (IOException e) {
            if(listener.isClosed())return;
        }
    }

    public void stop() throws IOException {
        // TODO: Close the listening socket and active client sockets.
        if (listener == null) {
            return;
        }
        listener.close();
        clients.forEach((s, client) -> {
            try {
                client.close();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        })
        ;
        clients.clear();
        publishClients();
    }
    public void removeClient(int id) {
        clients.remove(id);
        publishClients();
    }
   private void publishClients() {
        onClientsChanged.accept(clients.keySet().stream().sorted().map(id->"Client "+id).toList());
   }
    public int getPort() {
        return port;
    }
}
