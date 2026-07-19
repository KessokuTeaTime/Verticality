import org.gradle.api.component.AdhocComponentWithVariants
import org.gradle.api.artifacts.ModuleDependency
import org.gradle.api.file.DuplicatesStrategy
import org.gradle.api.publish.maven.MavenPublication
import org.gradle.api.tasks.Sync
import org.gradle.api.tasks.bundling.Jar

plugins {
	alias(libs.plugins.shadow)
	alias(libs.plugins.modpublisher)
}

architectury {
	platformSetupLoomIde()
	fabric()
}

val common by configurations.creating
val shadowCommon by configurations.creating
val visualTestRuntime by configurations.creating {
	isCanBeConsumed = false
}
val mainSourceSet = sourceSets.main.get()
val visualTestSourceSet = sourceSets.create("visualTest") {
	compileClasspath += mainSourceSet.output + mainSourceSet.compileClasspath
	runtimeClasspath += output + compileClasspath
}

configurations.named(visualTestSourceSet.implementationConfigurationName) {
	extendsFrom(configurations["implementation"])
}

repositories {
	maven("https://maven.fabricmc.net/")
	ivy("https://cdn.modrinth.com/data/EsAfCjCV/versions") {
		patternLayout {
			artifact("[revision]/[artifact]")
		}
		metadataSources {
			artifact()
		}
	}
}

configurations.named("compileClasspath") {
	extendsFrom(common)
}
configurations.named("runtimeClasspath") {
	extendsFrom(common)
}
configurations.named("developmentFabric") {
	extendsFrom(common)
}

dependencies {
	val clientGameTestApi = fabricApi.module(
		"fabric-client-gametest-api-v1",
		libs.versions.fabric.api.get()
	)
	val fabricApiRuntime = create(libs.fabric.api.get()) as ModuleDependency
	val clothConfigRuntime = create(libs.cloth.config.fabric.get()) as ModuleDependency
	val raisedRuntime = create(libs.raised.fabric.get()) as ModuleDependency
	fabricApiRuntime.isTransitive = false
	clothConfigRuntime.isTransitive = false
	raisedRuntime.isTransitive = false
	(clientGameTestApi as ModuleDependency).isTransitive = false

	add("implementation", libs.fabric.loader)
	add("implementation", libs.fabric.api)
	add("implementation", libs.cloth.config.fabric)
	add("compileOnly", libs.apple.skin.fabric)
	add("compileOnly", libs.raised.fabric)
	common(project(path = ":common")) {
		isTransitive = false
	}
	shadowCommon(project(path = ":common", configuration = "transformProductionFabric")) {
		isTransitive = false
	}
	add(visualTestSourceSet.implementationConfigurationName, clientGameTestApi)
	add(visualTestRuntime.name, fabricApiRuntime)
	add(visualTestRuntime.name, clothConfigRuntime)
	add(visualTestRuntime.name, raisedRuntime)
	add(visualTestRuntime.name, clientGameTestApi)
}

tasks.jar {
	archiveClassifier.set("raw")
}

tasks.shadowJar {
	configurations = listOf(shadowCommon)
	archiveClassifier.set("")
	destinationDirectory.set(rootProject.layout.buildDirectory.dir("libs"))
	exclude("architectury.common.json")
	from(rootProject.file("LICENSE"))
}

tasks.assemble {
	dependsOn(tasks.shadowJar)
}

val visualTestJar = tasks.register<Jar>("visualTestJar") {
	dependsOn(tasks.named(visualTestSourceSet.classesTaskName))
	archiveBaseName.set("${libs.versions.archives.name.get()}-visual-test")
	archiveClassifier.set("")
	from(visualTestSourceSet.output)
}

tasks.register<Sync>("stageVisualTest") {
	dependsOn(tasks.shadowJar, visualTestJar)
	into(rootProject.layout.buildDirectory.dir("visual-test/fabric/mods"))
	from(tasks.shadowJar.flatMap { it.archiveFile })
	from(visualTestJar.flatMap { it.archiveFile })
	from(visualTestRuntime)
}

tasks.sourcesJar {
	val commonSources = project(":common").tasks.named<Jar>("sourcesJar")
	dependsOn(commonSources)
	duplicatesStrategy = DuplicatesStrategy.EXCLUDE
	from(commonSources.flatMap { it.archiveFile }.map { zipTree(it) })
	from(rootProject.file("LICENSE"))
	destinationDirectory.set(rootProject.layout.buildDirectory.dir("libs"))
}

tasks.named("publishMod") {
	dependsOn(tasks.shadowJar, tasks.sourcesJar)
}

components.getByName<AdhocComponentWithVariants>("java") {
	withVariantsFromConfiguration(configurations["shadowRuntimeElements"]) {
		skip()
	}
}

publishing {
	publications {
		create<MavenPublication>("mavenFabric") {
			artifactId = "${libs.versions.archives.name.get()}-fabric"
			artifact(tasks.shadowJar)
			artifact(tasks.sourcesJar)
		}
	}
}

publisher {
	apiKeys {
		modrinth(System.getenv("MODRINTH_TOKEN"))
		curseforge(System.getenv("CURSEFORGE_TOKEN"))
	}

	modrinthID.set(libs.versions.id.modrinth)
	curseID.set(libs.versions.id.curseforge)
	versionType.set("release")
	projectVersion.set(project.version.toString())
	gameVersions.set(listOf(libs.versions.minecraft.get()))
	loaders.set(listOf("fabric"))
	curseEnvironment.set("client")
	modrinthDepends.required("fabric-api", "cloth-config")
	curseDepends.required("fabric-api", "cloth-config")
	modrinthDepends.optional("raised", "appleskin")
	curseDepends.optional("raised", "appleskin")
	displayName.set("${libs.versions.display.name.get()} ${libs.versions.mod.get()} for Fabric ${libs.versions.minecraft.get()}")
	artifact.set(tasks.shadowJar)
	addAdditionalFile(tasks.sourcesJar)
	changelog.set(rootProject.file("CHANGELOG.md"))
}
