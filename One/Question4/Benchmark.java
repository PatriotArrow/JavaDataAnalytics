package Question4;

import java.util.ArrayList;
import java.util.Collections;
import Question2.New_Sort_Integer_Sequential;
import Question3.New_Sort_Integer_Parallel;

// Note that benchmark includes time taken to create list of random Integers as well,
// but is consistent across 3 benchmarks
public class Benchmark {

    public static void main(String[] args) {

        long timeInit, timeEnd, timeDiff;

        //Benchmarking Sequential
        System.out.println("Benchmarking Sequential : ");
        timeInit = System.currentTimeMillis();//System time before sorting
        for(int i = 0; i < 100 ; i++)
        {
            New_Sort_Integer_Sequential.main(args);
        }
        timeEnd = System.currentTimeMillis();//System time after sorting
        timeDiff = timeEnd - timeInit;//Time taken for the job
        System.out.println("Avg time :"+timeDiff/100.0);//Avg for 100 runs


        //Benchmarking Parallel
        System.out.println("Benchmarking Parallel : ");
        timeInit = System.currentTimeMillis();
        for(int i = 0; i < 100 ; i++)
        {
            New_Sort_Integer_Parallel.main(args);
        }
        timeEnd = System.currentTimeMillis();
        timeDiff = timeEnd - timeInit;
        System.out.println("Avg time :"+timeDiff/100.0);



        //Benchmarking Collections.sort
        System.out.println("Benchmarking Collections.sort : ");
        int n = 100000;
        timeInit = System.currentTimeMillis();
        for(int i = 0; i < 100; i++)
        {
            ArrayList<Integer> list = new ArrayList<>();
            for(int j = 0; j < n; j++)
                list.add((int) Math.ceil(Math.random() * n));

            Collections.sort(list);

            //To check if sorted
            // for (int j = 0; j < list.size() - 1; j++) {
            //     assert list.get(j) <= list.get(j + 1) : "not sorted at " + j;
            // }
            
        }
        timeEnd = System.currentTimeMillis();
        timeDiff = timeEnd - timeInit;
        System.out.println("Avg time :"+timeDiff/100.0);
    } 
}