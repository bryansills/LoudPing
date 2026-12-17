package ninja.bryansills.loudping.gradle.plugin

import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.parseOrNull
import kotlinx.datetime.toLocalDateTime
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
    val currentDateTime = currentInstant.toLocalDateTime(EVERYTHING_DOPE_COMES_FROM)
    val cutoffDate = currentInstant - OLD_DIGEST_CUTOFF_IN_DAYS.days
    val cutoffDateTime = cutoffDate.toLocalDateTime(EVERYTHING_DOPE_COMES_FROM)
    val datestamp = currentDateTime.date.format(LocalDate.Formats.ISO)

    copyTask.configure {
      val outputFolder = target.layout.projectDirectory.dir("previousDigests").asFile
      val otherDigestsForDate =
        outputFolder.list { _, fileName ->
          val sections = fileName.split("[_.]".toRegex())
          sections[0] == datestamp
        } ?: emptyArray<String>()

      from(target.layout.buildDirectory.file("html/digest/index.html"))
      destinationDir = outputFolder
      rename {
        if (otherDigestsForDate.isNotEmpty()) {
          "${datestamp}_${otherDigestsForDate.size}.html"
        } else {
          "$datestamp.html"
        }
      }

      dependsOn(target.tasks.named("run"))
    }

    deleteTask.configure {
      val allPrevious = target.layout.projectDirectory.dir("previousDigests").asFile
      val toBeDeleted =
        allPrevious.listFiles { _, filename ->
          filename.isCutoffOrBadlyFormatted(currentDateTime.date, cutoffDateTime.date)
        } ?: emptyArray()

      delete = toBeDeleted.toSet()
    }

    packageTask.configure {
      dependsOn(copyTask, deleteTask)
    }
  }
}

private fun String.isCutoffOrBadlyFormatted(
  currentDate: LocalDate,
  cutoffDate: LocalDate,
): Boolean {
  if (!this.endsWith(".html", ignoreCase = true)) {
    return true
  }

  val splitters = "[_.]".toRegex()
  val withoutSplits = this.replace(splitters, "")

  if (withoutSplits.length !in (this.length - 2)..(this.length - 1)) {
    return true
  }

  val sections = this.split(splitters)

  if (sections.size !in 2..3) {
    return true
  }

  val fileDate =
    LocalDate.parseOrNull(sections.first(), LocalDate.Formats.ISO)
      ?: Instant.DISTANT_PAST.toLocalDateTime(EVERYTHING_DOPE_COMES_FROM).date
  if (fileDate !in cutoffDate..currentDate) {
    return true
  }

  if (sections.size == 3) {
    try {
      val _ = sections[1].toInt()
    } catch (_: NumberFormatException) {
      return true
    }
  }

  return false
}
