package com.miniredis;

import com.miniredis.command.CommandHandler;
import com.miniredis.storage.InMemoryStore;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class MiniRedisServer {

    private static final int PORT = 6379;

    public static void main(String[] args) {

        InMemoryStore store = new InMemoryStore();
        CommandHandler commandHandler = new CommandHandler(store);

        ExecutorService threadPool =
                Executors.newFixedThreadPool(10);

        Runtime.getRuntime().addShutdownHook(
                new Thread(threadPool::shutdown)
        );


        try (ServerSocket serverSocket = new ServerSocket(PORT)) {

            System.out.println("MiniRedis started on port: " + PORT);

            while (true) {

                Socket clientSocket = serverSocket.accept();

                System.out.println("Client connected");

                ClientHandler clientHandler =
                        new ClientHandler(clientSocket, commandHandler);

                threadPool.execute(clientHandler);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}