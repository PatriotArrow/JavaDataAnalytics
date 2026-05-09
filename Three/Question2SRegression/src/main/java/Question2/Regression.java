/*
 * mvn compile
 * mvn package
 * mvn exec:java
 * mvn -q exec:java
 * 
 * https://spark.apache.org/docs/latest/api/scala/org/apache/spark/mllib/classification/LogisticRegressionWithSGD.html
 * https://spark.apache.org/docs/latest/api/java/org/apache/spark/ml/classification/LogisticRegression.html
 * 
*/

package Question2;

import java.io.Serializable;
import java.util.*;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import org.apache.spark.SparkConf;
import org.apache.spark.api.java.JavaRDD;
import org.apache.spark.api.java.JavaSparkContext;
import org.apache.spark.mllib.regression.LabeledPoint;

import org.apache.spark.mllib.linalg.Vector;
import org.apache.spark.mllib.classification.LogisticRegressionModel;
import org.apache.spark.mllib.classification.LogisticRegressionWithSGD;
import org.apache.spark.mllib.feature.HashingTF;
//reduceByKey and groupByKey


//Trains a regressions classifier
//Does not run cause of issues in parsing
public class Regression implements Serializable
{

    public static void main(String[] args) {
        //sparkconfig
        System.setProperty("hadoop.home.dir", "C:/winutils");
        SparkConf conf = new SparkConf().setAppName("SVM").setMaster("local[4]").set("spark.executor.memory", "1g");
        JavaSparkContext sc = new JavaSparkContext(conf);
        ///sc.setLogLevel("ERROR");

        //loading dataset
        JavaRDD<String> data = sc.textFile("src\\main\\java\\Question2\\hotel-reviews.csv"); 
        final HashingTF tf = new HashingTF(100);

        // Reading and Mapping the review and rating to features and labels
        JavaRDD<LabeledPoint> labelledData = data
        .filter(line -> 
            line.chars().filter(ch -> ch == '"').count() % 2 == 0 && //filters out rows without matching quotes
            line.split(",").length >= 5 && // removes the row if any column is null or 
            !line.trim().isEmpty() // removes emtpy lines
            )    //deleting rows with unmatched quotes
        .map(
            lp -> {
                CSVParser parser = CSVParser.parse(lp, CSVFormat.DEFAULT);
                CSVRecord record = parser.getRecords().get(0);

                String review = record.get(1).toLowerCase(); //converting all chars to lowercare
                String labelStr = record.get(4);
                double label = labelStr.equalsIgnoreCase("happy") ? 1.0 : 0.0; //mapping happy to 1, and unhappy to 0
                Vector features = tf.transform(Arrays.asList(review.split(" "))); //mapping words in a sentence to features in a vector
                return new LabeledPoint(label, features);

            }
        );

        JavaRDD<LabeledPoint>[] split= labelledData.randomSplit(new double[]{0.6,0.4},100); //60 - 40 train-test split, 100 is seed
        JavaRDD<LabeledPoint> train = split[0];
        JavaRDD<LabeledPoint> test = split[1];
        train.cache(); 


        //defining and training the model
        LogisticRegressionWithSGD lrLearner = new LogisticRegressionWithSGD();
        LogisticRegressionModel model = lrLearner.run(train.rdd());

         //printing 5 tests
         System.out.println("-----------------------------------------");
         System.out.println("\n\n\n\n\n");
         for(LabeledPoint lp : test.take(5))
         {
             double predicted = model.predict(lp.features());
             System.out.println("predicted : "+ predicted + " ,actual : "+ lp.label());
             
         }
         System.out.println("\n\n\n\n\n");
         System.out.println("-----------------------------------------");


        
        sc.close();


    }
}


