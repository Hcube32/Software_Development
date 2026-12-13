import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

class hw5{

static class OrderQueue {

    private final BlockingQueue<Long> queue = new LinkedBlockingQueue<>();    
    public static final long POISON_PILL = Long.MIN_VALUE;

    public void submit(long orderId) {queue.offer(orderId);}

    public Long take() throws InterruptedException {return queue.take();}

    public void shutdown() {queue.offer(POISON_PILL);}
}

static  class OrderWorker implements Runnable {
    private final String name;
    private final OrderQueue queue;
    private final AtomicInteger processed;

    public OrderWorker(String name, OrderQueue queue, AtomicInteger processed) {
        this.name = name;
        this.queue = queue;
        this.processed = processed;
    }

    @Override
    public void run() {
        while (true) {
            try {
                Long orderId = queue.take();
                if (orderId == OrderQueue.POISON_PILL) {
                    queue.submit(OrderQueue.POISON_PILL);
                    break;
                }
                processed.incrementAndGet();
                System.out.println("[" + name + "] обработан заказ " + orderId);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}

    public static void main(String[] args) throws InterruptedException {
        OrderQueue queue = new OrderQueue();
        AtomicInteger processed = new AtomicInteger(0);

        ExecutorService pool = Executors.newFixedThreadPool(3);

        for (int i = 1; i <= 3; i++) {
            pool.submit(new OrderWorker("worker-" + i, queue, processed));
        }

        for (long orderId = 1; orderId <= 6; orderId++) {
            queue.submit(orderId);
        }

        queue.shutdown(); // poison pill
        pool.shutdown();
        pool.awaitTermination(5, TimeUnit.SECONDS);
        System.out.println("Итого обработано: " + processed.get());
    }
}