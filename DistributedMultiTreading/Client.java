import java.io.*;
import java.net.*;
import java.util.Scanner;
// Client class
public class Client {
   public static void main(String[] args) {
       try (Socket socket = new Socket("localhost", 1234);
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            Scanner scanner = new Scanner(System.in)) {
String userInput;
while (true) {
    ConsoleStyle.printMenu();

    System.out.print("Enter choice: ");
    int choice = scanner.nextInt();
    scanner.nextLine();

    String request = "";

    switch (choice) {
        case 1:
            System.out.print("Enter User ID: ");
            int id = scanner.nextInt();
            scanner.nextLine();
            request = "GET_USER:" + id;
            break;

        case 2:
            request = "GET_ALL";
            break;

        case 3:
            request = "GET_COURSES";
            break;

        case 4:
            System.out.print("Enter User ID: ");
            int uid = scanner.nextInt();
            scanner.nextLine();
            request = "GET_ENROLL:" + uid;
            break;

        case 0:
            System.out.println("Exiting system...");
            return;

        default:
            System.out.println("Invalid choice!");
            continue;
    }

    out.println(request);

    // Styled response display
    ConsoleStyle.printHeader("SERVER RESPONSE");

    String response;
    while ((response = in.readLine()) != null) {
        if (response.equals("END")) break;
        System.out.println(response);
    }

    ConsoleStyle.printFooter();
}
       } catch (IOException e) {
           e.printStackTrace();
       }
   }
}