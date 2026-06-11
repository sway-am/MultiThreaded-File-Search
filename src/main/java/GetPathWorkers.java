import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

public class GetPathWorkers implements Runnable {

    private final PathQueue traversalQueue;
    private final Path baseDir;
    private final PathQueue sharedQueue;
    private final int workerCount;

    public GetPathWorkers(
            PathQueue sharedQueue,
            Path baseDir,
            int workerCount
    ) throws InterruptedException {

        this.baseDir = baseDir;
        this.sharedQueue = sharedQueue;
        this.workerCount = workerCount;

        this.traversalQueue = new PathQueue();
        this.traversalQueue.enqueue(baseDir);
    }

    @Override
    public void run() {

        try {

            while (!traversalQueue.isEmpty()) {

                Path current = traversalQueue.dequeue();

                if (Files.isDirectory(current)) {

                    try (Stream<Path> stream =
                                 Files.list(current)) {

                        for (Path path : stream.toList()) {
                            traversalQueue.enqueue(path);
                        }
                    }

                } else {

                    sharedQueue.enqueue(current);
                }
            }

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();
            return;

        } catch (IOException e) {

            System.err.println(
                    "Error accessing file: "
                            + e.getMessage()
            );
        }


        try {
            sharedQueue.stopWorkers(workerCount);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}