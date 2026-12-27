public class StringEqTest {
    public static void main(String[] args){
        boolean eqTest1 = 
          (new String("hi")) == (new String("hi"));
        boolean eqTest2 = 
          (new String("hi")).equals(new String("hi"));
        int eqTest3 = 
          (new String("hi")).compareTo(new String("hi"));
        System.out.println(eqTest1);
        System.out.println(eqTest2);
        System.out.println(eqTest3);
    }
}
