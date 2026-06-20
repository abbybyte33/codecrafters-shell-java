import java.io.File;
import java.io.IOException;
import java.util.Scanner;

public class Main {

    static File currentDirectory = new File(System.getProperty("user.dir"));

    public static void main(String[] args) throws IOException {

        try (Scanner scanner = new Scanner(System.in)) {

            while (true) {

                System.out.print("$ ");

                if (!scanner.hasNextLine()) {
                    break;
                }

                String input = scanner.nextLine().trim();

                if (input.isEmpty()) {
                    continue;
                }

                String[] parts = input.split(" ", 2);
                String command = parts[0];

                if (command.equals("exit")) {

                    if (parts.length == 1 || (parts.length > 1 && parts[1].equals("0"))) {
                        break;
                    }

                } else if (command.equals("echo")) {

                    if (parts.length > 1) {
                        System.out.println(parts[1]);
                    } else {
                        System.out.println();
                    }

                } else if (command.equals("pwd")) {

                    System.out.println(currentDirectory.getCanonicalPath());

                } else if (command.equals("cd")) {

                    if (parts.length > 1) {

                        String path = parts[1];
                        File newDirectory = new File(path);

                        if (!newDirectory.isAbsolute()) {
                            newDirectory = new File(currentDirectory, path);
                        }

                        if (newDirectory.exists() && newDirectory.isDirectory()) {
                            currentDirectory = newDirectory.getCanonicalFile();
                        } else {
                            System.out.println("cd: " + path + ": No such file or directory");
                        }
                    }

                } else if (command.equals("type")) {

                    if (parts.length > 1) {

                        String arg = parts[1];

                        if (arg.equals("echo")
                                || arg.equals("exit")
                                || arg.equals("type")
                                || arg.equals("pwd")
                                || arg.equals("cd")) {

                            System.out.println(arg + " is a shell builtin");

                        } else {

                            File executable = findExecutable(arg);

                            if (executable != null) {
                                System.out.println(arg + " is " + executable.getAbsolutePath());
                            } else {
                                System.out.println(arg + ": not found");
                            }
                        }
                    }

                } else {

                    File executable = findExecutable(command);

                    if (executable != null) {

                        try {

                            ProcessBuilder pb = new ProcessBuilder(
                                    "/bin/sh",
                                    "-c",
                                    input
                            );

                            pb.directory(currentDirectory);
                            pb.inheritIO();

                            Process process = pb.start();
                            process.waitFor();

                        } catch (Exception e) {
                            System.err.println(command + ": command failed");
                        }

                    } else {

                        System.out.println(command + ": command not found");

                    }
                }
            }
        }
    }

    private static File findExecutable(String command) {

        String pathEnv = System.getenv("PATH");

        if (pathEnv == null) {
            return null;
        }

        for (String dir : pathEnv.split(File.pathSeparator)) {

            File file = new File(dir, command);

            if (file.exists() && file.canExecute()) {
                return file;
            }
        }

        return null;
    }
}