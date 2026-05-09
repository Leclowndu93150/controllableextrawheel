plugins {
    id("dev.prism")
}

group = "com.leclowndu93150"
version = "1.0.0"

prism {
    curseMaven()

    metadata {
        modId = "controllableextrawheel"
        name = "controllableextrawheel"
        description = "Adds a second radial menu wheel to MrCrayfish's Controllable mod. Switch between wheels with LT/RT or open directly with a dedicated button."
        license = "MIT"
        author("Leclowndu93150")
    }

    version("1.20.1") {
        forge {
            loaderVersion = "47.4.18"
            loaderVersionRange = "[4,)"

            dependencies {
                modImplementation("curse.maven:controllable-317269:7411282")
                modImplementation("curse.maven:framework-549225:7573740")
            }
        }
    }

    version("1.21.1") {
        neoforge {
            loaderVersion = "21.1.222"
            loaderVersionRange = "[4,)"

            dependencies {
                implementation("curse.maven:controllable-317269:7411284")
                implementation("curse.maven:framework-549225:7530361")
            }
        }
    }
}
