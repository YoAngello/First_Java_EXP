package Potoci;

public class Potoc1 extends Thread{
    @Override
    public void run() {
            for (int i = 0; i <=10; i +=2){
                System.out.println("Поток 1 : " + i);
            }
        }
    }
