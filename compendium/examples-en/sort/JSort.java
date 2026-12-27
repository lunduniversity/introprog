import java.util.ArrayList;

public class JSort {
    public static ArrayList<Integer> insertionSort(ArrayList<Integer> xs) {
        ArrayList<Integer> sorted = new ArrayList<Integer>();
        for (int elem : xs) {
            // find the correct position in sorted: 
            int pos = 0;  
            while (pos < sorted.size() && sorted.get(pos) < elem) {
                pos++;
            }
            // set element in the correct place in sorted:
            sorted.add(pos, elem);
        }
        return sorted;
    }
    
    public static ArrayList<Integer> selectionSort(ArrayList<Integer> xs) {
        ArrayList<Integer> unsorted = new ArrayList<Integer>(xs); //ref copy
        ArrayList<Integer> sorted = new ArrayList<Integer>();
        while (unsorted.size() > 0) {
            int indexOfMin = 0;
            // index for smallest element in unsorted:
            for (int i = 1; i < unsorted.size(); i++) { 
                if (unsorted.get(i) < unsorted.get(indexOfMin)) {
                    indexOfMin = i;
                }
            }
            int elem = unsorted.remove(indexOfMin);  // ta bort ur unsorted
            sorted.add(elem);  // add to the sequence with sorting last
        }
        return sorted;
    }
    
    public static void selectionSortInPlace(int[] xs) {
        for (int i = 0; i < xs.length - 1; i++) { 
            int min = Integer.MAX_VALUE;
            int minIndex = -1;
            // find the smallest among unsorted elements
            for (int k = i; k < xs.length; k++) {  
                if (xs[k] < min) {
                    min = xs[k];
                    minIndex = k;
                }
            }
            // swap the positions of xs[i] and xs[minIndex] 
            xs[minIndex] = xs[i]; 
            xs[i] = min;          
        }
    }
}

