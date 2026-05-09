/*
 * mvn compile
 * mvn package
 * mvn exec:java <- run this to execute
 * mvn -q exec:java

 */

package Question4;

import scala.Tuple2;
import java.util.Arrays;
import org.apache.spark.SparkConf;
import org.apache.spark.streaming.Durations;
import org.apache.spark.streaming.api.java.JavaPairDStream;
import org.apache.spark.streaming.api.java.JavaDStream;
import org.apache.spark.streaming.api.java.JavaReceiverInputDStream;
import org.apache.spark.streaming.api.java.JavaStreamingContext;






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

        
        //So i split the original tokenizer into two streams. This is the initial step, where it splits the stream into words, ie, rawTokens.
        //This stream is  used to create two different streams, one for counting hashtags/usernames, another for word count.
        JavaDStream<String> rawTokens = lines.flatMap(inString -> { 
            String[] splStrings = inString.split(" "); 
            return Arrays.asList(splStrings).iterator();  
            });


        // This one filters the hashtage and usernames from the original stream, in the 6 second/ 2 second window
        JavaPairDStream<String, Integer> tokens = rawTokens.filter(token -> token.startsWith("#") || token.startsWith("@"))  // filtering only hashtags this time
        .mapToPair((String token) -> new Tuple2<>(token, 1)) // mapping filtered tokens to (token, count) pair
        .reduceByKeyAndWindow(
            (a, b) -> a + b, 
            (a, b) -> a - b,  
            Durations.seconds(6), 
            Durations.seconds(2)  
        );

        // This one calculates the total tokens count in the original stream in the 6 second/ 2 second window
        JavaDStream<Long> totalCount = rawTokens.countByWindow(
            Durations.seconds(6), 
            Durations.seconds(2)  
        );

        //Joining streams 'tokens' and 'totalCount' to get the relative freq
        tokens.transformWithToPair(totalCount, (tokenRDD, countRDD, time) -> { // token stream is joined with count stream. transfoming function is defined in this lambda
            if (countRDD.isEmpty()) { //for the first ever instance where there is no data in the 6/2 window
                return tokenRDD.mapToPair(token -> new Tuple2<> (token._1, 0.0)); 
            }
            // countRDD has only one element, which the the total count of tokens
            long total = countRDD.first();
            return tokenRDD.mapToPair( // overwriting count with relative freq
                token -> new Tuple2<> (token._1, (double)token._2/total )  );  
                
            
        }).print();
        
        jssc.start();// computation starts here
        try {
            jssc.awaitTermination(); //ends here
        } catch (InterruptedException e) {
            e.printStackTrace();
        }   

	}
}
