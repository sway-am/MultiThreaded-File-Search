import java.nio.file.Path;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
//Swayam Mohanty
public class Main {

    public static void main(String[] args)
            throws InterruptedException {

        String keyword = "claude";

        Path baseDir = Path.of(
                "/home/mohan/notes/"
        );

        int workerCount = Runtime.getRuntime().availableProcessors();

        PathQueue sharedQueue = new PathQueue();

        ExecutorService executor = Executors.newFixedThreadPool( workerCount + 1);


        executor.submit( new GetPathWorkers(
                        sharedQueue,
                        baseDir,
                        workerCount
                )
        );

        // Start workers
        for (int i = 0;
             i < workerCount;
             i++) {

            executor.submit(
                    new ThreadWorker(
                            keyword,
                            sharedQueue
                    )
            );
        }

        executor.shutdown();

        boolean finished =
                executor.awaitTermination(
                        5,
                        TimeUnit.MINUTES
                );

        if (!finished) {
            System.out.println(
                    "Search timed out."
            );
        } else {
            System.out.println(
                    "Search complete."
            );
        }
    }
}