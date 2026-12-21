package ninja.bryansills.loudping.html.builder

import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.format.DateTimeComponents
import kotlinx.datetime.format.DateTimeFormat
import kotlinx.datetime.offsetAt
import kotlinx.datetime.toLocalDateTime
import ninja.bryansills.loudping.html.core.PreviousDigest
import ninja.bryansills.loudping.html.core.ProvidesHtmlScope
import ninja.bryansills.loudping.html.core.copyFile
import okio.Path
import okio.Path.Companion.toPath

fun ProvidesHtmlScope.providePreviousDigests(
  timeZone: TimeZone = TimeZone.of("America/Chicago"),
): List<PreviousDigest> {
  fileSystem.createDirectories("digest".buildPath())

  val digestsWithTimestamps: List<Pair<Instant, Path>> =
    fileSystem.list("previousDigests".toPath()).mapNotNull { digestPath ->
      val timeStamp = digestPath.timestampFilename

      if (timeStamp != null) {
        timeStamp to digestPath
      } else {
        null
      }
    }

  val digestsByDate: Map<LocalDate, List<Pair<Instant, Path>>> =
    digestsWithTimestamps.groupBy { [timestamp, _] ->
      timestamp.toLocalDateTime(timeZone).date
    }

  val result =
    digestsByDate.entries
      .flatMap { [localDate, digestsForDate] ->
        digestsForDate
          .sortedBy { [timestamp, _] -> timestamp }
          .mapIndexed { index, [timestamp, source] ->
            val targetUrl =
              if (index == 0) {
                "${localDate.format(LocalDate.Formats.ISO)}.html"
              } else {
                "${timestamp.formatWith(timeZone = timeZone)}.html"
              }

            DigestWithDates(
              source = source,
              targetUrl = targetUrl,
              timestamp = timestamp,
            )
          }
      }
      .onEach { digestWithDate ->
        copyFile(
          source = digestWithDate.source,
          target = "digest/${digestWithDate.targetUrl}".buildPath(),
          sourceFileSystem = fileSystem,
        )
      }
      .map { digestWithDate ->
        PreviousDigest(
          timestamp = digestWithDate.timestamp,
          url = digestWithDate.targetUrl,
        )
      }
      .sortedByDescending { it.timestamp }

  return result
}

private val Path.timestampFilename: Instant?
  get() {
    val timestampStr = this.name.substringBeforeLast(".")
    return Instant.parseOrNull(timestampStr)
  }

private data class DigestWithDates(
  val source: Path,
  val targetUrl: String,
  val timestamp: Instant,
)

private fun Instant.formatWith(
  format: DateTimeFormat<DateTimeComponents> = DateTimeComponents.Formats.ISO_DATE_TIME_OFFSET,
  timeZone: TimeZone,
): String {
  return this.format(format = format, offset = timeZone.offsetAt(this))
}
