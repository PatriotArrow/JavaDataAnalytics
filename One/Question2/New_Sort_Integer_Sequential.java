package Question2;

import java.util.ArrayList;
import java.util.Comparator;

public class New_Sort_Integer_Sequential {
    //Expects a Comparator<Interger> object now 
    static void sort(Comparator<Integer> comp, ArrayList < Integer > list, Integer left, Integer right) {
        if (right <= left)
            return;
        Integer s = part(comp, list, left, right);// Calling part with Comparator<Integer> object as an argugemt
        sort(comp, list, left, s - 1); // Calling sort with Comparator<Integer> object as an argugemt 
        sort(comp, list, s + 1, right);
    }

    //Expects a Comparator<Interger> object now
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
    
    static void swap(ArrayList < Integer > list, Integer i, Integer j) {
        Integer h = list.get(i);
        list.set(i, list.get(j));
        list.set(j, h);
    }

    public static void main(String[] args) {
        // We test the sorting procedure with a list of random integer objects

        //int compare(T o1,T o2) is the target type
        //Using a lambda expression instead of anon class 
        Comparator<Integer> comp = (x, y) -> Integer.compare(x,y);  


        Integer n = 100000;
        ArrayList < Integer > list = new ArrayList < Integer > ();
        for (int i = 0; i < n; i++)
            list.add((int) Math.ceil(Math.random() * n));
        sort(comp, list, 0, n - 1);


        /* 
        for (int i = 0; i < n; i++) {
            System.out.print(list.get(i) + ", ");
            if (i > 0 && i % 20 == 0)
                /System.out.println();
        }
        */
        
    }
}