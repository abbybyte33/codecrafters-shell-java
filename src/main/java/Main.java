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

                // type
                if (input.startsWith("type ")) {
                    String cmd = input.substring(5);

                    if (cmd.equals("echo") || cmd.equals("exit") || cmd.equals("type")) {
                        System.out.println(cmd + " is a shell builtin");
                    } else {
                        System.out.println(cmd + ": not found");
                    }

                    continue;
                }

                // invalid command
                System.err.println(input + ": command not found");
            }
        }
    }
}