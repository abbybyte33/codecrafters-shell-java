import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.print("$ ");

                String input = scanner.nextLine();

                // exit
                if (input.startsWith("exit")) {
                    break;
                }

                // echo
                if (input.startsWith("echo ")) {
                    System.out.println(input.substring(5));
                    continue;
                }

                // invalid command
                System.err.println(input + ": command not found");
            }
        }
    }
}