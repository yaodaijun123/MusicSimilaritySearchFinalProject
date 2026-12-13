fun optimizeModels() {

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

    val kValues = listOf(
        1, 3, 5, 7, 9, 11,
        15, 21, 31, 41, 51
    )

    println("\n===== Model Optimization =====")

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

        val tree = KDTree(training)

        var bestK = 1
        var bestAccuracy = 0.0

        println("\nModel: $model")

        for (k in kValues) {

            val accuracy = evaluateAccuracy(
                tree, validation, k
            )

            println(
                "K = $k: ${accuracy * 100}%"
            )

            if (accuracy > bestAccuracy) {

                bestAccuracy = accuracy
                bestK = k
            }
        }

        println("Best K: $bestK")

        println(
            "Best Validation Accuracy: " +
                    "${bestAccuracy * 100}%"
        )
    }
}