import java.util.Scanner; 

public class SwitchNoBreak {
    public static void main(String[] args) {
        Scanner scan = new Scanner(System.in);
        System.out.println("Write vegetable:");
        String g = scan.next();
        switch (g) {
        case "cucumber": 
        case "tomato": 
            System.out.println("tasty!");
            break;
        case "broccoli": 
            System.out.println("quite tasty...");
            break;
        default:
            System.out.println(" less tasty...");
            break;
        }
    }
}
