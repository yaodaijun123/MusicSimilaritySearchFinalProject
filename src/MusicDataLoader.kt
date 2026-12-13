import java.io.File

fun loadMusicData(path: String): List<MusicPoint> {

    val songs = mutableListOf<MusicPoint>()

    val lines = File(path).readLines().drop(1)

    for (line in lines) {

        if (line.isBlank()) continue

        val columns = line.split(",")

        val song = MusicPoint(
            columns[0].toInt(),
            columns[1],
            columns[2],
            columns.drop(3).map { it.toDouble() }.toDoubleArray()
        )

        songs.add(song)
    }

    return songs
}