fun predictGenre(
    tree: KDTree,
    query: MusicPoint,
    k: Int
): String {

    val neighbors = tree.topK(query, k)

    val votes = mutableMapOf<String, Int>()

    for (song in neighbors) {

        val genre = song.genre

        votes[genre] = (votes[genre] ?: 0) + 1
    }

    return votes.maxByOrNull { it.value }!!.key
}

fun evaluateAccuracy(
    tree: KDTree,
    dataset: List<MusicPoint>,
    k: Int
): Double {

    var correct = 0

    for (song in dataset) {

        val predicted = predictGenre(tree, song, k)

        if (predicted == song.genre) {
            correct++
        }
    }

    return correct.toDouble() / dataset.size
}

fun evaluateBruteForceAccuracy(
    training: List<MusicPoint>,
    dataset: List<MusicPoint>,
    k: Int
): Double {

    var correct = 0

    for (song in dataset) {

        val neighbors = bruteForceTopK(song, training, k)

        val votes = mutableMapOf<String, Int>()

        for (neighbor in neighbors) {
            val genre = neighbor.genre
            votes[genre] = (votes[genre] ?: 0) + 1
        }

        val predicted = votes.maxByOrNull {
            it.value
        }!!.key

        if (predicted == song.genre) {
            correct++
        }
    }

    return correct.toDouble() / dataset.size
}

