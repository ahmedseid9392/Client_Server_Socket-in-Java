public class ConsoleStyle {

    public static void printHeader(String title) {
        System.out.println("\n========================================");
        System.out.printf("         %s%n", title.toUpperCase());
        System.out.println("========================================");
    }

    public static void printFooter() {
        System.out.println("========================================\n");
    }

    public static void printDivider() {
        System.out.println("----------------------------------------");
    }

    public static void printKeyValue(String key, String value) {
        System.out.printf("%-15s : %s%n", key, value);
    }

    public static void printMenu() {
        printHeader("CLIENT MENU");
        System.out.println("1. Get User by ID");
        System.out.println("2. Get All Users");
        System.out.println("3. Get All Courses");
        System.out.println("4. Get User Enrollments");
        System.out.println("0. Exit");
        printFooter();
    }
}