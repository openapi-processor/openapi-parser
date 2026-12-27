plugins {
    id("openapiparser.test")
    id("openapiparser.library")
    id("openapiparser.publish")
    alias(build.plugins.sonar)
    alias(build.plugins.modernizer)
}

dependencies {
    api(project(":json-schema-validator"))
    api(project(":io-interfaces"))
    compileOnly(libs.jsonpath)
    implementation(libs.slf4j)

    testImplementation(project(":io-jackson3"))
    testImplementation(project(":io-snakeyaml"))
    testImplementation(project(":memory-protocol"))
    testImplementation(platform(libs.jackson3.bom))
    testImplementation(libs.jackson3.databind)
    testImplementation(libs.jackson3.yaml)
    testImplementation(libs.jackson3.kotlin)
    testImplementation(libs.jsonpath)
    testImplementation(libs.logback)
}

publishing {
    publications {
        getByName<MavenPublication>("openapiparser") {
            pom {
//                name.set("openapi-parser")
                description = "OpenAPI 3.2 - 3.0 parser"
            }
        }
    }
}

modernizer {
    javaVersion = "17"
    includeTestClasses = true

    ignoreClassNamePatterns = setOf(
        ".*ParserSampleTest"
    )
}



sonar {
    properties {
        property("sonar.projectKey", "openapi-processor_openapi-parser-openapi-parser")
        property("sonar.organization", "openapi-processor")
        property("sonar.host.url", "https://sonarcloud.io")
        property("sonar.scanner.skipJreProvisioning", "true")
//    property("sonar.coverage.jacoco.xmlReportPaths", "$buildDir/reports/jacoco/test/jacocoTestReport.xml")
    }
}
