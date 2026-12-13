import java.util.PriorityQueue

class KDTree(songs: List<MusicPoint>) {

    private val dimensions = songs.first().features.size

    private class Node(
        val song: MusicPoint,
        val axis: Int,
        val left: Node?,
        val right: Node?
    )

    private data class Neighbor(
        val song: MusicPoint,
        val distance: Double
    )

    private val root = build(songs, 0)

    private fun build(
        songs: List<MusicPoint>,
        depth: Int
    ): Node? {

        if (songs.isEmpty()) return null

        val axis = depth % dimensions

        val sorted = songs.sortedBy {
            it.features[axis]
        }

        val mid = sorted.size / 2

        return Node(
            sorted[mid],
            axis,
            build(sorted.subList(0, mid), depth + 1),
            build(
                sorted.subList(mid + 1, sorted.size),
                depth + 1
            )
        )
    }

    fun topK(
        query: MusicPoint,
        k: Int
    ): List<MusicPoint> {

        require(k > 0)

        val heap = PriorityQueue<Neighbor>(
            compareByDescending { it.distance }
        )

        search(root, query, k, heap)

        return heap.sortedBy { it.distance }
            .map { it.song }
    }

    private fun search(
        node: Node?,
        query: MusicPoint,
        k: Int,
        heap: PriorityQueue<Neighbor>
    ) {

        if (node == null) return

        val distance = squaredDistance(
            query.features,
            node.song.features
        )

        if (heap.size < k) {
            heap.add(Neighbor(node.song, distance))
        } else if (distance < heap.peek().distance) {
            heap.poll()
            heap.add(Neighbor(node.song, distance))
        }

        val diff = query.features[node.axis] -
                node.song.features[node.axis]

        val near = if (diff < 0) node.left else node.right
        val far = if (diff < 0) node.right else node.left

        search(near, query, k, heap)

        if (heap.size < k ||
            diff * diff <= heap.peek().distance
        ) {
            search(far, query, k, heap)
        }
    }
}