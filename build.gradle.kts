plugins {
	id("net.fabricmc.fabric-loom")
}

repositories {
}

loom {
	splitEnvironmentSourceSets()

	mods {
		register("quest-mod") {
			sourceSet(sourceSets.main.get())
			sourceSet(sourceSets.getByName("client"))
		}
	}

	runs {
		register("unauthedClient") {
			inherit(getByName("client"))

			displayName = "Minecraft Client (Not Authed)"
			runDirectory = file("run/unauthed")
			generateRunConfig = true
		}

		configureEach {
			mixinAgent = true
		}
	}
}

dependencies {
	minecraft("com.mojang:minecraft:${providers.gradleProperty("minecraft_version").get()}")

	implementation("net.fabricmc:fabric-loader:${providers.gradleProperty("loader_version").get()}")
	implementation("net.fabricmc.fabric-api:fabric-api:${providers.gradleProperty("fabric_api_version").get()}")
}

tasks.processResources {
	val version = version

	inputs.property("version", version)

	filesMatching("fabric.mod.json") {
		expand("version" to version)
	}
}

tasks.withType<JavaCompile>().configureEach {
	options.release = 25
}

java {
	withSourcesJar()

	sourceCompatibility = JavaVersion.VERSION_25
	targetCompatibility = JavaVersion.VERSION_25
}

tasks.jar {
	val projectName = project.name
	inputs.property("projectName", projectName)

	from("LICENSE") {
		rename { "${it}_$projectName" }
	}
}

tasks.named<net.fabricmc.loom.task.RunGameTask>("runUnauthedClient") {
	args(
		"--username", "DevPlayer1",
		"--uuid", "00000000-0000-0000-0000-000000000000",
		"--accessToken", "0",
		"--userType", "legacy"
	)
}