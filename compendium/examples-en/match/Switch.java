import java.util.Scanner; 

public class Switch {
    public static void main(String[] args) {
        Scanner scan = new Scanner(System.in);
        System.out.println("Write vegetable:");
        String g = scan.next();
        switch (g) {
        case "cucumber": 
            System.out.println("tasty!");
            break;
        case "tomato": 
            System.out.println("tasty!");
            break;
        case "broccoli": 
            System.out.println("quite tasty...");
            break;
        default:
            System.out.println("less tasty...");
            break;
        }
    }
}
