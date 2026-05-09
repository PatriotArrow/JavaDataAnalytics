/*
 * mvn compile
 * mvn package
 * mvn exec:java <- run this to execute
 * mvn -q exec:java

 */

package Question3;

import java.util.Arrays;

import org.apache.spark.SparkConf;
import org.apache.spark.streaming.Durations;
//import org.apache.spark.streaming.api.java.JavaDStream;
//import org.apache.spark.streaming.api.java.JavaPairDStream;
import org.apache.spark.streaming.api.java.JavaReceiverInputDStream;
import org.apache.spark.streaming.api.java.JavaStreamingContext;

import scala.Tuple2;



public class TweetStream {

    static int port = 9999;

    @SuppressWarnings("resource")
    public static void main(String[] args) {

        // creates a  StreamingContext with max  thread and batch interval or 2 secs
        SparkConf conf = new SparkConf().setMaster("local[*]").setAppName("TweetStream");
        JavaStreamingContext jssc = new JavaStreamingContext(conf, Durations.seconds(2)); //

        // ceates a DStream that connects to hostname:port, 
        JavaReceiverInputDStream<String> lines = jssc.socketTextStream("localhost", port);
        jssc.checkpoint("checkpoint");// package requires this for stateful transformations like window ops

        lines.flatMap(inString -> { // flattening stream into strings then splitting into words
            String[] splStrings = inString.split(" "); // splitting with space
            return Arrays.asList(splStrings).iterator(); // converting array of  strings to list and returning iterator 
            })
        .filter(token -> token.startsWith("#")) // filtering only hashtags this time
        .mapToPair((String token) -> new Tuple2<>(token, 1)) // mapping filtered tokens to (token, count) pair
        .reduceByKeyAndWindow(
            (a, b) -> a + b, // updating tokens for the new window position
            (a, b) -> a - b, // subtracting counts of the old window position, since we are sliding the window and old data maybe counted twice unless removed 
            Durations.seconds(6), //  duration
            Durations.seconds(2)  //  interval
        )
        .foreachRDD(rdd -> { // comparing tuple against tuple in each rdd to get max
            Tuple2 <String, Integer> max = rdd.reduce( // anon function to get max
                (a,b) -> a._2() > b._2() ? a : b //comparing counts 
            );
            System.out.println("Popular hashtag : " + max ); 

        });


        
        jssc.start();// computation starts here
        try {
            jssc.awaitTermination(); //ends here
        } catch (InterruptedException e) {
            e.printStackTrace();
        }   

	}
}
