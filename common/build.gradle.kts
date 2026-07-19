import net.fabricmc.loom.api.LoomGradleExtensionAPI
import org.gradle.api.publish.maven.MavenPublication

architectury {
	common("fabric", "neoforge") {
		platformPackage("neoforge", "forge")
	}
}

extensions.configure<LoomGradleExtensionAPI> {
	accessWidenerPath.set(file("src/main/resources/verticality.accesswidener"))
}

dependencies {
	add("implementation", libs.fabric.loader)
	add("implementation", libs.cloth.config)
	add("compileOnly", libs.raised.fabric)
}

publishing {
	publications {
		create<MavenPublication>("mavenCommon") {
			artifactId = "${libs.versions.archives.name.get()}-common"
			from(components["java"])
		}
	}
}
