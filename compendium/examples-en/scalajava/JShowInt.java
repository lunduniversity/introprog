import java.util.Scanner;

public class JShowInt {
    private static Scanner scan = new Scanner(System.in);
    
    public static void show(Object obj) {
        System.out.println(obj);
    }

    public static void show(Object obj, String msg) {
        System.out.println(msg + obj);
    }
    
    public static String repeatChar(char ch, int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            sb.append(ch);
        }
        return sb.toString();
    }

    public static String readLine(String prompt) {
        System.out.print(prompt);
        return scan.nextLine();
    }
    
    public static void showInt(int i) {
        int leading = Integer.numberOfLeadingZeros(i);
        String binaryString = 
            repeatChar('0', leading) + Integer.toBinaryString(i);
        show(i,                        "Integers: ");
        show((char) i,                 "Char: ");
        show(binaryString,             "Binary: ");
        show(Integer.toHexString(i),   "Hex   : ");
        show(Integer.toOctalString(i), "Octal: ");
    }
    
    public static void loop() {
        boolean hasExploded = false;
        while (!hasExploded) {
            try {
                String s = readLine("Integer otherwise bang: ");
                showInt(Integer.parseInt(s));
            } catch (Throwable e){
                show(e);
                hasExploded = true;
            }
        }
        show("PANG!");
    }
    
    public static void main(String[] args){
        if (args.length == 0) {
            loop();
        } else {
            for (String arg: args) {
                showInt(Integer.parseInt(arg));
                System.out.println();
            }
        }
    }
}
