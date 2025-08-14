import java.io.*;
import java.net.*;

public class MainServer {
    public static void main(String[] args) throws IOException {
        int port = 9000;
        ServerSocket serverSocket = new ServerSocket(port);
        System.out.println("Main Server running on port " + port);

        while (true) {
            Socket socket = serverSocket.accept();
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            BufferedWriter out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));

            // Read request line
            String line = in.readLine();
            System.out.println("Received request: " + line);
            while (!line.isEmpty()) {
                line = in.readLine();
            }

            // Read HTML content
            String html = new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("index.html")));

            // Send response
            out.write("HTTP/1.1 200 OK\r\n");
            out.write("Content-Type: text/html\r\n");
            out.write("Content-Length: " + html.length() + "\r\n");
            out.write("\r\n");
            out.write(html);
            out.flush();

            socket.close();
        }
    }
}
