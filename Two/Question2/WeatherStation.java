package Two.Question2;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

// use parallelStream() ?

class WeatherStation 
{
    @SuppressWarnings("unused")
    private String city; 
    private List<Measurement> measurements;
    static List<WeatherStation> stations = new ArrayList<>();

    WeatherStation(String city)
    {
        this.city = city;
        measurements = RNG.getTempList(0,30,1000);
        
        //for debugging
        // System.out.println("Measurements at "+ city + " :");
        // for (Measurement measurement : measurements) {
        //     System.out.print((int) measurement.getTemperature() + " ");
        // }
        // System.out.println();

        stations.add(this);

    }

    double maxTemperature(int startTime, int endTime)
    {
        return measurements.stream()
                .filter(x -> x.getTime()>= startTime && x.getTime() <= endTime)
                .max( (ob1,ob2) -> Double.compare(ob1.getTemperature(), ob2.getTemperature()) )
                .orElse(new Measurement(0, 0))
                .getTemperature();
    }

    //Map part of mapReduce
    //Runs once at each station, can accomodate more than 2 temperatures
    List<KeyValue> mapTemperatures(double[] targetTemps, double range)
    {
        //mappedKV stores key-value pairs of target temperatures(key) and their counts(value)
        List<KeyValue> mappedKV = new ArrayList<>();//This is to be returned by the function
        //for each target temperature, checks if each measurment at this station is within range 
        for( double t : targetTemps ) 
        {
            KeyValue currKV = new KeyValue(t);
            for (Measurement meas : measurements ) {
                double measuredTemp = meas.getTemperature();
                //Increases counts if current measurement is within range of current target temperature
                if ( measuredTemp >= t - range && measuredTemp <= t + range )
                {
                    currKV.increaseCount();
                }                
            }
            //Adds the key-value pair of the current target temperature to mappedKV
            mappedKV.add(currKV);
        }
        //System.out.println(mappedKV);
        return mappedKV;


    }

    //Helper function for reduce in mapReduce
    //Takes key-value pairs of the same target temperature (originating from different stations)
    //and returns the total count 
    static int reduce(List<KeyValue> keyValues)
    {
        int count = 0;
        for (KeyValue keyValue : keyValues) {
            count = count + keyValue.count;
        }
        return count;

    }


    //Takes an array of target temps and a range, and returns key-value pairs of all target temperatures and
    //their occurrence accross all stations 
    static List<KeyValue> countTemperatures(double[] targetTemps, double range)
    {
        List<KeyValue> keyValues = new ArrayList<>();
        Stream<KeyValue> intermediateKV = stations
            .parallelStream() //parallelized stream of station references 
            .flatMap(ws -> ws.mapTemperatures(targetTemps, range).stream())//flattening the list stream returned by mapTemperatures into a keyvalue stream 
            .filter(kv -> kv.count > 0);//filtering out keyvalues with zero counts 
        
        //Shuffling
        //Grouping all key-value pairs by temperature(key) into a list and mapping them to the same temperature
        Map<Double, List<KeyValue>> shuffledKV = intermediateKV.collect(Collectors.groupingBy(kv -> kv.temperature));//collects the stream into a collection, Map

        //Reduce of mapReduce
        //maps list of key-value pairs of a target temperature into a single key-value object and 
        keyValues = shuffledKV.entrySet() //to iterate the dictionary
                    .parallelStream()
                    .map(entry -> new KeyValue(entry.getKey(), reduce(entry.getValue() ) ) ) //reduce happens here
                    //entry here is the key-value pairs of the Map, where the key is a targetTemperature and value is a List of KeyValue objects.
                    //Each entry is mapped to a new KeyValue Object, whose Value(ie, count) is the total of all counts in the List of KeyValue objects, and is 
                    //returned by the reduce helper function. 
                    .collect(Collectors.toList()); //KeyValue Objects are collected into a list

        return keyValues;
    }

    public static void main(String[] args) {

        //Creating stations. They are added to the 'stations' list automatically 
        WeatherStation dublin = new WeatherStation("dublin");
        WeatherStation galway = new WeatherStation("galway");

        
        double t1 = 10.0;
        double t2 = 20.0;
        double[] targetTemps = {t1,t2};
        double range = 1.0;

        //mapReduce
        List<KeyValue> result = WeatherStation.countTemperatures(targetTemps, range);

        for (KeyValue keyValue : result) {
            System.out.println(keyValue.temperature + " "+ keyValue.count);
        }


        //Testing values serially, each block prints number of occurences of target values in their measurements
        // dublin
        List<KeyValue> dublinCounts = dublin.mapTemperatures(targetTemps, range);
        System.out.println("Dublin:");
        for (KeyValue kv : dublinCounts) {
            System.out.println("Count for " + kv.temperature + ": " + kv.count);
        }

        //galway
        List<KeyValue> galwayCounts = galway.mapTemperatures(targetTemps, range);
        System.out.println("Galway:");
        for (KeyValue kv : galwayCounts) {
            System.out.println("Count for " + kv.temperature + ": " + kv.count);
        }


    }
}

class Measurement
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

class KeyValue {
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

