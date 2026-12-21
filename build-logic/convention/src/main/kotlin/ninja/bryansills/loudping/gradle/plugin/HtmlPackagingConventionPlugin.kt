package ninja.bryansills.loudping.gradle.plugin

import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.format.DateTimeComponents
import kotlinx.datetime.offsetAt
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.Copy
import org.gradle.api.tasks.Delete
import org.gradle.api.tasks.TaskProvider

private val EVERYTHING_DOPE_COMES_FROM = TimeZone.of("America/Chicago")
private const val OLD_DIGEST_CUTOFF_IN_DAYS = 180

class HtmlPackagingConventionPlugin : Plugin<Project> {
  override fun apply(target: Project) {
    val copyTask: TaskProvider<Copy> = target.tasks.register("copyCurrentDigest", Copy::class.java)
    val deleteTask: TaskProvider<Delete> =
      target.tasks.register("deleteOldDigests", Delete::class.java)
    val packageTask = target.tasks.register("packageHtml")

    val currentInstant = Clock.System.now()
    val cutoffInstant = currentInstant - OLD_DIGEST_CUTOFF_IN_DAYS.days
    val formattedCurrent =
      currentInstant.format(
        format = DateTimeComponents.Formats.ISO_DATE_TIME_OFFSET,
        offset = EVERYTHING_DOPE_COMES_FROM.offsetAt(currentInstant),
      )

    copyTask.configure {
      from(target.layout.buildDirectory.file("html/digest/index.html"))
      destinationDir = target.layout.projectDirectory.dir("previousDigests").asFile
      rename { "$formattedCurrent.html" }

      outputs.upToDateWhen { false }
      dependsOn(target.tasks.named("run"))
    }

    deleteTask.configure {
      val allPrevious = target.layout.projectDirectory.dir("previousDigests").asFile
      val toBeDeleted =
        allPrevious.listFiles { _, filename ->
          filename.isCutoffOrBadlyFormatted(currentInstant, cutoffInstant)
        } ?: emptyArray()

      delete = toBeDeleted.toSet()

      outputs.upToDateWhen { false }
    }

    packageTask.configure {
      dependsOn(copyTask, deleteTask)
    }
  }
}

private fun String.isCutoffOrBadlyFormatted(
  current: Instant,
  cutoff: Instant,
): Boolean {
  if (!this.endsWith(".html", ignoreCase = true)) {
    return true
  }

  val timestampStr = this.substringBeforeLast(".")
  val timestamp = Instant.parseOrNull(timestampStr) ?: Instant.DISTANT_PAST

  if (timestamp !in cutoff..current) {
    return true
  }

  return false
}
