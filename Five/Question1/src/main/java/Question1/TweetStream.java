/*
 * mvn compile
 * mvn package
 * mvn exec:java <- run this to execute
 * mvn -q exec:java 

 */

package Question1;

import org.apache.spark.*;
import org.apache.spark.streaming.*;
import org.apache.spark.streaming.api.java.*;



public class TweetStream {

    static int port = 9999;

    @SuppressWarnings("resource")
    public static void main(String[] args) {

        // creates a  StreamingContext with max  thread and batch interval of 2 secs
        SparkConf conf = new SparkConf().setMaster("local[*]").setAppName("TweetStream");
        JavaStreamingContext jssc = new JavaStreamingContext(conf, Durations.seconds(2));

        // ceates a DStream that connects to hostname:port, 
        JavaReceiverInputDStream<String> lines = jssc.socketTextStream("localhost", port);

        // Print the first ten elements of each batch generated in this DStream to the console
        lines.print();
        // start printing
        jssc.start();
                      // Start the computation
        try {
            jssc.awaitTermination();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }   

	}
}
