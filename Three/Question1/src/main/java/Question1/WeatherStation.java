/*
 * mvn compile
 * mvn package
 * mvn exec:java
 * mvn -q exec:java
*/

package Question1;

import java.io.Serializable;
import java.util.*;

import org.apache.spark.SparkConf;
import org.apache.spark.api.java.JavaRDD;
import org.apache.spark.api.java.JavaSparkContext;
//reduceByKey and groupByKey
import org.apache.spark.rdd.RDD;
import org.apache.zookeeper.Op.Create;

public class WeatherStation implements Serializable
{
    @SuppressWarnings("unused")
    private String city; 
    private List<Measurement> measurements;
    static List<WeatherStation> stations = new ArrayList<>();
    static JavaSparkContext ctx;
    

    WeatherStation(String city)
    {
        this.city = city;
        measurements = RNG.getTempList(0,30,50);
        
        //for debugging
        // System.out.println("Measurements at "+ city + " :");
        // for (Measurement measurement : measurements) {
        //     System.out.print((int) measurement.getTemperature() + " ");
        // }
        // System.out.println();

        stations.add(this);

    }

    //helper functionn for testing, used in main. takes count serially without spark
    int countApprox(double targetTemp) {
        return (int) measurements.stream()
                                 .filter(m -> m.getTemperature() >= targetTemp - 1 
                                          && m.getTemperature() <= targetTemp + 1)
                                 .count();
    }

    //countTemperatures witgout mapReduce
    //creates  an RDD from the list of WeatherStation objects
    static int countTemperature(double targetTemp)
    {
        int count = 0;
        JavaRDD<WeatherStation> stationsRDD = ctx.parallelize(stations);
        JavaRDD<Double> temps = stationsRDD.flatMap( //flattening 
            ws -> ws.measurements
                .stream()
                .map(Measurement::getTemperature)//extract temprature
                .iterator()//since flatmap takes an iterator
        );
        count = (int) temps.filter(temp -> (temp<=targetTemp +1 &&temp>=targetTemp - 1)).count();
        //aggrerating the temp count, that matches the traget temp range 

        return count;
    }

    public static void main(String[] args) {

        
        WeatherStation dublin = new WeatherStation("dublin");
        WeatherStation galway = new WeatherStation("galway");
        WeatherStation cork = new WeatherStation("cork");
        WeatherStation belfast = new WeatherStation("belfast");

        //spark config
        System.setProperty("hadoop.home.dir", "C:/winutils");
        SparkConf sparkConf = new SparkConf()
            .setAppName("WordCount")
            .setMaster("local[4]")
            .set("spark.executor.memory", "1g");
        ctx = new JavaSparkContext(sparkConf);



        
        double targetTemp = 20;

        //for printing pretty results 
        int result = WeatherStation.countTemperature(targetTemp);
        System.out.println("----------------------------------------------");
        System.out.println("\n\n\n");
        System.out.println("Hey there, this is the result : "+result);
        System.out.println("\n\n\n");
        System.out.println("----------------------------------------------");

        

        ctx.close();

        System.out.println("----------------------------------------------");
        System.out.println("\n\n\n\n");

        System.out.println("Target Temp count in each station, target temp: " + targetTemp + "\n");

        for (WeatherStation ws : stations) 
        {
            System.out.println(ws.city + ": " + ws.countApprox(targetTemp));
        }
        
        System.out.println("\n\n\n\n");
        System.out.println("----------------------------------------------");


    }
}

class Measurement implements Serializable
{
    private int time;
    private double temperature;

    int getTime()
    {
        return this.time;
    }

    double getTemperature(){
        return this.temperature;
    }

    Measurement(int time, double temperature)
    {
        this.time = time;
        this.temperature = temperature;
    }

}

class KeyValue implements Serializable
{
    double temperature;
    int count = 0;

    KeyValue(double temperature )
    {
        this.temperature = temperature;
        this.count = 0;
    }

    KeyValue(double temperature, int count )
    {
        this.temperature = temperature;
        this.count = count;
    }

    void increaseCount()
    {
        this.count++;
    }
    
}
