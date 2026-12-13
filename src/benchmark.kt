import kotlin.system.measureNanoTime

fun benchmarkSearch(
    training: List<MusicPoint>,
    queries: List<MusicPoint>,
    k: Int
) {

    val sizes = listOf(100, 500, 1000, 3000, 6400)

    println("\nRuntime Benchmark")
    println("K = $k")
    println("Queries = ${queries.size}")

    for (size in sizes) {

        val subset = training
            .shuffled(kotlin.random.Random(42))
            .take(size)

        // Measure tree construction time
        val start = System.nanoTime()

        val tree = KDTree(subset)

        val buildTime =
            (System.nanoTime() - start) / 1_000_000.0

        // JVM warm-up
        repeat(3) {
            for (query in queries) {
                bruteForceTopK(query, subset, k)
                tree.topK(query, k)
            }
        }

        var bruteTime = 0L
        var kdTime = 0L

        // Repeat benchmark five times
        repeat(5) {

            bruteTime += measureNanoTime {
                for (query in queries) {
                    bruteForceTopK(query, subset, k)
                }
            }

            kdTime += measureNanoTime {
                for (query in queries) {
                    tree.topK(query, k)
                }
            }
        }

        val bruteMs =
            bruteTime / 5.0 / queries.size / 1_000_000.0

        val kdMs =
            kdTime / 5.0 / queries.size / 1_000_000.0

        val speedup = bruteMs / kdMs

        println("\nDataset Size: $size")
        println("Tree Build Time: $buildTime ms")
        println("Brute Force: $bruteMs ms/query")
        println("KD Tree: $kdMs ms/query")
        println("Speedup: ${speedup}x")
    }
}