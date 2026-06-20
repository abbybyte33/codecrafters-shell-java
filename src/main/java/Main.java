import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.print("$ ");

                String input = scanner.nextLine();

                String[] parts = input.split(" ");

                if (parts[0].equals("exit")) {
                     break;
                }
                System.err.println(input + ": command not found");
            }
        }
    }
}