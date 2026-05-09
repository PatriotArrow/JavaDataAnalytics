//Quicksort for integers, modified to use Comparator<Interger>
//instead of compare(int, int)

package Question1;
import java.util.ArrayList;
import java.util.Comparator;

public class New_Sort_Integer_Sequential {

    //Sort uses Comparator<Interger> now 
    static void sort(Comparator<Integer> comp, ArrayList < Integer > list, Integer left, Integer right) {
        if (right <= left)
            return;
        Integer s = part(comp, list, left, right);// Calling part with Comparator<Integer> object as an argugemt
        sort(comp, list, left, s - 1); // Calling sort with Comparator<Integer> object as an argugemt
        sort(comp, list, s + 1, right);
    }

    //Expects a Comparator<Interger> object
    static Integer part(Comparator<Integer> comp, ArrayList < Integer > list, Integer left, Integer right) {
        assert(left < right);
        Integer i = left - 1, j = right;
        for (;;) {
            while (comp.compare(list.get(++i), list.get(right)) < 0) // Compare returns int, previously bool
            ;
            while (comp.compare(list.get(right), list.get(--j)) < 0) 
                if (j.equals(left))
                    break;
            if (i >= j)
                break;
            swap(list, i, j);
        }
        swap(list, i, right);
        return i;
    }
    
    // deprecated compare
    // static boolean compare(Integer x, Integer y) { 
    //     return x < y;
    // }

    static void swap(ArrayList < Integer > list, Integer i, Integer j) {
        Integer h = list.get(i);
        list.set(i, list.get(j));
        list.set(j, h);
    }

    public static void main(String[] args) {
        // We test the sorting procedure with a list of random integer objects 

        //Defines Comparator<Integer> as an anonymous class   
        Comparator<Integer> comp = new Comparator<Integer>() {
            public int compare(Integer x, Integer y){
                return Integer.compare(x, y); 
                // returns 1 if x>y, 0 if x==y, -1 if x<y 
            }
        };


        Integer n = 100000;
        ArrayList < Integer > list = new ArrayList < Integer > ();
        for (int i = 0; i < n; i++)
            list.add((int) Math.ceil(Math.random() * n));
        sort(comp, list, 0, n - 1);



        //Printing sorted array
        // for (int i = 0; i < n; i++) {
        //     System.out.print(list.get(i) + ", ");
        //     if (i > 0 && i % 20 == 0)
        //         System.out.println();
        // }
    }
}