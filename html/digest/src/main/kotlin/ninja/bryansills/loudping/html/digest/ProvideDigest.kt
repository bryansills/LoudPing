package ninja.bryansills.loudping.html.digest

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
  val dailyPage =
    generateDigest(
      postingDate = timeProvider.now,
      allTheData = digestBuilder.build(),
      previousDigests = previousDigests.take(digestBuilder.previousDigestsToShow),
    )
  fileSystem.sink("digest/index.html".buildPath()).buffer().use { sink ->
    sink.writeUtf8(dailyPage)
  }
}
