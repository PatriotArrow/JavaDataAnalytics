package Two.Question2;

//This is just a random number generator to genrate the temperature datapoints
//Keeping it in a seperate file to keep code clean  


import java.util.ArrayList;
import java.util.List;
//import java.util.stream.*;
//import Two.Question1.WeatherStation;

public class RNG {
    //Returns list of Measurements objects with randomly generated temperature values  
    public static List<Measurement> getTempList(double min, double max, int sampleSize)
    {
        List <Measurement> returnList = new ArrayList<>();
        Measurement currMeasurement;
        for (int i = 0; i < sampleSize; i++)
        {
            currMeasurement = new Measurement(i, min + Math.random()* (max - min));
            returnList.add(currMeasurement);
        }
        return returnList;

        
    }
}
