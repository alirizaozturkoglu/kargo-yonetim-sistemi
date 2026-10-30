package kargo;

import java.util.Scanner;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        final KargoServisi servis = new KargoServisi();
        final KargoGorevlisi gorevli = new KargoGorevlisi("Ali Kaya", "05550000000", "G001", "1234");

        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println("Hangi arayüzle açılsın?");
            System.out.println("1) Konsol");
            System.out.println("2) Pencere (Swing)");           
            System.out.print("Seçim: ");
            String secim = scanner.nextLine().trim();

            if (secim.equals("1")) {
                new Konsol(servis, servis, gorevli).baslat();
                break;
            } else if (secim.equals("2")) {
                SwingUtilities.invokeLater(() -> new SwingArayuz(servis, servis, gorevli).setVisible(true));
                break;
            
            } else {
                System.out.println("Geçersiz seçim.\n");
            }
        }
    }
}