package sclad;

import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ShoeWarehouse {
    public static List<Type> Types = List.of(
            Type.Nike, Type.Adidas, Type.Pupa, Type.Reebka, Type.treasure
    );

    private final Queue<Order> orders = new LinkedList<>();
    private final int capacity;
    private final ExecutorService fulfillmentExecutor;


    public ShoeWarehouse(int capacity, int fulfillmentThreads) {
        this.capacity = capacity;
        fulfillmentExecutor = Executors.newFixedThreadPool(fulfillmentThreads);
    }

    public synchronized void receiveOrder(Order order) throws InterruptedException {
        while (orders.size() >= capacity) {
            System.out.println("Склад полон. Поток отправки ждёт...");
            wait();
        }

        orders.add(order);
        System.out.println("Поступил заказ: " + order + " | На складе: " + orders.size());
        notifyAll();

        fulfillmentExecutor.submit(() -> {
            try {
                fulfillOrder();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
    }

    public synchronized Order fulfillOrder() throws InterruptedException {
        while (orders.isEmpty()) {
            wait();
        }

        Order order = orders.poll();
        System.out.println(Thread.currentThread().getName() + " выполнил заказ: " + order + " | Осталось: " + orders.size());
        notifyAll();
        return order;
    }

    // Метод для корректного закрытия пула склада после отправки всех заказов
    public void shutdown() throws InterruptedException {
        fulfillmentExecutor.shutdown();
        if (!fulfillmentExecutor.awaitTermination(1, TimeUnit.MINUTES)) {
            fulfillmentExecutor.shutdownNow();
        }
    }
}
