/*
 * mvn compile
 * mvn package
 * mvn exec:java <- run this to execute
 * mvn -q exec:java
 * https://medium.com/rahasak/k-means-clustering-with-apache-spark-cab44aef0a16
 * 
 * 
 */

package Question1;

import static org.apache.spark.sql.functions.*;
import java.io.Serializable;
import org.apache.spark.ml.clustering.KMeans;
import org.apache.spark.ml.clustering.KMeansModel;
import org.apache.spark.ml.evaluation.ClusteringEvaluator;
import org.apache.spark.ml.feature.VectorAssembler;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;

// spark.ml

//uses longitude or lattitude to train clustering model. if longitude or lattitude are not available, city name is taken, 
//cordinates are looked up from cities, then assigned that value
public class Cluster implements Serializable {
    @SuppressWarnings("unused") private String city;

        public static void main(String[] args) {
        	// spark config
                SparkSession spark = SparkSession.builder()
                	.appName("Clustering")
			.master("local[*]") // use all cores
			.config("spark.executor.memory", "6g")
			.getOrCreate();

        	spark.sparkContext().setLogLevel("ERROR"); // TO filter out spammy logs

        	// filepaths
        	String tweetsPath = "src\\main\\resources\\tweets.csv";
        	String cityPath = "src\\main\\resources\\cities.csv";
        	// Read tweets
        	Dataset<Row> df = spark.read()
                        .format("csv")
                        .option("header", "true")//first row is header
                        .option("mode", "DROPMALFORMED")//skip bad rows
                        .option("inferSchema", "true")
                        .load(tweetsPath);

        	// df.show();
        	// Read cities
        	Dataset<Row> cities = spark.read()
                	.format("csv")
                	.option("header", "true")
                	.option("delimiter", ";")
                	.option("inferSchema", "true")
                	.load(cityPath)
                	.cache();

        	Dataset<Row> citiesParsed = cities//splitting coordinates into two doubles since we're going to need numerical data for clustering 
                	.withColumn("lat",split( regexp_replace( col("Coordinates"), "\\s+", ""), ",")//removing spaces using regex then, new column for lattitude 
                        	.getItem(0)
                        	.cast("double"))
                	.withColumn("lon",split( regexp_replace( col("Coordinates"), "\\s+", ""), ",")//same as above but new column for longitude  
                        	.getItem(1)
                        	.cast("double"))
                	.withColumn("name_clean", lower( trim (col( "Name"))))
                	.withColumn("alt_names_array",split( lower( col("Alternate Names") ), ",") ); //convert to array of string, using , as splitter


        	//splitting cities into two tables, main names and alt names, which  has 
		//alternative names in string of arrays, which will expanded so each new row is a name for that city
        	Dataset<Row> mainNames = citiesParsed
                	.select(col("name_clean").alias("city_lookup_name")
				,col("lat").alias("city_lat")
				,col("lon").alias("city_lon"))
                	.filter( col("city_lookup_name").isNotNull());
			
		Dataset<Row> altNames = citiesParsed
			.select(explode(col("alt_names_array")).alias("city_lookup_name")
				,col("lat").alias("city_lat")
				,col("lon").alias("city_lon") )
			.filter(col("city_lookup_name").isNotNull() );

        	//creating a lookuptable 
        	Dataset<Row> uniqueCityLookup = mainNames
                	.union( altNames )
                	.dropDuplicates( "city_lookup_name" )
                	.cache();

		//PREPROCESSING tweets.csv
        	System.out.println("\n\n\n\n\n\n");


        	//Selecting id and only the columns with location
        	Dataset<Row> tweets = df.select( "tweet_id", "tweet_coord", "tweet_location", "user_timezone");
		//preprocessing location info
        	Dataset<Row> tweetsParsed = tweets
                	.withColumn("coord_clean",
                    		regexp_replace( col ("tweet_coord"), "[\\[\\]]", "")) // removing brackets
                	.withColumn( "lat",split( regexp_replace( col ("coord_clean"), "\\s+", ""), ",")//converting coordinates into two doubles
                        	.getItem(0)
                        	.cast("double"))
                	.withColumn("lon",split ( regexp_replace ( col( "coord_clean"), "\\s+", ""), ",")
                        	.getItem(1)
                        	.cast("double"));

        	//selecting tweets with missing cordinates 
        	Dataset<Row> missingCoords =tweetsParsed.filter( col("lat").isNull().or( col( "lon").isNull() ) );
        	//System.out.println(tweetsParsed.count());

        	//normalizing city names. removing country name after city name using , as a seperator
        	Dataset<Row> missingNormalized = missingCoords.withColumn("city_clean"
			,lower(trim(split(col("tweet_location" ), ",").getItem(0 ) ) ) );

        	// missingNormalized.show();

        	//joining missing tweets with looktable, matching city names
        	Dataset<Row> joined = missingNormalized
			.join(uniqueCityLookup, missingNormalized
                		.col("city_clean")//col in tweets
                		.equalTo( uniqueCityLookup.col("city_lookup_name")),"left" );
        
	        // System.out.println(joined.count());

        	System.out.println("joining tables...");
        	Dataset<Row> finalJoined =joined
                	.withColumn("final_lat", coalesce(
				col("lat"), col("city_lat") ) ) //use tweet_coord if exists, else from city
                	.withColumn("final_lon", coalesce(
				col("lon"), col("city_lon") ) ) //same as above
                	.filter(col("final_lat").isNotNull()//filter out tweets if they dont have lat or lon
                        	    .and(col("final_lon").isNotNull() ) )
                	.select("tweet_id", "final_lat", "final_lon"); // we only need an ID and numerical data, we use this in our feature vector




                //feature vector, in which we set lat and lon as features 
                VectorAssembler assembler = new VectorAssembler().setInputCols( new String[] {"final_lat", "final_lon"} ).setOutputCol( "features" );
                Dataset<Row> featureData = assembler.transform( finalJoined );
                
		//setting up model
		KMeans kmeans = new KMeans()
			.setK(25)//25 clustures
                        .setSeed(1) //seed
                        .setFeaturesCol("features")//final lat and lon are here
                        .setPredictionCol("prediction");//label of cluster

		System.out.println("training...");

        	KMeansModel model = kmeans.fit( featureData );
		Dataset<Row> predictions = model.transform( featureData );


		//showing predictions
		System.out.println("prediction");
		predictions.select("tweet_id", "final_lat", "final_lon", "prediction").show(50, false);
		
		//evaluating using silhouette
		ClusteringEvaluator evaluator = new ClusteringEvaluator()
                        .setFeaturesCol("features" )
			.setPredictionCol("prediction" )
                        .setMetricName("silhouette" );

		double silhouette = evaluator.evaluate( predictions );
        	System.out.println("silhouette score = " + silhouette );

        spark.close();
    }
}