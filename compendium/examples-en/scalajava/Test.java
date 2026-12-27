class Point {
    private int x;
    private int y;
    
    public Point(int x, int y){
        this.x = x;
        this.y = y;
    }
}

public class Test {
    public static void main(String[] args){
        int i1 = 0;
        int i4;
        Point p = new Point(0, 0);
        final int CONSTANT = 42;
        
        String s = "Abbasillen";

        //Loop over indices forward:

        for (int i = 0; i < s.length(); i++){
            System.out.println(s.charAt(i));
        }

        //Loop over indices backwards:
         
        for (int i = s.length()-1; i >= 0; i--){
            System.out.println(s.charAt(i));
        }


        //Loop over all characters:

        for (char ch: s.toCharArray()) {
          System.out.println(ch);
        }

        int[] xs = {42, 43, 44};
        int[] xs2 = new int[]{42, 43, 44};
        
        String[] strings = new String[10];

        strings[0] = "first";

        strings[1] = "second";

        int n = strings.length;   //NOTE! NOT length()


        String x = "hi";

        boolean isString = x instanceof String;
        
        int y = 42;

        double z = (double) y;
        
double r = Math.random();
int answer = (r > 0.5) ? 42 : 0;

    }
}
