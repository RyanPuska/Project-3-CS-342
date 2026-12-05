package edu.uic.cs342.server;

public record message(Action action,int ante,int pairPlus) {
    static message parse(String line){
        String[] parts = line.split("\\|");
        Action a = Action.valueOf(parts[0]);
        int ante = parts.length>1 && a == Action.BET? Integer.parseInt(parts[1]):0;
        int bet = parts.length>2 && a==Action.BET? Integer.parseInt(parts[2]):0;
        return new message(a,ante,bet);
    }
}
