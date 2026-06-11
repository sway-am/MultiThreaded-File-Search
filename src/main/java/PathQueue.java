import java.nio.file.Path;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class PathQueue {

    private final BlockingQueue<Path> queue;

    // Poison pill for stopping workers
    public static final Path POISON_PILL =
            Path.of("__STOP__");

    public PathQueue() {
        this.queue = new LinkedBlockingQueue<>();
    }

    public void enqueue(Path path) throws InterruptedException {
        queue.put(path);
    }

    public Path dequeue() throws InterruptedException {
        return queue.take();
    }

    public void stopWorkers(int workerCount)
            throws InterruptedException {

        for (int i = 0; i < workerCount; i++) {
            enqueue(POISON_PILL);
        }
    }

    public int size() {
        return queue.size();
    }

    @Override
    public String toString() {
        return queue.toString();
    }

    public boolean isEmpty() {
        return queue.isEmpty();
    }
}