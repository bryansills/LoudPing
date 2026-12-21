package ninja.bryansills.loudping.html.core

import kotlin.time.Instant

data class PreviousDigest(
  val timestamp: Instant,
  val url: String,
)
