import java.io.*;
import java.net.*;

public class EmployeeClient {
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 8888;
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private BufferedReader userInput;
    private boolean connected;
    
    public EmployeeClient() {
        userInput = new BufferedReader(new InputStreamReader(System.in));
        connected = false;
    }
    
    public void connect() {
        try {
            System.out.println("\n┌────────────────────────────────────────┐");
            System.out.println("│   Connecting to Employee Server...    │");
            System.out.println("└────────────────────────────────────────┘");
            
            socket = new Socket(SERVER_HOST, SERVER_PORT);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);
            
            connected = true;
            System.out.println("✓ Connected to server at " + SERVER_HOST + ":" + SERVER_PORT);
            
            // Start response listener thread
            Thread responseListener = new Thread(() -> {
                try {
                    String response;
                    while ((response = in.readLine()) != null) {
                        // Handle different response types
                        if (response.startsWith("WELCOME:")) {
                            System.out.println("\n" + response.substring(8));
                        }
                        else if (response.startsWith("ASK_ID:")) {
                            System.out.print(response.substring(7));
                        }
                        else if (response.startsWith("ASK_DEPT:")) {
                            System.out.print(response.substring(9));
                        }
                        else if (response.startsWith("ASK_SALARY:")) {
                            System.out.print(response.substring(11));
                        }
                        else if (response.startsWith("EXIT:")) {
                            System.out.println(response.substring(5));
                            connected = false;
                            System.exit(0);
                        }
                        else {
                            // Print any other response
                            System.out.println(response);
                        }
                    }
                } catch (IOException e) {
                    if (connected) {
                        System.out.println("\n✗ Connection lost to server");
                        System.exit(0);
                    }
                }
            });
            responseListener.start();
            
            // Main input loop - just read and send to server
            String userCommand;
            while (connected && (userCommand = userInput.readLine()) != null) {
                out.println(userCommand);
            }
            
        } catch (ConnectException e) {
            System.err.println("\n✗ Connection refused!");
            System.err.println("Make sure the server is running on " + SERVER_HOST + ":" + SERVER_PORT);
            System.err.println("\nTo start the server:");
            System.err.println("1. Open a new terminal");
            System.err.println("2. Run: java -cp \"bin;lib\\mysql-connector-java-8.0.33.jar\" EmployeeServer");
        } catch (IOException e) {
            System.err.println("\n✗ Error: " + e.getMessage());
        } finally {
            disconnect();
        }
    }
    
    public void disconnect() {
        connected = false;
        try {
            if (userInput != null) userInput.close();
            if (out != null) out.close();
            if (in != null) in.close();
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException e) {
            System.err.println("Error during disconnect: " + e.getMessage());
        }
    }
    
    public static void main(String[] args) {
        EmployeeClient client = new EmployeeClient();
        client.connect();
    }
}