package Two.Question1;

import java.util.*;

class WeatherStation
{
    @SuppressWarnings("unused")
    private String city; 
    private List<Measurement> measurements;
    static List<WeatherStation> stations = new ArrayList<>(); //Stores references to Station objects

    double maxTemperature(int startTime, int endTime)
    {
        return measurements.stream()
                .filter(x -> x.getTime()>= startTime && x.getTime() <= endTime) //filters out tempratures outside of the specified interval
                .max( (ob1,ob2) -> Double.compare(ob1.getTemperature(), ob2.getTemperature()) ) //returns the measurement with max temprature
                .orElse(new Measurement(0, 0)) //handles the case where max might not return anything since it returns Optional<>
                .getTemperature(); //retrieves the temprature of the object returned
    }

    WeatherStation(String city)
    {
        this.city = city;
        measurements = RNG.getTempList(-30,30,24);// using the RNG to create and populate a list of measurements
        stations.add(this);

    }

    public static void main(String[] args) {
        
        WeatherStation dublin = new WeatherStation("dublin");
        for (Measurement m : dublin.measurements) {
            System.out.println("Time: " + m.getTime() + ", Temperature: " + m.getTemperature());
        }
        System.out.println("Max temp is "+dublin.maxTemperature(0, 23));

        //javac .\Two\Question1\*.java     
        //java Two.Question1.WeatherStation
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

