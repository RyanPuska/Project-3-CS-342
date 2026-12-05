package edu.uic.cs342.client;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TcpClient implements ServerConnection {
    private volatile Socket socket;
    private volatile PrintWriter out;
    private volatile BufferedReader in;
    private volatile ServerListener listener;
    private volatile boolean closing;
    private boolean lostReported;

    private final ExecutorService writer = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "client-writer");
        thread.setDaemon(true);
        return thread;
    });

    @Override
    public void setListener(ServerListener listener) {
        this.listener = listener;
    }

    @Override
    public void connect(String host, int port) throws IOException {
        Socket newSocket = new Socket();
        newSocket.connect(new InetSocketAddress(host, port), 3000);
        socket = newSocket;
        out = new PrintWriter(new OutputStreamWriter(newSocket.getOutputStream(), StandardCharsets.UTF_8), true);
        in = new BufferedReader(new InputStreamReader(newSocket.getInputStream(), StandardCharsets.UTF_8));
        synchronized (this) {
            closing = false;
            lostReported = false;
        }
        Thread reader = new Thread(this::listen, "client-reader");
        reader.setDaemon(true);
        reader.start();
    }

    @Override
    public void send(String message) {
        writer.submit(() -> {
            PrintWriter w = out;
            if (w == null) {
                return;
            }
            w.println(message);
            if (w.checkError()) {
                notifyLost();
            }
        });
    }

    private void listen() {
        BufferedReader reader = in;
        try {
            String line;
            while ((line = reader.readLine()) != null) {
                ServerListener l = listener;
                if (l != null) {
                    l.onMessage(line);
                }
            }
        } catch (IOException e) {
        }
        notifyLost();
    }

    private synchronized void notifyLost() {
        if (closing || lostReported) {
            return;
        }
        lostReported = true;
        ServerListener l = listener;
        if (l != null) {
            l.onConnectionLost();
        }
    }

    @Override
    public void close() {
        closing = true;
        writer.submit(() -> {
            try {
                Socket s = socket;
                if (s != null) {
                    s.close();
                }
            } catch (IOException e) {
            }
        });
    }
}