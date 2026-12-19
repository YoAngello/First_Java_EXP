import Potoci.Potoc1;
import Potoci.Potoc2;
// Я щас буду чисто на русском писать йоу
public class Main {
    public static void main(String[] args) {
        Thread thread1 = new Potoc1();
        Thread thread2 = new Thread(new Potoc2());

        thread1.start();
        thread2.start();
    }
}

