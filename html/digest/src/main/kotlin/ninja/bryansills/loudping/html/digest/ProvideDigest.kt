package ninja.bryansills.loudping.html.digest

import kotlin.time.Duration.Companion.days
import kotlin.time.Instant
import ninja.bryansills.loudping.html.core.PreviousDigest
import ninja.bryansills.loudping.html.core.ProvidesHtmlScope
import ninja.bryansills.loudping.time.TimeProvider
import okio.buffer

suspend fun ProvidesHtmlScope.provideDigest(
  digestBuilder: DigestBuilder,
  timeProvider: TimeProvider,
  previousDigests: List<PreviousDigest>,
) {
  fileSystem.createDirectories("digest".buildPath())

  val lastDigestAt = previousDigests.maxOfOrNull { it.timestamp } ?: Instant.DISTANT_PAST
  val fallbackCutoff = timeProvider.now - 3.days
  val cutoff = maxOf(lastDigestAt, fallbackCutoff)

  val dailyPage =
    generateDigest(
      postingDate = timeProvider.now,
      allTheData = digestBuilder.build(cutoff),
      previousDigests = previousDigests.take(digestBuilder.previousDigestsToShow),
    )
  fileSystem.sink("digest/index.html".buildPath()).buffer().use { sink ->
    sink.writeUtf8(dailyPage)
  }
}
