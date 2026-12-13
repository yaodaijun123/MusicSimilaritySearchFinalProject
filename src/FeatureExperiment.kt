import kotlin.system.measureNanoTime
import kotlin.random.Random

fun runFeatureExperiment() {

    val models = listOf(
        "M1_10",
        "M2_25",
        "M3_45",
        "M4_145",
        "PCA_10",
        "PCA_20",
        "PCA_30",
        "PCA_50"
    )

    val k = 15

    println("\n===== Feature Engineering Experiment =====")

    for (model in models) {

        val songs = loadMusicData(
            "data/music_$model.csv"
        )

        val training = songs.filter {
            it.split == "training"
        }

        val validation = songs.filter {
            it.split == "validation"
        }

        val dimensions = songs.first().features.size

        val tree = KDTree(training)

        // Classification accuracy
        val kdAccuracy = evaluateAccuracy(
            tree, validation, k
        )

        val bruteAccuracy = evaluateBruteForceAccuracy(
            training, validation, k
        )

        // Select the same 200 validation queries
        val queries = validation
            .sortedBy { it.trackId }
            .shuffled(Random(42))
            .take(200)

        // JVM warm-up
        repeat(3) {
            for (query in queries) {
                bruteForceTopK(query, training, k)
                tree.topK(query, k)
            }
        }

        var bruteTime = 0L
        var kdTime = 0L

        repeat(5) { round ->

            // Alternate algorithm execution order
            if (round % 2 == 0) {

                bruteTime += measureNanoTime {
                    for (query in queries) {
                        bruteForceTopK(query, training, k)
                    }
                }

                kdTime += measureNanoTime {
                    for (query in queries) {
                        tree.topK(query, k)
                    }
                }

            } else {

                kdTime += measureNanoTime {
                    for (query in queries) {
                        tree.topK(query, k)
                    }
                }

                bruteTime += measureNanoTime {
                    for (query in queries) {
                        bruteForceTopK(query, training, k)
                    }
                }
            }
        }

        val bruteMs =
            bruteTime / 5.0 / queries.size / 1_000_000.0

        val kdMs =
            kdTime / 5.0 / queries.size / 1_000_000.0

        println("\nModel: $model")
        println("Total Songs: ${songs.size}")
        println("Dimensions: $dimensions")
        println("K: $k")

        println("KD Tree Accuracy: ${kdAccuracy * 100}%")
        println("Brute Force Accuracy: ${bruteAccuracy * 100}%")

        println("Brute Force Runtime: $bruteMs ms/query")
        println("KD Tree Runtime: $kdMs ms/query")
        println("Speedup: ${bruteMs / kdMs}x")
    }
}