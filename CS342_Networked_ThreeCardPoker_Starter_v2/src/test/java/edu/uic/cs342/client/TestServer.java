package edu.uic.cs342.client;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

public class TestServer {
    public static void main(String[] args) throws IOException {
        try (ServerSocket server = new ServerSocket(5555)) {
            System.out.println("TestServer listening on 5555");
            while (true) {
                Socket socket = server.accept();
                new Thread(() -> handle(socket)).start();
            }
        }
    }

    private static void handle(Socket socket) {
        int total = 0;
        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {
            String line;
            while ((line = in.readLine()) != null) {
                System.out.println("got: " + line);
                if (line.startsWith("JOIN|")) {
                    out.println("WELCOME|101");
                } else if (line.startsWith("BET|")) {
                    int ante = Integer.parseInt(line.split("\\|")[1]);
                    if (ante < 5 || ante > 25) {
                        out.println("ERROR|Ante must be between 5 and 25");
                    } else {
                        out.println("CARDS|14S,14H,14C");
                        out.println("STATE|PLAY_FOLD|" + total + "|0");
                    }
                } else if (line.equals("PLAY")) {
                    total += 10;
                    out.println("RESULT|7C,2D,7D|Pair|true|Three of a Kind|WIN|10|" + total + "|0|10");
                } else if (line.equals("FOLD")) {
                    total -= 5;
                    out.println("RESULT|7C,2D,7D|Pair|true|Three of a Kind|FOLD|-5|" + total + "|0|-5");
                } else if (line.equals("NEW_ROUND")) {
                    out.println("STATE|BETTING|" + total + "|0");
                } else if (line.equals("QUIT")) {
                    out.println("GOODBYE");
                    break;
                }
            }
        } catch (IOException e) {
            // client went away
        }
    }
}