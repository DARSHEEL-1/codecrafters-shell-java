import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.Arrays;
import java.util.List;

public class Main {

    public static void main(String[] args) throws Exception {
        BufferedReader reader =
                new BufferedReader(new InputStreamReader(System.in));

        while (true) {
            System.out.print("$ ");
            System.out.flush();

            String line = reader.readLine();

            if (line == null) {
                break;
            }

            line = line.trim();

            if (line.isEmpty()) {
                continue;
            }

            if (line.equals("exit 0")) {
                break;
            }

            try {
                if (line.contains("|")) {
                    executePipeline(line);
                } else {
                    executeCommand(line);
                }
            } catch (Exception e) {
                System.err.println(e.getMessage());
            }
        }
    }

    private static void executePipeline(String line) throws Exception {
        String[] parts = line.split("\\|", 2);

        List<String> leftCmd = parseCommand(parts[0].trim());
        List<String> rightCmd = parseCommand(parts[1].trim());

        ProcessBuilder pb1 = new ProcessBuilder(leftCmd);
        ProcessBuilder pb2 = new ProcessBuilder(rightCmd);

        pb1.redirectError(ProcessBuilder.Redirect.INHERIT);
        pb2.redirectError(ProcessBuilder.Redirect.INHERIT);
        pb2.redirectOutput(ProcessBuilder.Redirect.INHERIT);

        List<Process> processes =
                ProcessBuilder.startPipeline(List.of(pb1, pb2));

        for (Process process : processes) {
            process.waitFor();
        }
    }

    private static void executeCommand(String line) throws Exception {
        List<String> command = parseCommand(line);

        Process process = new ProcessBuilder(command)
                .redirectInput(ProcessBuilder.Redirect.INHERIT)
                .redirectOutput(ProcessBuilder.Redirect.INHERIT)
                .redirectError(ProcessBuilder.Redirect.INHERIT)
                .start();

        process.waitFor();
    }

    private static List<String> parseCommand(String command) {
        return Arrays.stream(command.split("\\s+"))
                .filter(s -> !s.isEmpty())
                .toList();
    }
}