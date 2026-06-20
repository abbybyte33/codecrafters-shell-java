import java.io.*;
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

                // ---------------- HANDLE REDIRECTION ----------------
                String outputFile = null;

                if (input.contains(">")) {
                    String[] parts = input.split(">", 2);
                    input = parts[0].trim();
                    outputFile = parts[1].trim();
                }

                List<String> tokens = tokenize(input);
                if (tokens.isEmpty()) continue;

                String command = tokens.get(0);

                StringBuilder output = new StringBuilder();

                // ---------------- BUILTINS ----------------

                if (command.equals("exit")) {
                    if (tokens.size() == 1 || tokens.get(1).equals("0")) {
                        break;
                    }
                }

                else if (command.equals("echo")) {
                    for (int i = 1; i < tokens.size(); i++) {
                        if (i > 1) output.append(" ");
                        output.append(tokens.get(i));
                    }
                }

                else if (command.equals("pwd")) {
                    output.append(currentDirectory.getCanonicalPath());
                }

                else if (command.equals("cd")) {

                    if (tokens.size() > 1) {

                        String path = tokens.get(1);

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
                                output.append("cd: " + tokens.get(1) + ": No such file or directory");
                            }

                        } catch (Exception e) {
                            output.append("cd: " + tokens.get(1) + ": No such file or directory");
                        }
                    }
                }

                else if (command.equals("type")) {

                    String arg = tokens.get(1);

                    if (isBuiltin(arg)) {
                        output.append(arg).append(" is a shell builtin");
                    } else {
                        File exe = findExecutable(arg);
                        if (exe != null) {
                            output.append(arg).append(" is ").append(exe.getAbsolutePath());
                        } else {
                            output.append(arg).append(": not found");
                        }
                    }
                }

                // ---------------- EXTERNAL COMMANDS ----------------
                else {

                    File exe = findExecutable(command);

                    if (exe == null) {
                        output.append(command).append(": command not found");
                    } else {

                        try {

                            List<String> cmd = new ArrayList<>();
                            cmd.add(exe.getAbsolutePath());
                            cmd.addAll(tokens.subList(1, tokens.size()));

                            ProcessBuilder pb = new ProcessBuilder(cmd);
                            pb.directory(currentDirectory);

                            if (outputFile == null) {
                                pb.inheritIO();
                                Process p = pb.start();
                                p.waitFor();
                                continue;
                            } else {
                                Process p = pb.start();

                                BufferedReader reader =
                                        new BufferedReader(new InputStreamReader(p.getInputStream()));

                                String line;
                                while ((line = reader.readLine()) != null) {
                                    output.append(line).append("\n");
                                }

                                p.waitFor();
                            }

                        } catch (Exception e) {
                            output.append(command).append(": command failed");
                        }
                    }
                }

                // ---------------- WRITE OUTPUT ----------------
                if (outputFile != null) {
                    try (FileWriter fw = new FileWriter(outputFile)) {
                        fw.write(output.toString());
                    }
                } else {
                    if (!output.isEmpty()) {
                        System.out.println(output.toString());
                    }
                }
            }
        }
    }

    // ---------------- TOKENIZER ----------------
    static List<String> tokenize(String input) {

        List<String> tokens = new ArrayList<>();
        StringBuilder cur = new StringBuilder();

        boolean inSingle = false;
        boolean inDouble = false;
        boolean escape = false;

        for (char c : input.toCharArray()) {

            if (!inSingle && !inDouble && c == '\\' && !escape) {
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
            } else {
                cur.append(c);
            }
        }

        if (cur.length() > 0) tokens.add(cur.toString());

        return tokens;
    }

    static boolean isBuiltin(String cmd) {
        return cmd.equals("echo") || cmd.equals("exit")
                || cmd.equals("pwd") || cmd.equals("cd") || cmd.equals("type");
    }

    static File findExecutable(String cmd) {

        String path = System.getenv("PATH");
        if (path == null) return null;

        for (String dir : path.split(File.pathSeparator)) {
            File f = new File(dir, cmd);
            if (f.exists() && f.canExecute()) return f;
        }

        return null;
    }
}