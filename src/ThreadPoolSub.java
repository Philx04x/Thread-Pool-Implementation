import java.util.concurrent.Flow.*;

public class ThreadPoolSub implements Runnable {

    private volatile ThreadPoolStates state;
    private volatile boolean isUpdated = false;

    public ThreadPoolSub(ThreadPoolStates state) {
        this.state = state;
    }

    @Override
    public void run() {

        while(!Thread.currentThread().isInterrupted()) {
          if(!isUpdated) {
              continue;
          }

          // Wenn state geupdated wurde, dann schauen inwiefern
          synchronized (this) {
                switch (state) {
                    // Interrupt für einen easy-kill
                    case DONE, ERROR -> Thread.currentThread().interrupt();
                    default -> {
                        try {
                            Thread.sleep(100);
                        } catch (InterruptedException e) {
                            System.out.println("[SUB] Failed to interrupt");
                        }
                    }
                }
          }
        }
    }

    // Hier wird der Thread geupdated über eine synchronize Function
    public synchronized void updateState(ThreadPoolStates update) {
        this.state = update;
        this.isUpdated = true;
    }
}
