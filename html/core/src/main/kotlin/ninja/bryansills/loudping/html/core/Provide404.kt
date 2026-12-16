package ninja.bryansills.loudping.html.core

import kotlinx.html.body
import kotlinx.html.h1
import kotlinx.html.head
import kotlinx.html.link
import kotlinx.html.meta
import kotlinx.html.p
import kotlinx.html.title
import okio.buffer

fun ProvidesHtmlScope.provide404() {
  val htmlPageText = error404Page()
  fileSystem.sink("callback/index.html".buildPath()).buffer().use { sink ->
    sink.writeUtf8(htmlPageText)
  }
}

private fun error404Page(): String = buildHtml {
  head {
    commonHeadAttributes()
    meta { charset = "UTF-8" }
    title { +"404 Not Found" }
    link {
      rel = "stylesheet"
      href = "https://cdn.jsdelivr.net/npm/normalize.css@8.0.1/normalize.css"
    }
    link {
      rel = "stylesheet"
      href = "assets/css/global.css"
    }
  }
  body(classes = "post flow") {
    h1 { +"404 Page Not Found" }
    p { +"There is no page for this URL." }
    p { +"If you are looking for an older digest, check git history for the project." }
  }
}
