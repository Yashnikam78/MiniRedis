package com.miniredis;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class MiniRedisClient {

     public static void main(String[] args)
     {
         try(
             Socket socket = new Socket("localhost", 6379);

             BufferedReader reader =
                     new BufferedReader(
                             new InputStreamReader(socket.getInputStream()));

             PrintWriter writer =
                     new PrintWriter(
                             socket.getOutputStream(), true
                     );
             Scanner scanner = new Scanner(System.in)
             ){
             System.out.println("Connected to MiniRedis!");
             System.out.println("Type commands. Type EXIT to quit.");

             while (true) {

                 System.out.print("miniredis> ");

                 String command = scanner.nextLine();

                 if ("EXIT".equalsIgnoreCase(command)) {
                     break;
                 }

                 writer.println(command);

                 String response = reader.readLine();

                 System.out.println(response);
             }

         } catch (IOException e){
             e.printStackTrace();

         }
     }
}
