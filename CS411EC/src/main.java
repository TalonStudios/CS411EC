import com.mongodb.client.*;
import org.bson.Document;
import java.util.Arrays;

public class main {

    public static void main(String[] args) {

        String uri =
                "mongodb+srv://connor:knight1@cknight355.p42a8c0.mongodb.net/?appName=cknight355";

        try (MongoClient client = MongoClients.create(uri)) {

            MongoDatabase db = client.getDatabase("cs411music");

            System.out.println("Connected to MongoDB\n");

            topCommentingUsers(db);
            albumPlays(db);
            revenue(db);
            largestPlaylists(db);
            bannedUsers(db);
        }
    }

    // 1
    static void topCommentingUsers(MongoDatabase db) {

        System.out.println("Top Commenting Users");

        AggregateIterable<Document> results = db.getCollection("comment").aggregate(Arrays.asList(
                new Document("$group",
                        new Document("_id", "$u_id")
                                .append("total_comments", new Document("$sum", 1))),
                new Document("$sort",
                        new Document("total_comments", -1))
        ));

        for (Document d : results)
            System.out.println(d.toJson());

        System.out.println();
    }

    // 2
    static void albumPlays(MongoDatabase db) {

        System.out.println("Album Plays");

        AggregateIterable<Document> results = db.getCollection("album_analytics").aggregate(Arrays.asList(
                new Document("$group",
                        new Document("_id", "$alb_id")
                                .append("total_plays", new Document("$sum", "$plays"))),
                new Document("$sort",
                        new Document("total_plays", -1))
        ));

        for (Document d : results)
            System.out.println(d.toJson());

        System.out.println();
    }

    // 3
    static void revenue(MongoDatabase db) {

        System.out.println("Revenue");

        AggregateIterable<Document> results = db.getCollection("purchase").aggregate(Arrays.asList(
                new Document("$group",
                        new Document("_id", null)
                                .append("total_revenue",
                                        new Document("$sum", "$price")))
        ));

        for (Document d : results)
            System.out.println(d.toJson());

        System.out.println();
    }

    // 4
    static void largestPlaylists(MongoDatabase db) {

        System.out.println("Largest Playlists");

        AggregateIterable<Document> results = db.getCollection("playlist").aggregate(Arrays.asList(
                new Document("$lookup",
                        new Document("from", "playlist_song")
                                .append("localField", "pl_id")
                                .append("foreignField", "pl_id")
                                .append("as", "ps")),
                new Document("$unwind", "$ps"),
                new Document("$group",
                        new Document("_id",
                                new Document("pl_id", "$pl_id")
                                        .append("pl_name", "$pl_name"))
                                .append("song_count", new Document("$sum", 1))),
                new Document("$sort",
                        new Document("song_count", -1))
        ));

        for (Document d : results)
            System.out.println(d.toJson());

        System.out.println();
    }

    // 5
    static void bannedUsers(MongoDatabase db) {

        System.out.println("Banned Users");

        AggregateIterable<Document> results = db.getCollection("reports").aggregate(Arrays.asList(
                new Document("$match",
                        new Document("punishment", "ban"))
        ));

        for (Document d : results)
            System.out.println(d.toJson());

        System.out.println();
    }
}