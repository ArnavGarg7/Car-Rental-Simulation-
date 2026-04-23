package CarRentalSim.Threading;

import CarRentalSim.Customers.Customer;
import CarRentalSim.Store.RentalRecord;
import CarRentalSim.Store.Store;

import java.util.ArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Thread wrapper for Customer operations
 * Allows customers to operate concurrently
 */
public class CustomerThread extends Thread {
    private final Customer customer;
    private final Store store;
    private final AtomicBoolean running;
    private CountDownLatch returnBarrier;
    private CountDownLatch rentalBarrier;
    private volatile boolean storeOpen;

    public CustomerThread(Customer customer, Store store) {
        this.customer = customer;
        this.store = store;
        this.running = new AtomicBoolean(false);
        this.storeOpen = false;
        setName("CustomerThread-" + customer.getCustomerType());
    }

    /**
     * Set barriers for synchronization
     */
    public void setDayBarriers(CountDownLatch returnBarrier, CountDownLatch rentalBarrier) {
        this.returnBarrier = returnBarrier;
        this.rentalBarrier = rentalBarrier;
    }

    /**
     * Signal that store has opened
     */
    public void signalStoreOpen() {
        this.storeOpen = true;
        synchronized (this) {
            notifyAll();
        }
    }

    /**
     * Signal that store has closed
     */
    public void signalStoreClose() {
        this.storeOpen = false;
    }

    /**
     * Main thread loop
     */
    @Override
    public void run() {
        running.set(true);
        
        while (running.get()) {
            try {
                // Wait for store to open
                synchronized (this) {
                    while (!storeOpen && running.get()) {
                        wait(100);
                    }
                }

                if (!running.get()) break;

                // Process returns
                if (returnBarrier != null) {
                    processReturns();
                    returnBarrier.countDown();
                }

                // Process rentals
                if (rentalBarrier != null) {
                    processRentals();
                    rentalBarrier.countDown();
                }

                // Wait for next day
                synchronized (this) {
                    while (storeOpen && running.get()) {
                        wait(100);
                    }
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    /**
     * Process customer returns
     */
    private void processReturns() {
        ArrayList<RentalRecord> rentals = store.getCustomerRentals(customer);
        for (RentalRecord rentalRecord : rentals) {
            if (rentalRecord.getDaysLeft() == 0 && rentalRecord.isActive()) {
                store.returnCar(customer);
                break;
            }
        }
    }

    /**
     * Process customer rentals
     */
    private void processRentals() {
        // Customer-specific rental logic would go here
        // For now, we'll keep it simple and let the customer handle it
        customer.update();
    }

    /**
     * Shutdown the thread
     */
    public void shutdown() {
        running.set(false);
        synchronized (this) {
            notifyAll();
        }
        interrupt();
    }
}
