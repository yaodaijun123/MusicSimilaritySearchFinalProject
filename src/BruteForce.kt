import java.util.PriorityQueue

fun squaredDistance(a: DoubleArray, b: DoubleArray): Double {

    var distance = 0.0

    for (i in a.indices) {
        val diff = a[i] - b[i]
        distance += diff * diff
    }

    return distance
}

fun bruteForceTopK(
    query: MusicPoint,
    songs: List<MusicPoint>,
    k: Int
): List<MusicPoint> {

    require(k > 0)

    val heap = PriorityQueue<Pair<MusicPoint, Double>>(
        compareByDescending { it.second }
    )

    for (song in songs) {

        val distance = squaredDistance(
            query.features, song.features
        )

        if (heap.size < k) {
            heap.add(Pair(song, distance))
        } else if (distance < heap.peek().second) {
            heap.poll()
            heap.add(Pair(song, distance))
        }
    }

    return heap.sortedBy { it.second }
        .map { it.first }
}