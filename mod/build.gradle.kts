plugins {
	id("java_conventions")
	alias(libs.plugins.fabric.loom)
	alias(libs.plugins.mod.publish.plugin)
	`maven-publish`
}

project.version = System.getenv("TAG") ?: "0.0.0"
project.group = "page.langeweile"

base.archivesName = "pause_music_on_pause"

dependencies {
	minecraft(libs.minecraft)
	compileOnly(libs.fabric.loader)
}

loom {
	mods {
		register("pause_music_on_pause") {
			sourceSet("main")
		}
	}

	accessWidenerPath = file("src/main/resources/pause_music_on_pause.classtweaker")
}

java {
	withSourcesJar()
	// TODO - Resurrect the version getter method
}

tasks.processResources {
	filteringCharset = "UTF-8"

	val version = project.version
	inputs.property("version", version)

	filesMatching(listOf("fabric.mod.json", "META-INF/neoforge.mods.toml")) {
		expand("version" to version)
	}
}

tasks.named<Jar>("jar").configure {
	val name = project.name
	inputs.files("LICENSE.md")
	inputs.property("name", name)

	from("LICENSE.md") {
		rename { "LICENSE_${name}.md" }
	}
}

publishMods {
	displayName.set("${version.get()} (Fabric/NeoForge)")
	file = tasks.named<Jar>("jar").get().archiveFile
	modLoaders = listOf("fabric", "neoforge")
	changelog = "To Be Updated"
	type = STABLE

	modrinth {
		accessToken = providers.environmentVariable("MODRINTH_TOKEN")
		projectId = "QToRw9Me"
		minecraftVersions.addAll("26.2", "26.3")
	}

	curseforge {
		accessToken = providers.environmentVariable("CURSEFORGE_TOKEN")
		projectId = "1276431"
		minecraftVersions.addAll("26.2", "26.3")
		javaVersions.add(JavaVersion.VERSION_25)
		client = true
		changelogType = "markdown"
	}

	github {
		accessToken = providers.environmentVariable("GITHUB_TOKEN")
		repository = providers.environmentVariable("GITHUB_REPOSITORY")
		commitish = providers.environmentVariable("TAG")
	}
}

publishing {
	publications {
		register<MavenPublication>("mavenJava") {
			from(components["java"])
		}
	}

	repositories {
		val uploadUrl = System.getenv("MAVEN_UPLOAD_URL")
		if (uploadUrl != null) {
			maven {
				url = uri(uploadUrl)
				credentials {
					username = System.getenv("MAVEN_UPLOAD_USERNAME")
					password = System.getenv("MAVEN_UPLOAD_PASSWORD")
				}
			}
		}
	}
}
