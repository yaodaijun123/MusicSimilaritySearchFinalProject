fun finalEvaluation() {

    val songs = loadMusicData(
        "data/music_PCA_30.csv"
    )

    val training = songs.filter {
        it.split == "training"
    }

    val validation = songs.filter {
        it.split == "validation"
    }

    val test = songs.filter {
        it.split == "test"
    }

    val k = 41
    val tree = KDTree(training)

    val genres = training
        .map { it.genre }
        .distinct()
        .sorted()

    val confusionMatrix = Array(genres.size) {
        IntArray(genres.size)
    }

    var correct = 0

    for (song in test) {

        val predicted = predictGenre(
            tree, song, k
        )

        if (predicted == song.genre) {
            correct++
        }

        val actualIndex = genres.indexOf(song.genre)
        val predictedIndex = genres.indexOf(predicted)

        confusionMatrix[actualIndex][predictedIndex]++
    }

    val accuracy = correct.toDouble() / test.size

    val bruteAccuracy = evaluateBruteForceAccuracy(
        training, test, k
    )

    println("\n===== Final Model Evaluation =====")

    println("Model: PCA 30")
    println("Dimensions: 30")
    println("K: $k")
    println("Baseline: 12.5%")

    println(
        "Validation Accuracy: " +
                "${evaluateAccuracy(tree, validation, k) * 100}%"
    )

    println("KD Tree Test Accuracy: ${accuracy * 100}%")

    println(
        "Brute Force Test Accuracy: " +
                "${bruteAccuracy * 100}%"
    )

    println(
        "Correct Predictions: $correct / ${test.size}"
    )

    println(
        "Improvement over Baseline: " +
                "${accuracy * 100 - 12.5} pp"
    )

    println("\n===== Confusion Matrix =====")

    println("Rows = Actual Genre")
    println("Columns = Predicted Genre")

    print("Actual/Predicted\t")
    println(genres.joinToString("\t"))

    for (i in genres.indices) {

        print("${genres[i]}\t")

        println(
            confusionMatrix[i].joinToString("\t")
        )
    }

    println("\n===== Recall by Genre =====")

    for (i in genres.indices) {

        val total = confusionMatrix[i].sum()

        val recall =
            confusionMatrix[i][i].toDouble() / total

        println("${genres[i]}: ${recall * 100}%")
    }

    // Final search correctness
    testCorrectness(tree, training, test, k)

    diagnoseMismatches(
        tree, training, test, k
    )

    val benchmarkQueries = validation
        .sortedBy { it.trackId }
        .shuffled(kotlin.random.Random(42))
        .take(200)

    println("\n===== Final Model Runtime Benchmark =====")
    println("Model: PCA 30")
    println("Dimensions: 30")

    benchmarkSearch(
        training,
        benchmarkQueries,
        k
    )
}

