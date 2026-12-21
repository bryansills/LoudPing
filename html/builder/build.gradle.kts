plugins {
  alias(libs.plugins.loudping.jvm)
  alias(libs.plugins.loudping.htmlpackaging)
  application
}

application {
  mainClass = "ninja.bryansills.loudping.html.builder.MainKt"
}

dependencies {
  implementation(projects.core.coroutinesExt)
  implementation(projects.html.callback)
  implementation(projects.html.core)
  implementation(projects.html.digest)
  implementation(projects.time)
  implementation(libs.okhttp)
  implementation(libs.retrofit)
  implementation(libs.retrofit.jaxb3)
  implementation(libs.htmlunit)
  implementation(libs.htmlunit.css)
  implementation(libs.kotlinx.datetime)
  implementation(libs.kotlinx.serialization.json)
  implementation(libs.okio)
  implementation(libs.coroutines)
  runtimeOnly(libs.jaxb3Impl)
}
