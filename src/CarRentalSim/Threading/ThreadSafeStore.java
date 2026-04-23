package CarRentalSim.Threading;

import CarRentalSim.Cars.Car;
import CarRentalSim.Cars.Decorators.CarDecorator;
import CarRentalSim.Customers.Customer;
import CarRentalSim.Store.RentalRecord;
import CarRentalSim.Store.Store;

import java.util.ArrayList;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Thread-safe wrapper for Store operations
 * Manages concurrent rental and return requests
 */
public class ThreadSafeStore extends Store {
    private final ExecutorService rentalExecutor;
    private final ConcurrentLinkedQueue<RentalRecord> concurrentRentalRecords;
    private final AtomicInteger dailyRentalsProcessed;
    private final AtomicInteger dailyReturnsProcessed;
    private CountDownLatch returnsLatch;
    private CountDownLatch rentalsLatch;
    
    public ThreadSafeStore() {
        super();
        this.rentalExecutor = Executors.newFixedThreadPool(4);
        this.concurrentRentalRecords = new ConcurrentLinkedQueue<>();
        this.dailyRentalsProcessed = new AtomicInteger(0);
        this.dailyReturnsProcessed = new AtomicInteger(0);
    }

    /**
     * Initialize latches for a new day
     */
    public void initializeDayLatches(int expectedReturns, int expectedRentals) {
        this.returnsLatch = new CountDownLatch(expectedReturns);
        this.rentalsLatch = new CountDownLatch(expectedRentals);
        this.dailyRentalsProcessed.set(0);
        this.dailyReturnsProcessed.set(0);
    }

    /**
     * Submit a rental request for async processing
     */
    public Future<Boolean> submitRentalRequest(Customer customer, int duration, 
                                                ArrayList<String> licensePlates, 
                                                ArrayList<Class<? extends CarDecorator>> extras) {
        return rentalExecutor.submit(() -> {
            try {
                synchronized (this) {
                    super.rentCar(customer, duration, licensePlates, extras);
                }
                dailyRentalsProcessed.incrementAndGet();
                if (rentalsLatch != null) {
                    rentalsLatch.countDown();
                }
                return true;
            } catch (Exception e) {
                System.err.println("Error processing rental: " + e.getMessage());
                return false;
            }
        });
    }

    /**
     * Submit a return request for async processing
     */
    public Future<Boolean> submitReturnRequest(Customer customer) {
        return rentalExecutor.submit(() -> {
            try {
                synchronized (this) {
                    super.returnCar(customer);
                }
                dailyReturnsProcessed.incrementAndGet();
                if (returnsLatch != null) {
                    returnsLatch.countDown();
                }
                return true;
            } catch (Exception e) {
                System.err.println("Error processing return: " + e.getMessage());
                return false;
            }
        });
    }

    /**
     * Wait for all returns to complete
     */
    public boolean waitForReturns(long timeout, TimeUnit unit) throws InterruptedException {
        if (returnsLatch == null) return true;
        return returnsLatch.await(timeout, unit);
    }

    /**
     * Wait for all rentals to complete
     */
    public boolean waitForRentals(long timeout, TimeUnit unit) throws InterruptedException {
        if (rentalsLatch == null) return true;
        return rentalsLatch.await(timeout, unit);
    }

    /**
     * Get statistics
     */
    public int getDailyRentalsProcessed() {
        return dailyRentalsProcessed.get();
    }

    public int getDailyReturnsProcessed() {
        return dailyReturnsProcessed.get();
    }

    /**
     * Shutdown thread pool
     */
    public void shutdown() {
        rentalExecutor.shutdown();
        try {
            if (!rentalExecutor.awaitTermination(60, TimeUnit.SECONDS)) {
                rentalExecutor.shutdownNow();
            }
        } catch (InterruptedException e) {
            rentalExecutor.shutdownNow();
        }
    }
}
