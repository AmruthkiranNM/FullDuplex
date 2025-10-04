package Fullduplex;

import java.io.*;
import java.net.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FullDuplexServer {
    private static final int PORT = 5000;

    public static void main(String[] args) {
        ExecutorService pool = Executors.newCachedThreadPool();
        System.out.println("Server starting on port " + PORT + "...");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Waiting for a client to connect...");
            try (Socket client = serverSocket.accept()) {
                System.out.println("Client connected: " + client.getRemoteSocketAddress());

                // Create reader/writer for the socket
                BufferedReader socketIn = new BufferedReader(new InputStreamReader(client.getInputStream()));
                PrintWriter socketOut = new PrintWriter(client.getOutputStream(), true);

                // Thread to read from socket and print to server console
                Runnable readFromClient = () -> {
                    try {
                        String line;
                        while ((line = socketIn.readLine()) != null) {
                            System.out.println("[Client] " + line);
                            if ("exit".equalsIgnoreCase(line.trim())) {
                                System.out.println("Client requested exit.");
                                break;
                            }
                        }
                    } catch (IOException e) {
                        System.out.println("Connection closed or error reading from client: " + e.getMessage());
                    }
                };

                // Thread to read from server console and send to client
                Runnable writeToClient = () -> {
                    try (BufferedReader console = new BufferedReader(new InputStreamReader(System.in))) {
                        String line;
                        while ((line = console.readLine()) != null) {
                            socketOut.println(line);
                            if ("exit".equalsIgnoreCase(line.trim())) {
                                System.out.println("Server requested exit.");
                                break;
                            }
                        }
                    } catch (IOException e) {
                        System.out.println("Error reading server console: " + e.getMessage());
                    }
                };

                // Run both threads
                pool.execute(readFromClient);
                pool.execute(writeToClient);

                // Wait until both threads have a chance to finish (simple)
                // Keep server main thread alive while the connection is open
                while (!client.isClosed() && !Thread.currentThread().isInterrupted()) {
                    try { Thread.sleep(200); } catch (InterruptedException ignored) { break; }
                }
            }
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        } finally {
            pool.shutdownNow();
            System.out.println("Server stopped.");
        }
    }
}

