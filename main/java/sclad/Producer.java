package sclad;

import java.util.Random;

public class Producer implements Runnable{
    private final ShoeWarehouse shoeWarehouse;
    private final int ordersCount;
    private final Random random = new Random();

    public Producer(ShoeWarehouse shoeWarehouse, int ordersCount) {
        this.shoeWarehouse = shoeWarehouse;
        this.ordersCount = ordersCount;
    }

    @Override
    public void run() {
        try {
            for (int i = 1; i <= ordersCount; i++) {
                // Выбираем случайный тип обуви из публичного статического списка склада
                Type randomType = ShoeWarehouse.Types.get(
                        random.nextInt(ShoeWarehouse.Types.size())
                );
                int randomQuantity = random.nextInt(10) + 1;

                Order order = new Order(i, randomType, randomQuantity);
                shoeWarehouse.receiveOrder(order);

                // Небольшая пауза для наглядности работы потоков
                Thread.sleep(100);
            }
            System.out.println("Producer завершил генерацию всех " + ordersCount + " заказов.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Producer был прерван.");
        }
    }
}
