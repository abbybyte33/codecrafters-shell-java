import java.io.File;
import java.util.Arrays;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.print("$ ");

                String input = scanner.nextLine();

                if (input.equals("exit") || input.equals("exit 0")) {
                    break;
                }

                if (input.startsWith("echo ")) {
                    System.out.println(input.substring(5));
                    continue;
                }

                if (input.startsWith("type ")) {
                    String cmd = input.substring(5);

                    if (cmd.equals("echo") || cmd.equals("exit") || cmd.equals("type")) {
                        System.out.println(cmd + " is a shell builtin");
                    } else {
                        String executablePath = findExecutable(cmd);

                        if (executablePath != null) {
                            System.out.println(cmd + " is " + executablePath);
                        } else {
                            System.out.println(cmd + ": not found");
                        }
                    }

                    continue;
                }

                String[] parts = input.split(" ");
                String command = parts[0];

                String executablePath = findExecutable(command);

                if (executablePath != null) {
                    ProcessBuilder pb = new ProcessBuilder(Arrays.asList(parts));
                    Process process = pb.start();
                    process.getInputStream().transferTo(System.out);
                    process.waitFor();
                } else {
                    System.err.println(input + ": command not found");
                }
            }
        }
    }

    static String findExecutable(String command) {
        String[] paths = System.getenv("PATH").split(":");

        for (String path : paths) {
            File file = new File(path, command);

            if (file.exists() && file.canExecute()) {
                return file.getAbsolutePath();
            }
        }

        return null;
    }
}