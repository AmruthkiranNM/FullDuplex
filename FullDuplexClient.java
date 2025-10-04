package Fullduplex;

import java.io.*;
import java.net.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FullDuplexClient {
    private static final String SERVER_HOST = "127.0.0.1"; // or server IP
    private static final int SERVER_PORT = 5000;

    public static void main(String[] args) {
        ExecutorService pool = Executors.newCachedThreadPool();
        System.out.println("Connecting to server " + SERVER_HOST + ":" + SERVER_PORT + "...");

        try (Socket socket = new Socket(SERVER_HOST, SERVER_PORT)) {
            System.out.println("Connected to server: " + socket.getRemoteSocketAddress());

            BufferedReader socketIn = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter socketOut = new PrintWriter(socket.getOutputStream(), true);

            // Thread to read from server and print
            Runnable readFromServer = () -> {
                try {
                    String line;
                    while ((line = socketIn.readLine()) != null) {
                        System.out.println("[Server] " + line);
                        if ("exit".equalsIgnoreCase(line.trim())) {
                            System.out.println("Server requested exit.");
                            break;
                        }
                    }
                } catch (IOException e) {
                    System.out.println("Connection closed or error reading from server: " + e.getMessage());
                }
            };

            // Thread to read from client console and send to server
            Runnable writeToServer = () -> {
                try (BufferedReader console = new BufferedReader(new InputStreamReader(System.in))) {
                    String line;
                    while ((line = console.readLine()) != null) {
                        socketOut.println(line);
                        if ("exit".equalsIgnoreCase(line.trim())) {
                            System.out.println("Client requested exit.");
                            break;
                        }
                    }
                } catch (IOException e) {
                    System.out.println("Error reading client console: " + e.getMessage());
                }
            };

            pool.execute(readFromServer);
            pool.execute(writeToServer);

            // Keep the main thread alive while socket open
            while (!socket.isClosed() && !Thread.currentThread().isInterrupted()) {
                try { Thread.sleep(200); } catch (InterruptedException ignored) { break; }
            }
        } catch (IOException e) {
            System.err.println("Client error: " + e.getMessage());
        } finally {
            pool.shutdownNow();
            System.out.println("Client stopped.");
        }
    }
}

