import java.io.*;
import java.nio.charset.StandardCharsets;

/** Test-only owner: models Minecraft starting a service and then exiting. */
public final class OwnerProbe {
    public static void main(String[] args) throws Exception {
        Process service = new ProcessBuilder(args[0], args[1]).directory(new File(args[2]))
                .redirectError(new File(args[2], "owner-probe-service.err")).start();
        BufferedReader commands = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        String configuration = commands.readLine();
        try (Writer writer = new OutputStreamWriter(service.getOutputStream(), StandardCharsets.UTF_8)) {
            writer.write(configuration + "\n");
        }
        BufferedReader output = new BufferedReader(new InputStreamReader(service.getInputStream(), StandardCharsets.UTF_8));
        String line;
        while ((line = output.readLine()) != null) {
            if (line.startsWith("READY ")) {
                System.out.println("SERVICE_PID " + service.pid());
                System.out.println(line);
                System.out.flush();
                break;
            }
        }
        commands.readLine();
        System.exit(0);
    }
}
