package sclad;

public class Consumer implements Runnable{
    private final int ordersPerConsumer = 5;
    private final ShoeWarehouse shoeWarehouse;

    public Consumer(ShoeWarehouse shoeWarehouse) {
        this.shoeWarehouse = shoeWarehouse;
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < ordersPerConsumer; i++) {
                shoeWarehouse.fulfillOrder();

                    // Делаем обработку чуть медленнее генерации, чтобы очередь успевала заполняться
                Thread.sleep(250);
            }
            System.out.println(Thread.currentThread().getName() + " выполнил свою норму (5 заказов) и завершил работу.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println(Thread.currentThread().getName() + " был прерван.");
        }
    }
}
