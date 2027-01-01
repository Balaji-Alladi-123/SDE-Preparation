package MultiThreading;

import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class ThreadSequencing {
    int currentNumber = 1;
    int totalThreads = 4;
    int maxNumber = 20;
    ReentrantLock  reentrantLock = new ReentrantLock();
    Condition condition = reentrantLock.newCondition();
    void sequencing(int threadId) {
        while(true) {
            reentrantLock.lock();
            try {
                while(currentNumber <= maxNumber && (currentNumber-1)%totalThreads +1 != threadId) {
                    condition.await();
                }

                if(currentNumber > maxNumber) {
                    condition.signalAll();
                    return;
                }
                System.out.println("Thread"+ threadId + "->" + currentNumber);
                currentNumber++;
                condition.signalAll();
            } catch (InterruptedException interruptedException) {
                Thread.currentThread().interrupt();
                return;
            } finally {
                reentrantLock.unlock();
            }
        }

    }

    public static void main(String[] args) {
        System.out.println("Thread Sequencing Initiating");
        ThreadSequencing threadSequencing = new ThreadSequencing();
        System.out.println("Enter the Threads:");
        Scanner sc = new Scanner(System.in);
        int threads = sc.nextInt();

        ExecutorService executorService = Executors.newFixedThreadPool(threads);
        try {
            for (int i = 1; i <= threads; i++) {
                final int threadId = i;
                executorService.submit(() -> threadSequencing.sequencing(threadId));
            }
        } finally {
            executorService.shutdown();
        }
    }
}
