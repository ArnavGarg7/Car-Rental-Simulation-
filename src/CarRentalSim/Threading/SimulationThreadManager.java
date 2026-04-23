package CarRentalSim.Threading;

import CarRentalSim.Customers.Customer;
import CarRentalSim.Store.Store;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * SimulationThreadManager
 * Orchestrates all threads in the simulation with proper synchronization
 */
public class SimulationThreadManager {
    private final List<CustomerThread> customerThreads;
    private final ExecutorService managerExecutor;
    private final Store store;
    private CountDownLatch returnBarrier;
    private CountDownLatch rentalBarrier;

    public SimulationThreadManager(Store store) {
        this.store = store;
        this.customerThreads = new ArrayList<>();
        this.managerExecutor = Executors.newSingleThreadExecutor();
    }

    /**
     * Register a customer thread
     */
    public void registerCustomerThread(Customer customer) {
        CustomerThread thread = new CustomerThread(customer, store);
        customerThreads.add(thread);
    }

    /**
     * Start all customer threads
     */
    public void startAllThreads() {
        for (CustomerThread thread : customerThreads) {
            thread.start();
        }
        System.out.println("Started " + customerThreads.size() + " customer threads");
    }

    /**
     * Signal start of day - coordinate all activities
     */
    public void signalDayStart(int activeCustomers) {
        // Initialize barriers for this day
        returnBarrier = new CountDownLatch(activeCustomers);
        rentalBarrier = new CountDownLatch(activeCustomers);

        // Set barriers on all threads
        for (CustomerThread thread : customerThreads) {
            thread.setDayBarriers(returnBarrier, rentalBarrier);
        }

        // Signal store open to all threads
        for (CustomerThread thread : customerThreads) {
            thread.signalStoreOpen();
        }
    }

    /**
     * Wait for all returns to complete
     */
    public boolean waitForReturnsComplete(long timeout, TimeUnit unit) {
        try {
            return returnBarrier.await(timeout, unit);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    /**
     * Wait for all rentals to complete
     */
    public boolean waitForRentalsComplete(long timeout, TimeUnit unit) {
        try {
            return rentalBarrier.await(timeout, unit);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    /**
     * Signal end of day
     */
    public void signalDayEnd() {
        for (CustomerThread thread : customerThreads) {
            thread.signalStoreClose();
        }
    }

    /**
     * Shutdown all threads gracefully
     */
    public void shutdown() {
        System.out.println("Shutting down simulation threads...");
        
        // Shutdown customer threads
        for (CustomerThread thread : customerThreads) {
            thread.shutdown();
        }

        // Wait for threads to finish
        for (CustomerThread thread : customerThreads) {
            try {
                thread.join(1000);
            } catch (InterruptedException e) {
                thread.interrupt();
            }
        }

        // Shutdown manager
        managerExecutor.shutdown();
        try {
            if (!managerExecutor.awaitTermination(5, TimeUnit.SECONDS)) {
                managerExecutor.shutdownNow();
            }
        } catch (InterruptedException e) {
            managerExecutor.shutdownNow();
        }

        System.out.println("All threads shut down");
    }

    /**
     * Get thread statistics
     */
    public String getThreadStatistics() {
        long activeThreads = customerThreads.stream()
                .filter(Thread::isAlive)
                .count();
        
        return String.format("Customer Threads: %d total, %d active", 
                           customerThreads.size(), activeThreads);
    }
}
