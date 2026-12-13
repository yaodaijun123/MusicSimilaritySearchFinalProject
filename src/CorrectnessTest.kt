fun testCorrectness(
    tree: KDTree,
    training: List<MusicPoint>,
    queries: List<MusicPoint>,
    k: Int
) {

    var matches = 0

    for (query in queries) {

        val bruteResults =
            bruteForceTopK(query, training, k)

        val kdResults =
            tree.topK(query, k)

        if (bruteResults.map { it.trackId } ==
            kdResults.map { it.trackId }) {

            matches++
        }
    }

    println("\nCorrectness Test:")
    println("K: $k")
    println("Matching Results: $matches / ${queries.size}")
    println("Match Rate: ${matches.toDouble() / queries.size * 100}%")
}


fun diagnoseMismatches(
    tree: KDTree,
    training: List<MusicPoint>,
    queries: List<MusicPoint>,
    k: Int
) {

    var mismatches = 0
    var sameNeighborSets = 0
    var sameDistances = 0

    for (query in queries) {

        val brute = bruteForceTopK(
            query, training, k
        )

        val kd = tree.topK(query, k)

        val bruteIds = brute.map { it.trackId }
        val kdIds = kd.map { it.trackId }

        if (bruteIds != kdIds) {

            mismatches++

            val sameSet =
                bruteIds.toSet() == kdIds.toSet()

            val bruteDistances = brute.map {
                squaredDistance(
                    query.features, it.features
                )
            }.sorted()

            val kdDistances = kd.map {
                squaredDistance(
                    query.features, it.features
                )
            }.sorted()

            val equalDistances =
                bruteDistances == kdDistances

            if (sameSet) sameNeighborSets++
            if (equalDistances) sameDistances++

            println("\nQuery: ${query.trackId}")
            println("Same Neighbor Set: $sameSet")
            println("Same Distances: $equalDistances")
        }
    }

    println("\n===== Mismatch Diagnosis =====")
    println("Total Mismatches: $mismatches")
    println("Same Neighbor Sets: $sameNeighborSets")
    println("Same Distances: $sameDistances")
}
