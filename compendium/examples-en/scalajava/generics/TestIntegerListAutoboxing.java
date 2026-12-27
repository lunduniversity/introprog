import java.util.ArrayList;
import java.util.Scanner;

public class TestIntegerListAutoboxing {
    public static void main(String[] args) {
        ArrayList<Integer> list = new ArrayList<Integer>();
        Scanner scan = new Scanner(System.in);
        System.out.println("Write integers with a space between them. End with <CTRL+D>");
        while (scan.hasNextInt()) {
            int nbr = scan.nextInt();
            list.add(nbr);   // corresponds to: list.add(Integer.valueOf(nbr));
        }
        System.out.println("Your integers in reverse order:");
        for (int i = list.size() - 1; i >= 0; i--) {
            int nbr = list.get(i);  // corresponds to: int nbr = list.get(i).intValue();
            System.out.println(nbr);
        }
    }
}
