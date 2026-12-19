package sclad;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class IscheMain {
    public static void main(String[] args) throws InterruptedException {
        int warehouseCapacity = 5;
        int totalOrders = 15; // n заказов

        ShoeWarehouse warehouse = new ShoeWarehouse(warehouseCapacity, 3);

        ExecutorService orderProducerExecutor = Executors.newFixedThreadPool(2);
        Random random = new Random();

        for (int i = 1; i <= totalOrders; i++) {
            final int orderId = i;
            Type randomType = ShoeWarehouse.Types.get(
                    random.nextInt(ShoeWarehouse.Types.size())
            );
            int randomQuantity = random.nextInt(10) + 1;
            Order order = new Order(orderId, randomType, randomQuantity);

            orderProducerExecutor.submit(() -> {
                try {
                    warehouse.receiveOrder(order);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }

        orderProducerExecutor.shutdown();
        if (!orderProducerExecutor.awaitTermination(1, TimeUnit.MINUTES)) {
            orderProducerExecutor.shutdownNow();
        }

        warehouse.shutdown();

        System.out.println("\nВсе " + totalOrders + " заказов отправлены и обработаны. Пулы завершены!");

    }

































































    //это кошмар
}
