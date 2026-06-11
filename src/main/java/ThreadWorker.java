import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ThreadWorker implements Runnable {

    private final String target;
    private final PathQueue sharedQueue;

    public ThreadWorker(String target, PathQueue queue) {
        this.target = target;
        this.sharedQueue = queue;
    }

    @Override
    public void run() {

        try {

            while (true) {

                Path path = sharedQueue.dequeue();

                if (path.equals(PathQueue.POISON_PILL)) {
                    break;
                }

                findInFile(path);
            }

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();
        }
    }

    private void findInFile(Path path) {

        try (BufferedReader br =
                     Files.newBufferedReader(path)) {

            String line;
            int lineNumber = 1;

            while ((line = br.readLine()) != null) {

                if (line.contains(target)) {

                    System.out.println(
                            path + ":" +
                                    lineNumber + " " +
                                    line
                    );
                }

                lineNumber++;
            }

        } catch (IOException e) {

            System.err.println(
                    "Could not read file: "
                            + path
            );
        }
    }
}