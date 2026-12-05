plugins {
    `kotlin-dsl`
}

dependencies {
    compileOnly("com.android.tools.build:gradle-api:9.2.1")
    compileOnly("org.ow2.asm:asm:9.7")
    compileOnly("org.ow2.asm:asm-commons:9.7")
    compileOnly("org.ow2.asm:asm-tree:9.7")
}

gradlePlugin {
    plugins {
        create("kotlincArt") {
            id = "dev.minimalide.kotlinc-art"
            implementationClass = "dev.minimalide.build.kotlinc.KotlincArtPlugin"
        }
    }
}