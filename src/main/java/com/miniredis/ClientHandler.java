package com.miniredis;

import com.miniredis.command.CommandHandler;

import java.io.*;
import java.net.Socket;

public class ClientHandler implements Runnable {

    private final Socket clientSocket;
    private final CommandHandler commandHandler;

    public ClientHandler(Socket clientSocket, CommandHandler commandHandler) {
        this.clientSocket = clientSocket;
        this.commandHandler = commandHandler;
    }

    @Override
    public void run() {

        System.out.println(
                "Handling client: " + clientSocket.getRemoteSocketAddress()
        );

        try (
                BufferedReader reader =
                        new BufferedReader(
                                new InputStreamReader(
                                        clientSocket.getInputStream()
                                ));

                PrintWriter writer =
                        new PrintWriter(
                                clientSocket.getOutputStream(), true
                        )
        ) {

            String command;

            while ((command = reader.readLine()) != null) {

                System.out.println(
                        "Received from client: " + command
                );

                String response = commandHandler.handle(command);

                writer.println(response);
            }

        } catch (IOException e) {

            System.out.println(
                    "Client disconnected: " + clientSocket.getRemoteSocketAddress()
            );

        } finally {

            try {
                clientSocket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}