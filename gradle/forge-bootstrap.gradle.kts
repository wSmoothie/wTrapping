import org.gradle.api.artifacts.DependencyResolutionListener
import org.gradle.api.artifacts.ExternalModuleDependency
import org.gradle.api.artifacts.ResolvableDependencies

if (project.name == "1.21-forge") {
	// Forge 51's ModLauncher requires the jopt.simple module from Minecraft's
	// 5.0.4 library. Its development bootstrap also requests 6.0-alpha-3, whose
	// renamed joptsimple module cannot satisfy that native module descriptor.
	configurations.configureEach {
		resolutionStrategy.force("net.sf.jopt-simple:jopt-simple:5.0.4")
	}
}

if (project.name == "1.20.3-forge") {
	val configurationPrefix = "${project.path}:"
	// Forge 49.0.2 uses bootstrap 2.0.0. Loom replaces it with bootstrap-dev,
	// whose first published version is 2.1.0, in a detached configuration.
	// Configure that development-only dependency before the detached resolution;
	// ordinary configurations.configureEach cannot see detached configurations.
	gradle.addListener(object : DependencyResolutionListener {
		override fun beforeResolve(incoming: ResolvableDependencies) {
			if (!incoming.path.startsWith(configurationPrefix)) return
			incoming.dependencies.withType(ExternalModuleDependency::class.java).forEach { dependency ->
				if (dependency.group == "net.minecraftforge" && dependency.name == "bootstrap-dev"
					&& dependency.version == "2.0.0") {
					dependency.version { strictly("2.1.0") }
				}
			}
		}

		override fun afterResolve(incoming: ResolvableDependencies) = Unit
	})
}
