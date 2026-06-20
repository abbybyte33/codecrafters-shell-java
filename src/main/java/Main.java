import java.io.File;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.print("$ ");

                String input = scanner.nextLine();

                // exit
                if (input.equals("exit") || input.equals("exit 0")) {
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
                        String pathEnv = System.getenv("PATH");
                        String[] paths = pathEnv.split(":");

                        String executablePath = null;

                        for (String path : paths) {
                            File file = new File(path, cmd);
                            if (file.exists() && file.canExecute()) {
                                executablePath = file.getAbsolutePath();
                                break;
                            }
                        }

                        if (executablePath != null) {
                            System.out.println(cmd + " is " + executablePath);
                        } else {
                            System.out.println(cmd + ": not found");
                        }
                    }

                    continue;
                }

                System.err.println(input + ": command not found");
            }
        }
    }
}