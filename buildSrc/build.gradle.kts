plugins {
    `java-library`
}

repositories {
    mavenCentral()
}

dependencies {
    // MicrosoftAuth (runClientOnline) parses the login JSON responses.
    implementation("com.google.code.gson:gson:2.13.1")
}
