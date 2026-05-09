package Question3;

import java.util.ArrayList;
import java.util.Comparator;

public class New_Sort_Integer_Parallel {

    //Min partition size to justify spawning a new thread
    //to avoid overhead, chosen empirically
    public static int grainSize = 15000;

    static void sort(Comparator<Integer> comp, ArrayList < Integer > list, Integer left, Integer right) {
        if (right <= left)
            return;
        Integer s = part(comp, list, left, right);


        //To prevent too many threads from spawning, since parallelzation doesnt make sense
        // for really small paritions 
        if (right - left > grainSize)
        {
            //Making these final so the anon class may use them if sort goes out of scope
            final Comparator<Integer> final_comp = comp;
            final ArrayList < Integer > final_list = list;
            final Integer final_left = left;
            final Integer final_right = right;
            final Integer final_s = s;

            //Creating a new thread for the left partition 
            Thread t1 = new Thread(new Runnable(){
                public void run()
                {
                    sort(final_comp, final_list, final_left, final_s - 1);
                }
            });

            //Starting point of new thread
            t1.start();

            //Sorting the right partition in the current thread
            //in parallel with thread t1
            sort(comp, list, s + 1, right);
            try {
                //Waits for thread t1 to finish
                t1.join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        else{
            //If new thread is not created, sort in the same thread
            sort(comp, list, left, s - 1); 
            sort(comp, list, s + 1, right);
        } 
        
    }
    static Integer part(Comparator<Integer> comp, ArrayList < Integer > list, Integer left, Integer right) {
        assert(left < right);
        Integer i = left - 1, j = right;
        for (;;) {
            while (comp.compare(list.get(++i), list.get(right)) < 0) 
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

        Comparator<Integer> comp = (x, y) -> Integer.compare(x,y);
        Integer n = 100000;

        ArrayList < Integer > list = new ArrayList < Integer > ();
        for (int i = 0; i < n; i++)
        {
            list.add((int) Math.ceil(Math.random() * n));
        }


        /*
        //FOR TESTING AND PERF TUNING GRAIN SIZE 
        long timeInit, timeEnd, timeDiff;
        
        for(int j = 0; j < 90;  j++)

        {
            timeInit = System.currentTimeMillis();
            ArrayList < Integer > list = new ArrayList < Integer > ();
            for (int i = 0; i < n; i++)
            {
                list.add((int) Math.ceil(Math.random() * n));
            }
            sort(comp, list, 0, n - 1);
            timeEnd = System.currentTimeMillis();
            timeDiff = timeEnd - timeInit;
            System.out.println("grain : "+ grainSize+ ", time : "+timeDiff);
            grainSize = grainSize - 500;
        }
        */
        sort(comp, list, 0, n - 1);

    }
}