public class Switch {
    public static void main(String[] args) {
        String favorite = "celery";
        if (args.length > 0) {
            favorite = args[0];
        }
        System.out.println("Your favorite vegetable: " + favorite);
        char firstChar = Character.toLowerCase(favorite.charAt(0));
        System.out.print("I like that ");
        switch (firstChar) {
        case 'g': 
            System.out.println("cucumber is tasty!");
            break;
        case 't': 
            System.out.println("tomato is tasty!");
            break;
        case 'b': 
            System.out.println("broccoli is tasty!");
            break;
        default:
            System.out.println(favorite + " is less tasty...");
            break;
        }
    }
}
