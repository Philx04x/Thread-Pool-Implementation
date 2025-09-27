import java.util.*;
import java.util.concurrent.*;

public class ThreadPool {
    private int size;
    private int currentSize;

    private ThreadFactory threads;
    private List<Runnable> queue;

    private ThreadPoolStates state;
    public Thread stateThread;
    private ThreadPoolSub sub;

    public ThreadPool(int size) {
        this.size = size;

        // Die Factory macht es einfacher Threads zu spawnen, weil man sich newThread()... sparen kann
        this.threads = Thread.ofVirtual().factory();
        this.queue = new ArrayList<>();

        this.state = ThreadPoolStates.IDLE;
        this.sub = new ThreadPoolSub(this.state);
        this.stateThread = Thread.ofVirtual().start(this.sub);
    }

    public void addTask(Runnable task) {
        if(currentSize == size) {
            System.out.println("[POOL] Pool is full, adding to queue");
            queue.add(task);

            return;
        }

        this.threads.newThread(() -> {
            // Füge den aktuellen Workload ein
            watchStates(1);

            task.run();

            // Entferne den Workload wieder
            watchStates(-1);

        }).start();

    }

    // Nutze das synchronized keyword damit nur ein Thread gleichzeitig drauf zugreifen kann
    private synchronized void watchStates(int delta) {
        this.currentSize += delta;

        if (currentSize >= size) {
            return;
        }


        if(this.queue.isEmpty() && currentSize == 0) {
            this.sub.updateState(ThreadPoolStates.DONE);
            System.out.println("[POOL] All jobs done");
            return;
        }

        if(this.queue.isEmpty()) {
            System.out.println("[POOL] No elements in queue left");
            return;
        }

        try {

            Runnable task = this.queue.getFirst();
            this.queue.removeFirst();

            addTask(task);

        } catch (NoSuchElementException error) {
            // hier muss das Skript dann fertig sein
            this.sub.updateState(ThreadPoolStates.ERROR);

            System.out.println("[POOL] Failed to get element out of queue");
        }

        this.sub.updateState(ThreadPoolStates.PROCESSING);

        System.out.println("[POOL] Added element from queue for execution");
    }
}
