import java.io.*;
import java.net.*;

public class ProxyServer {
    public static void main(String[] args) throws IOException {
        int proxyPort = 8888;
        ServerSocket proxySocket = new ServerSocket(proxyPort);
        System.out.println("Proxy Server running on port " + proxyPort);

        while (true) {
            Socket clientSocket = proxySocket.accept();
            new Thread(() -> handleClient(clientSocket)).start();
        }
    }

    public static void handleClient(Socket clientSocket) {
        try (
            BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            BufferedWriter out = new BufferedWriter(new OutputStreamWriter(clientSocket.getOutputStream()));
        ) {
            String requestLine = in.readLine();
            System.out.println("Proxy received: " + requestLine);

            if (requestLine == null || !requestLine.startsWith("GET")) {
                clientSocket.close();
                return;
            }

            // Skip headers
            String line;
            while (!(line = in.readLine()).isEmpty()) {}

            // Replace target with actual server
            Socket serverSocket = new Socket("localhost", 9000);
            BufferedWriter serverOut = new BufferedWriter(new OutputStreamWriter(serverSocket.getOutputStream()));
            BufferedReader serverIn = new BufferedReader(new InputStreamReader(serverSocket.getInputStream()));

            // Forward request
            serverOut.write("GET / HTTP/1.1\r\n");
            serverOut.write("Host: localhost\r\n");
            serverOut.write("\r\n");
            serverOut.flush();

            // Forward response to client
            String responseLine;
            while ((responseLine = serverIn.readLine()) != null) {
                out.write(responseLine + "\r\n");
                out.flush();
            }

            serverSocket.close();
            clientSocket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
