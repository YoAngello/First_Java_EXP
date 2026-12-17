import dip.EmailSender;
import dip.NotificationService;
import dip.SmsSender;
import isp.OldPrinter;
import isp.Printer;
import lsp.Bird;
import lsp.Penguin;
import lsp.Sparrow;
import ocp.*;
import srp.ReportManager;

import java.util.List;

public class Main {
    public static void main(String[] args) {

        // ---------- S ----------
        List<Integer> data = List.of(10, 20, 30, 40, 50);

        ReportManager reportManager = new ReportManager();
        reportManager.generateReport(data);

        // ---------- O ----------
        DiscountCalculator calculator = new DiscountCalculator();

        System.out.println("Regular: " + calculator.calculateDiscount(new RegularDiscount(), 1000));
        System.out.println("VIP: " + calculator.calculateDiscount(new VipDiscount(), 1000));
        System.out.println("Super VIP: " + calculator.calculateDiscount(new SuperVipDiscount(), 1000));

        // ---------- L ----------
        displayBird(new Sparrow());
        displayBird(new Penguin());     // Здесь будет исключение(пока хз)

        // ---------- I ----------
        Printer printer = new OldPrinter();
        printer.print("Отчёт за неделю");

        // ---------- D ----------
        NotificationService emailNotification = new NotificationService(new EmailSender());
        emailNotification.send("Привет по почте!");

        NotificationService smsNotification = new NotificationService(new SmsSender());
        smsNotification.send("Привет по SMS!");
    }

    public static void displayBird(Bird bird) {
        bird.eat();
        //bird.fly();
        //не все берды летают а не называть их птицами нельзя
    }
}
