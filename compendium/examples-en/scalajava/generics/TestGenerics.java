package week10.generics;

import java.util.ArrayList;

public class TestGenerics {

    public static void main(String[] args) {
        ArrayList<String> words = new ArrayList<String>();
        words.add("hi");
        words.add("on");
        words.add("dej");
        System.out.println("Vanlig for-sats:");
        for (int i = 0; i < words.size(); i++) {
            System.out.println(i + ": " + words.get(i));
        }
        
        System.out.println("\nfor-each-sats:");
                
        for (String s: words) {
            System.out.println(s);
        }
        
        System.out.println(
                "\nEnhanced for-statement also works with primitive arrays:");
        
        String[] stringArray = {"hi", "on", "dej"};
        for (String s: stringArray){
            System.out.println(s);
        } 
    } 

}
