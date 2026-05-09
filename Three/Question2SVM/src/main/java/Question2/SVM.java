/*
 * mvn compile
 * mvn package
 * mvn exec:java
 * mvn -q exec:java
 * 
 * https://spark.apache.org/docs/latest/mllib-evaluation-metrics.html#binary-classification
 * 
*/

package Question2;

import java.io.Serializable;
import java.util.*;

import org.apache.spark.SparkConf;
import org.apache.spark.api.java.JavaPairRDD;
import org.apache.spark.api.java.JavaRDD;
import org.apache.spark.api.java.JavaSparkContext;
import org.apache.spark.mllib.regression.LabeledPoint;

import scala.Tuple2;

import org.apache.spark.mllib.linalg.Vector;
import org.apache.spark.mllib.classification.SVMModel;
import org.apache.spark.mllib.classification.SVMWithSGD;
import org.apache.spark.mllib.evaluation.BinaryClassificationMetrics;
import org.apache.spark.mllib.feature.HashingTF;
//reduceByKey and groupByKey


//Trains a binary classifier  using SVM using Spark MLlib SVM, and prints the area under ROC 
public class SVM implements Serializable
{

    public static void main(String[] args) {
        //sparkconfig
        System.setProperty("hadoop.home.dir", "C:/winutils");
        SparkConf conf = new SparkConf().setAppName("SVM").setMaster("local[4]").set("spark.executor.memory", "1g");
        JavaSparkContext sc = new JavaSparkContext(conf);
        sc.setLogLevel("ERROR");

        //loading dataset
        JavaRDD<String> data = sc.textFile("src\\main\\java\\Question2\\imdb_labelled.txt"); 
        final HashingTF tf = new HashingTF(100);

        //converting each line into feature vector and label, using newtab as seperator
        JavaRDD<LabeledPoint> labelledData = data.map(
            line -> {
                String[] halves = line.split("\t");
                String review = halves[0];  
                double label = Double.parseDouble(halves[1]); 
                Vector features =  tf.transform(Arrays.asList(review.split(" ")));//mapping words in a sentence to features in a vector
                return new LabeledPoint(label, features);

            }
        );
        JavaRDD<LabeledPoint>[] split= labelledData.randomSplit(new double[]{0.6,0.4},100); //60 - 40 train-test split, 100 is seed
        JavaRDD<LabeledPoint> train = split[0];
        JavaRDD<LabeledPoint> test = split[1];
        train.cache();



        //training SVM with 1000 iterations 
        SVMModel model = SVMWithSGD.train(train.rdd(), 1000);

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

        //to get raw scores rather than 1 or 0
        model.clearThreshold();

        //pairing prediction and true value
        JavaPairRDD<Object, Object> scoreLabel = test.mapToPair(
            lp -> new Tuple2<>(  model.predict(lp.features()) , lp.label() )
        );

        //evaluating model
        BinaryClassificationMetrics metrics = new BinaryClassificationMetrics(scoreLabel.rdd());

        System.out.println("Area Under ROC = " + metrics.areaUnderROC());
        sc.close();


    }
}


