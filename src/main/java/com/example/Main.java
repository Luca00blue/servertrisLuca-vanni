package com.example;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Arrays;

public class Main {
    public static void main(String[] args) throws IOException {
        try (ServerSocket server = new ServerSocket(3000)) {
            System.out.println("Server in ascolto sulla porta 3000...");

            Socket G1 = server.accept();
            System.out.println("Giocatore 1 connesso");
            PrintWriter G1_out = new PrintWriter(G1.getOutputStream(), true);
            BufferedReader G1_in = new BufferedReader(new InputStreamReader(G1.getInputStream()));
            G1_out.println("WAIT");

            Socket G2 = server.accept();
            System.out.println("Giocatore 2 connesso");
            PrintWriter G2_out = new PrintWriter(G2.getOutputStream(), true);
            BufferedReader G2_in = new BufferedReader(new InputStreamReader(G2.getInputStream()));

            G1_out.println("READY");
            G2_out.println("READY");

            System.out.println("Entrambi i giocatori sono pronti. La partita può iniziare!");

            ArrayList<Integer> board = new ArrayList<>(Arrays.asList(0, 0, 0, 0, 0, 0, 0, 0, 0));
            boolean turnoG1 = true;
            boolean partita = true;

            PrintWriter player_out;
            BufferedReader player_in;
            PrintWriter opponent_out;
            BufferedReader opponent_in;
            while (partita) {
                if (turnoG1) {
                    player_out = G1_out;
                    player_in = G1_in;
                    opponent_out = G2_out;
                    opponent_in = G2_in;
                } else {
                    player_out = G2_out;
                    player_in = G2_in;
                    opponent_out = G1_out;
                    opponent_in = G1_in;
                }
                String mossa = player_in.readLine();
                int pos = Integer.parseInt(mossa);
                if (pos < 0 || pos > 8 || board.get(pos) != 0) {
                    player_out.println("KO");
                    continue;
                } else {
                    // se partita è vinta
                    // invio a player "W"
                    // invio a opponent l'array con L alla fine
                    if(vittoria(board))
                    {
                    player_out.println("W");
                    opponent_out.println(board + "L");
                    break;
                    }
                    //partita pareggiata
                    // invio a player "P"
                    // invio a opponent l'array con P alla fine

                    else if(vittoria(board) == false){
                        player_out.println("P");
                        opponent_out.println(board + "P");
                        break;
                    }
                    player_out.println("OK");
                    // altrimenti
                    // inserisco 1/2 nella posizione della board
                    // opponent_out.out.println("0,0,1,0,2,1,0,0,0,")
                    turnoG1 =!turnoG1;

                    if (turnoG1) {
                        board.set(pos, 1);
                        opponent_out.println(board);
                    }else{
                        board.set(pos, 2);
                        opponent_out.println(board);
                    }
                }
            }

        }
    }

    private static boolean vittoria(ArrayList<Integer> b) {
        int[][] win = {
                { 0, 1, 2 }, { 3, 4, 5 }, { 6, 7, 8 },
                { 0, 3, 6 }, { 1, 4, 7 }, { 2, 5, 8 },
                { 0, 4, 8 }, { 2, 4, 6 }
        };
        for (int[] c : win)
            if (b.get(c[0]) == b.get(c[1]) && b.get(c[1]) == b.get(c[2]))
                return true;
        return false;
    }
}
