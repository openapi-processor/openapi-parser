plugins {
    id("openapiparser.test")
    id("openapiparser.library")
    id("openapiparser.publish")
    alias(build.plugins.sonar)
    alias(build.plugins.modernizer)
}

dependencies {
    api(libs.checkerq)

    implementation(project(":io-interfaces"))
    implementation(libs.slf4j)
    compileOnly(libs.icu)

    testImplementation(project(":io-snakeyaml"))
    testImplementation(project(":io-jackson3"))
    testImplementation(project(":memory-protocol"))
    testImplementation(platform(libs.jackson3.bom))
    testImplementation(libs.jackson3.databind)
    testImplementation(libs.jackson3.yaml)
    testImplementation(libs.jackson3.kotlin)
    testImplementation(libs.icu)
    testImplementation(libs.logback)
}

val generateTestManifest = tasks.register<GenerateManifestTask>("generateTestManifest") {
    description = "Generates the test manifest for the JSON Schema Test Suite"
    val resourcesPath = "src/test/resources"
    val testsPath = "$resourcesPath/suites/JSON-Schema-Test-Suite/tests"

    baseResourcesDir.set(layout.projectDirectory.dir(resourcesPath))
    testFiles.from(layout.projectDirectory.dir(testsPath).asFileTree)
    outputDir.set(temporaryDir)
}

sourceSets {
  test {
    resources {
      srcDir(generateTestManifest.map { it.temporaryDir })
    }
  }
}

publishing {
    publications {
        getByName<MavenPublication>("openapiparser") {
            pom {
                name = "json-schema-validator"
                description = "OpenAPI Parser JSON-Schema Validator"
            }
        }
    }
}

modernizer {
    javaVersion = "11"
    includeTestClasses = true
}

sonar {
  properties {
    property("sonar.projectKey", "openapi-processor_openapi-parser-json-schema-validator")
    property("sonar.organization", "openapi-processor")
    property("sonar.host.url", "https://sonarcloud.io")
//    property("sonar.coverage.jacoco.xmlReportPaths", "$buildDir/reports/jacoco/test/jacocoTestReport.xml")
  }
}
