fun main() {

    val songs = loadMusicData("data/music_normalized.csv")

    val training = songs.filter { it.split == "training" }
    val validation = songs.filter { it.split == "validation" }
    val test = songs.filter { it.split == "test" }

    println("Total songs: ${songs.size}")
    println("Training: ${training.size}")
    println("Validation: ${validation.size}")
    println("Test: ${test.size}")
    println("Dimensions: ${songs.first().features.size}")

    // Select a query song
    val query = test.first { it.trackId == 182 }

    println("\nQuery Song:")
    println("${query.trackId} - ${query.genre}")

    // Find the 5 nearest songs
    val neighbors = bruteForceTopK(query, training, 5)

    println("\nTop 5 Similar Songs:")

    for ((index, song) in neighbors.withIndex()) {

        val distance = squaredDistance(
            query.features, song.features
        )

        println(
            "${index + 1}. ${song.trackId} - " +
                    "${song.genre} - Distance: $distance"
        )
    }
    // Build KD Tree
    val tree = KDTree(training)

    // KD Tree Top 5 Search
    val kdNeighbors = tree.topK(query, 5)

    println("\nKD Tree Top 5 Similar Songs:")

    for ((index, song) in kdNeighbors.withIndex()) {

        val distance = squaredDistance(
            query.features, song.features
        )

        println(
            "${index + 1}. ${song.trackId} - " +
                    "${song.genre} - Distance: $distance"
        )
    }

    // Compare results
    val sameResults =
        neighbors.map { it.trackId } ==
                kdNeighbors.map { it.trackId }

    println("\nSame results: $sameResults")

    // KNN Genre Classification
    val predicted = predictGenre(tree, query, 5)

    println("\nKNN Genre Classification:")
    println("Actual Genre: ${query.genre}")
    println("Predicted Genre: $predicted")
    println("Correct: ${predicted == query.genre}")
    println("\nValidation Accuracy:")

    val kValues = listOf(1, 3, 5, 7, 9, 11, 15, 21)

    var bestK = 1
    var bestAccuracy = 0.0

    for (k in kValues) {

        val accuracy = evaluateAccuracy(
            tree, validation, k
        )

        println("K = $k: ${accuracy * 100}%")

        if (accuracy > bestAccuracy) {
            bestAccuracy = accuracy
            bestK = k
        }
    }

    println("\nBest K: $bestK")
    println("Best Validation Accuracy: ${bestAccuracy * 100}%")


    fun evaluateBruteForceAccuracy(
        training: List<MusicPoint>,
        dataset: List<MusicPoint>,
        k: Int
    ): Double {

        var correct = 0

        for (song in dataset) {

            val neighbors = bruteForceTopK(song, training, k)

            val predicted = neighbors
                .groupingBy { it.genre }
                .eachCount()
                .maxByOrNull { it.value }!!.key

            if (predicted == song.genre) {
                correct++
            }
        }

        return correct.toDouble() / dataset.size
    }


    // Final evaluation
    val testAccuracy = evaluateAccuracy(
        tree, test, bestK
    )

    println("\nFinal Test Results:")
    println("Best K: $bestK")
    println("Test Accuracy: ${testAccuracy * 100}%")
    println("Correct Predictions: ${
        (testAccuracy * test.size).toInt()
    } / ${test.size}")

    testCorrectness(tree, training, validation, 5)

    testCorrectness(tree, training, validation, bestK)

    val bruteValidation = evaluateBruteForceAccuracy(
        training, validation, bestK
    )

    val bruteTest = evaluateBruteForceAccuracy(
        training, test, bestK
    )

    println("\nBrute Force KNN Results:")
    println("K: $bestK")
    println("Validation Accuracy: ${bruteValidation * 100}%")
    println("Test Accuracy: ${bruteTest * 100}%")

    // Runtime Benchmark
    val benchmarkQueries = validation
        .shuffled(kotlin.random.Random(42))
        .take(200)

    benchmarkSearch(training, benchmarkQueries, 5)

    benchmarkSearch(training, benchmarkQueries, bestK)

    // runFeatureExperiment()

    // optimizeModels()

    finalEvaluation()
}