package com.example.checkoutapp;

import java.util.*;

/**
 * Represents an individual Checkout Counter in the Supermarket.
 */
class Counter {
    private final int id;
    private int totalItemCount;
    private final Queue<Integer> customerQueue;

    public Counter(int id) {
        this.id = id;
        this.totalItemCount = 0;
        this.customerQueue = new LinkedList<>();
    }

    public void addCustomer(int items) {
        this.customerQueue.add(items);
        this.totalItemCount += items;
    }

    // NEW: Simulates scanning items over time
    public void tick(int itemsPerTick) {
        if (customerQueue.isEmpty()) return;

        int currentCustomerItems = customerQueue.poll();
        int remaining = currentCustomerItems - itemsPerTick;

        if (remaining > 0) {
            // Customer still has items, put them back at the front of their line
            ((LinkedList<Integer>) customerQueue).addFirst(remaining);
            totalItemCount -= itemsPerTick;
        } else {
            // Customer is finished!
            totalItemCount -= currentCustomerItems;
        }
    }

    public int getId() { return id; }
    public int getTotalItemCount() { return totalItemCount; }
    public int getCustomerCount() { return customerQueue.size(); }

    @Override
    public String toString() {
        return String.format("Counter #%d | Total Items: %-3d | Customers: %d", 
                             id, totalItemCount, customerQueue.size());
    }
}

/**
 * The Management System that dispatches customers to the best counter.
 */
class SupermarketManager {
    private final PriorityQueue<Counter> counterHeap;
    private final List<Counter> allCounters; // Helper list for easy access

    public SupermarketManager(int numberOfCounters) {
        this.counterHeap = new PriorityQueue<>(Comparator.comparingInt(Counter::getTotalItemCount));
        this.allCounters = new ArrayList<>();
        
        for (int i = 1; i <= numberOfCounters; i++) {
            Counter c = new Counter(i);
            counterHeap.add(c);
            allCounters.add(c);
        }
    }

    public void processNewCustomer(int items) {
        if (items <= 0) return;
        Counter bestCounter = counterHeap.poll();
        if (bestCounter != null) {
            bestCounter.addCustomer(items);
            counterHeap.add(bestCounter);
        }
    }

    // NEW: Processes items for all counters and refreshes the heap
    public void updateSimulation() {
        for (Counter c : allCounters) {
            c.tick(5); // Each counter scans 5 items per "tick"
        }
        // Re-build heap because item counts changed
        counterHeap.clear();
        counterHeap.addAll(allCounters);
    }

    public void displayCurrentStatus() {
        System.out.println("\n--- LIVE SUPERMARKET STATUS (Updating every 2s) ---");
        for (Counter c : allCounters) {
            System.out.println(c);
        }
        System.out.println("---------------------------------------------------\n");
    }
    
    public boolean hasWorkLeft() {
        return allCounters.stream().anyMatch(c -> c.getTotalItemCount() > 0);
    }
}

public class Main {
    public static void main(String[] args) throws InterruptedException {
        System.out.println("Initializing Supermarket Simulation...");
        SupermarketManager manager = new SupermarketManager(4);

        // Initial customers
        int[] simulationData = {12, 45, 8, 22, 15, 30, 5, 10};
        for (int items : simulationData) {
            manager.processNewCustomer(items);
        }

        // LIVE LOOP: This keeps running until all items are scanned
        while (manager.hasWorkLeft()) {
            manager.displayCurrentStatus();
            manager.updateSimulation();
            
            // Wait for 2 seconds before the next "tick"
            Thread.sleep(2000); 
        }

        System.out.println("All customers processed! Supermarket is closing.");
    }
}