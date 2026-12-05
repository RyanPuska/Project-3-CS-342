package edu.uic.cs342.server;

import edu.uic.cs342.server.game.Card;
import edu.uic.cs342.server.game.GameService;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final BufferedReader in;
    private final PrintWriter out;
    private final int id;
    private final PokerServer pokerServer;
    private final GameService game = new GameService();


    public ClientHandler(Socket socket, int id, PokerServer pokerServer) throws IOException {
        this.socket = socket;
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        this.out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
        this.id = id;
        this.pokerServer = pokerServer;
    }

    // TODO: Read newline-delimited messages from this client.
    // TODO: Interpret requests and invoke server-side game/session logic.
    // TODO: Send responses to this client.
    // TODO: Remove the client from the shared registry when the connection ends.
    @Override
    public void run() {
        try {
            String line;
            while ((line = in.readLine()) != null) {
                try {
                    if (!handleRequest(message.parse(line))) break;
                } catch (Exception e) {
                    out.println("ERROR|"+e.getMessage());
                }


            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }finally {
            pokerServer.removeClient(id);
        }

    }

    public String buildResponse() {
        return "";
    }


    private boolean handleRequest(message request) throws IOException {
        switch (request.action()) {
            case JOIN->{
                out.println("WELCOME|" +id);
                sendStateHelper();
            }
            case BET -> {
                game.placeWagers(request.ante(), request.pairPlus());
                game.deal();
                out.println("CARDS|" + cards(game.getPlayerHand()));
                sendStateHelper();
            }
            case PLAY, FOLD -> {
                game.storePlayerDecision(request.action() == Action.PLAY);
                int net = game.playerResult();
                out.println(String.join("|", "RESULT",
                        cards(game.showDealerHand()),
                        game.dealerHandName(),
                        String.valueOf(game.dealerQualified()),
                        game.playerHandName(),
                        game.getLastOutcome(),
                        String.valueOf(net),
                        String.valueOf(game.getTotalWinnings()),
                        String.valueOf(game.getLastPairPlusResult()),
                        String.valueOf(game.getLastAnteResult())));
            }
            case QUIT -> {
                out.println("GOODBYE");
                return false;
            }
            case NEW_ROUND -> {
                game.nextRound();
                sendStateHelper();
            }

        }
        return true;
    }

    private static String cards(List<Card> hand) {
        return hand.stream().map(Card::toString).collect(Collectors.joining(","));
    }

    private void sendStateHelper() {
        out.println("STATE|" + game.getPhase() + "|" + game.getTotalWinnings() + "|" + game.getCarriedAnte());
    }

}
