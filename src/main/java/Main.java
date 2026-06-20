import java.io.File;
import java.io.IOException;
import java.util.*;

public class Main {

    static File currentDirectory = new File(System.getProperty("user.dir"));

    public static void main(String[] args) throws IOException {

        try (Scanner scanner = new Scanner(System.in)) {

            while (true) {

                System.out.print("$ ");

                if (!scanner.hasNextLine()) break;

                String input = scanner.nextLine().trim();
                if (input.isEmpty()) continue;

                List<String> tokens = tokenize(input);
                if (tokens.isEmpty()) continue;

                String command = tokens.get(0);

                // ---------------- EXIT ----------------
                if (command.equals("exit")) {
                    if (tokens.size() == 1 || tokens.get(1).equals("0")) {
                        break;
                    }
                }

                // ---------------- ECHO ----------------
                else if (command.equals("echo")) {

                    for (int i = 1; i < tokens.size(); i++) {
                        if (i > 1) System.out.print(" ");
                        System.out.print(tokens.get(i));
                    }
                    System.out.println();
                }

                // ---------------- PWD ----------------
                else if (command.equals("pwd")) {
                    System.out.println(currentDirectory.getCanonicalPath());
                }

                // ---------------- CD ----------------
                else if (command.equals("cd")) {

                    if (tokens.size() > 1) {

                        String original = tokens.get(1);
                        String path = original;

                        // HOME support
                        if (path.equals("~")) {
                            path = System.getenv("HOME");
                        } else if (path.startsWith("~/")) {
                            path = System.getenv("HOME") + path.substring(1);
                        }

                        File newDir;

                        if (path.startsWith("/")) {
                            newDir = new File(path);
                        } else {
                            newDir = new File(currentDirectory, path);
                        }

                        try {
                            newDir = newDir.getCanonicalFile();

                            if (newDir.exists() && newDir.isDirectory()) {
                                currentDirectory = newDir;
                            } else {
                                System.out.println("cd: " + original + ": No such file or directory");
                            }

                        } catch (Exception e) {
                            System.out.println("cd: " + original + ": No such file or directory");
                        }
                    }
                }

                // ---------------- TYPE (🔥 FIXED) ----------------
                else if (command.equals("type")) {

                    if (tokens.size() > 1) {

                        String arg = tokens.get(1);

                        if (arg.equals("echo")
                                || arg.equals("exit")
                                || arg.equals("type")
                                || arg.equals("pwd")
                                || arg.equals("cd")) {

                            System.out.println(arg + " is a shell builtin");

                        } else {

                            File exe = findExecutable(arg);

                            if (exe != null) {
                                System.out.println(arg + " is " + exe.getAbsolutePath());
                            } else {
                                System.out.println(arg + ": not found");
                            }
                        }
                    }
                }

                // ---------------- EXTERNAL COMMANDS ----------------
                else {

                    File exe = findExecutable(command);

                    if (exe != null) {

                        try {
                            ProcessBuilder pb = new ProcessBuilder(tokens);
                            pb.directory(currentDirectory);
                            pb.inheritIO();
                            pb.start().waitFor();
                        } catch (Exception e) {
                            System.out.println(command + ": command failed");
                        }

                    } else {
                        System.out.println(command + ": command not found");
                    }
                }
            }
        }
    }

    // ---------------- TOKENIZER (quotes) ----------------
    static List<String> tokenize(String input) {

        List<String> tokens = new ArrayList<>();
        StringBuilder cur = new StringBuilder();

        boolean inSingle = false;
        boolean inDouble = false;
        boolean escape = false;

        for (int i = 0; i < input.length(); i++) {

            char c = input.charAt(i);

            if (!inSingle && c == '\\' && !escape) {
                escape = true;
                continue;
            }

            if (escape) {
                cur.append(c);
                escape = false;
                continue;
            }

            if (c == '\'' && !inDouble) {
                inSingle = !inSingle;
                continue;
            }

            if (c == '"' && !inSingle) {
                inDouble = !inDouble;
                continue;
            }

            if (c == ' ' && !inSingle && !inDouble) {
                if (cur.length() > 0) {
                    tokens.add(cur.toString());
                    cur.setLength(0);
                }
                continue;
            }

            cur.append(c);
        }

        if (cur.length() > 0) {
            tokens.add(cur.toString());
        }

        return tokens;
    }

    // ---------------- FIND EXECUTABLE ----------------
    static File findExecutable(String command) {

        String pathEnv = System.getenv("PATH");
        if (pathEnv == null) return null;

        for (String dir : pathEnv.split(File.pathSeparator)) {

            File file = new File(dir, command);

            if (file.exists() && file.canExecute()) {
                return file;
            }
        }

        return null;
    }
}