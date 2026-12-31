package com.example.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.KoModifier
import com.lemonappdev.konsist.api.declaration.KoFileDeclaration
import com.lemonappdev.konsist.api.ext.list.withNameEndingWith
import com.lemonappdev.konsist.api.ext.list.withPackage
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Automated architectural contract enforcing ARQ-001..ARQ-012 (README v1.3, Sections 4.9 & 12.2).
 */
class ArchitectureTest {

    private val productionFiles: List<KoFileDeclaration> by lazy {
        Konsist.scopeFromProduction().files
    }

    private fun KoFileDeclaration.imports(): List<String> =
        imports.map { it.name }

    private fun pkgOf(file: KoFileDeclaration): String =
        file.packagee?.name.orEmpty()

    private fun violationsMessage(rule: String, violations: List<String>): String =
        "$rule violations (${violations.size}):\n" + violations.joinToString("\n") { " - $it" }

    @Test
    fun domainMustRemainPure() { // ARQ-001
        val forbiddenPrefixes = listOf(
            "android.",
            "androidx.",
            "com.google.firebase.",
            "retrofit2.",
            "okhttp3.",
            "com.squareup.moshi.",
            "com.example.data.",
            "com.example.application.",
            "com.example.feature.",
            "com.example.app."
        )
        val violations = mutableListOf<String>()
        productionFiles.withPackage("com.example.domain..").forEach { file ->
            file.imports().forEach { imp ->
                if (forbiddenPrefixes.any { imp.startsWith(it) }) {
                    violations += "${file.name} (${pkgOf(file)}) -> $imp"
                }
            }
        }
        assertTrue(violationsMessage("ARQ-001", violations), violations.isEmpty())
    }

    @Test
    fun applicationMustNotDependOnUiOrData() { // ARQ-002
        val forbiddenPrefixes = listOf(
            "androidx.compose.",
            "android.",
            "androidx.room.",
            "androidx.datastore.",
            "com.example.data.",
            "com.example.feature.",
            "com.example.app."
        )
        val violations = mutableListOf<String>()
        productionFiles.withPackage("com.example.application..").forEach { file ->
            file.imports().forEach { imp ->
                if (forbiddenPrefixes.any { imp.startsWith(it) }) {
                    violations += "${file.name} (${pkgOf(file)}) -> $imp"
                }
            }
        }
        assertTrue(violationsMessage("ARQ-002", violations), violations.isEmpty())
    }

    @Test
    fun presentationMustNotAccessData() { // ARQ-003 (explicit allowlist + denylist)
        val presentationFiles = productionFiles.filter { file ->
            val pkg = pkgOf(file)
            pkg.startsWith("com.example.feature.") ||
                pkg.startsWith("com.example.core.designsystem") ||
                pkg.startsWith("com.example.core.ui")
        }
        val forbiddenPrefixes = listOf(
            "com.example.data.",
            "com.example.domain.repository.",
            "com.example.domain.port.",
            "com.example.domain.service.",
            "com.example.app.",
            "androidx.room.",
            "androidx.datastore.",
            "retrofit2.",
            "okhttp3.",
            "com.google.firebase.",
            "android.speech.",
            "com.squareup.moshi."
        )
        val allowedPrefixes = listOf(
            "com.example.application.",
            "com.example.domain.model.",
            "com.example.core.common.",
            "com.example.core.designsystem.",
            "com.example.core.ui.",
            "com.example.R",
            "kotlin.",
            "kotlinx.coroutines.",
            "java.time.",
            "androidx.compose.",
            "androidx.lifecycle.",
            "androidx.activity.",
            "androidx.annotation.",
            "android.os.Build",
            "android.content."
        )

        val violations = mutableListOf<String>()
        presentationFiles.forEach { file ->
            val ownPackage = pkgOf(file)
            val ownFeature = ownPackage.removePrefix("com.example.feature.")
                .takeIf { ownPackage.startsWith("com.example.feature.") }
                ?.substringBefore('.')

            file.imports().forEach { imp ->
                val isForbidden = forbiddenPrefixes.any { imp.startsWith(it) }
                val isOwnFeatureImport = ownFeature != null &&
                    imp.startsWith("com.example.feature.$ownFeature.")
                val isAllowed = isOwnFeatureImport || allowedPrefixes.any { imp.startsWith(it) }

                if (isForbidden || !isAllowed) {
                    violations += "${file.name} ($ownPackage) -> $imp"
                }
            }
        }
        assertTrue(violationsMessage("ARQ-003", violations), violations.isEmpty())
    }

    @Test
    fun dataMustOnlyDependOnDomain() { // ARQ-004
        val forbiddenPrefixes = listOf(
            "androidx.compose.",
            "androidx.lifecycle.ViewModel",
            "com.example.feature.",
            "com.example.application.",
            "com.example.app."
        )
        val violations = mutableListOf<String>()
        productionFiles.withPackage("com.example.data..").forEach { file ->
            file.imports().forEach { imp ->
                if (forbiddenPrefixes.any { imp.startsWith(it) }) {
                    violations += "${file.name} (${pkgOf(file)}) -> $imp"
                }
            }
        }
        assertTrue(violationsMessage("ARQ-004", violations), violations.isEmpty())
    }

    @Test
    fun featuresMustBeIsolated() { // ARQ-005
        val violations = mutableListOf<String>()
        productionFiles.withPackage("com.example.feature..").forEach { file ->
            val pkg = pkgOf(file)
            val ownFeature = pkg.removePrefix("com.example.feature.").substringBefore('.')
            file.imports().forEach { imp ->
                if (imp.startsWith("com.example.feature.")) {
                    val targetFeature = imp.removePrefix("com.example.feature.").substringBefore('.')
                    if (targetFeature != ownFeature) {
                        violations += "${file.name} (feature.$ownFeature) -> $imp"
                    }
                }
            }
        }
        assertTrue(violationsMessage("ARQ-005", violations), violations.isEmpty())
    }

    @Test
    fun daosRestrictedToDataLayer() { // ARQ-006
        val violations = mutableListOf<String>()
        val scope = Konsist.scopeFromProduction()
        scope.interfaces().filter { iface ->
            iface.name.endsWith("Dao") || iface.hasAnnotationWithName("Dao")
        }.forEach { dao ->
            val pkg = dao.packagee?.name.orEmpty()
            if (!pkg.startsWith("com.example.data.local.dao")) {
                violations += "DAO declared outside data.local.dao: ${dao.name} ($pkg)"
            }
        }
        productionFiles.forEach { file ->
            val pkg = pkgOf(file)
            val allowedCaller = pkg.startsWith("com.example.data.local.dao") ||
                pkg.startsWith("com.example.data.local.db") ||
                pkg.startsWith("com.example.data.repository")
            if (!allowedCaller) {
                file.imports().filter { it.startsWith("com.example.data.local.dao.") }.forEach { imp ->
                    violations += "${file.name} ($pkg) imports DAO $imp"
                }
            }
        }
        assertTrue(violationsMessage("ARQ-006", violations), violations.isEmpty())
    }

    @Test
    fun useCasesRestrictedToApplication() { // ARQ-007
        val violations = mutableListOf<String>()
        Konsist.scopeFromProduction().classes().withNameEndingWith("UseCase").forEach { uc ->
            val pkg = uc.packagee?.name.orEmpty()
            if (!pkg.startsWith("com.example.application.usecase")) {
                violations += "UseCase outside application.usecase: ${uc.name} ($pkg)"
            }
            val file = uc.containingFile
            file.imports().filter {
                it.startsWith("androidx.compose.") ||
                    it.startsWith("android.") ||
                    it.startsWith("com.example.data.") ||
                    it.startsWith("com.example.feature.")
            }.forEach { imp ->
                violations += "${uc.name} imports forbidden $imp"
            }
        }
        assertTrue(violationsMessage("ARQ-007", violations), violations.isEmpty())
    }

    @Test
    fun viewModelsFollowMvvmUdf() { // ARQ-008 (internal allowlist + no public MutableStateFlow)
        val allowedInternalPrefixes = listOf(
            "com.example.application.usecase.",
            "com.example.domain.model.",
            "com.example.core.common."
        )
        val violations = mutableListOf<String>()
        Konsist.scopeFromProduction().classes().withNameEndingWith("ViewModel").forEach { vm ->
            val pkg = vm.packagee?.name.orEmpty()
            if (!pkg.startsWith("com.example.feature.")) {
                violations += "ViewModel outside feature package: ${vm.name} ($pkg)"
            }
            if (!vm.hasParentWithName("ViewModel")) {
                violations += "${vm.name} does not extend androidx.lifecycle.ViewModel"
            }
            vm.properties().forEach { prop ->
                val typeText = prop.type?.text.orEmpty()
                val isPublic = prop.hasPublicOrDefaultModifier &&
                    !prop.hasModifier(KoModifier.PRIVATE) &&
                    !prop.hasModifier(KoModifier.INTERNAL)
                if (isPublic && typeText.contains("MutableStateFlow")) {
                    violations += "${vm.name}.${prop.name} exposes public MutableStateFlow"
                }
            }
            val ownFeature = pkg.removePrefix("com.example.feature.").substringBefore('.')
            vm.containingFile.imports().filter { it.startsWith("com.example.") }.forEach { imp ->
                val isOwn = imp.startsWith("com.example.feature.$ownFeature.")
                val isAllowed = isOwn || allowedInternalPrefixes.any { imp.startsWith(it) }
                if (!isAllowed) {
                    violations += "${vm.name} imports internal dependency outside allowlist: $imp"
                }
            }
        }
        assertTrue(violationsMessage("ARQ-008", violations), violations.isEmpty())
    }

    @Test
    fun coreCommonMustRemainPure() { // ARQ-009
        val forbiddenPrefixes = listOf(
            "android.",
            "androidx.",
            "com.example.domain.",
            "com.example.application.",
            "com.example.data.",
            "com.example.feature.",
            "com.example.app.",
            "com.example.core.ui.",
            "com.example.core.designsystem."
        )
        val violations = mutableListOf<String>()
        productionFiles.withPackage("com.example.core.common..").forEach { file ->
            file.imports().forEach { imp ->
                if (forbiddenPrefixes.any { imp.startsWith(it) }) {
                    violations += "${file.name} (${pkgOf(file)}) -> $imp"
                }
            }
        }
        assertTrue(violationsMessage("ARQ-009", violations), violations.isEmpty())
    }

    @Test
    fun onlyAppIsCompositionRoot() { // ARQ-010
        val violations = mutableListOf<String>()
        productionFiles.forEach { file ->
            val pkg = pkgOf(file)
            if (!pkg.startsWith("com.example.app")) {
                val importsFeature = file.imports().any { it.startsWith("com.example.feature.") }
                val importsData = file.imports().any { it.startsWith("com.example.data.") }
                if (importsFeature && importsData) {
                    violations += "${file.name} ($pkg) combines feature and data imports"
                }
            }
        }
        assertTrue(violationsMessage("ARQ-010", violations), violations.isEmpty())
    }

    @Test
    fun repositoryAndPortImplementationsInData() { // ARQ-011
        val scope = Konsist.scopeFromProduction()
        val repositoryContracts = scope.interfaces()
            .filter { it.packagee?.name?.startsWith("com.example.domain.repository") == true }
            .map { it.name }
            .toSet()
        val portContracts = scope.interfaces()
            .filter { iface ->
                iface.packagee?.name?.startsWith("com.example.domain.port") == true &&
                    !iface.hasModifier(KoModifier.SEALED)
            }
            .map { it.name }
            .toSet()

        val violations = mutableListOf<String>()
        scope.classes().forEach { cls ->
            val pkg = cls.packagee?.name.orEmpty()
            val parents = cls.parents().map { it.name }.toSet()

            if (cls.name.endsWith("RepositoryImpl") || parents.any { it in repositoryContracts }) {
                if (!pkg.startsWith("com.example.data.repository")) {
                    violations += "Repository impl outside data.repository: ${cls.name} ($pkg)"
                }
            }
            if (parents.any { it in portContracts }) {
                val validPortPkg = pkg.startsWith("com.example.data.ai") ||
                    pkg.startsWith("com.example.data.speech") ||
                    pkg.startsWith("com.example.data.export") ||
                    pkg.startsWith("com.example.data.repository")
                if (!validPortPkg) {
                    violations += "Port impl outside data.{ai,speech,export,repository}: ${cls.name} ($pkg)"
                }
            }
        }
        assertTrue(violationsMessage("ARQ-011", violations), violations.isEmpty())
    }

    @Test
    fun architectureMustBeAcyclic() { // ARQ-012
        val layerGraph = mutableMapOf<String, MutableSet<String>>()
        val featureGraph = mutableMapOf<String, MutableSet<String>>()

        fun layerOf(pkgOrImport: String): String? = when {
            pkgOrImport == "com.example.application" || pkgOrImport.startsWith("com.example.application.") -> "application"
            pkgOrImport == "com.example.app" || pkgOrImport.startsWith("com.example.app.") -> "app"
            pkgOrImport == "com.example.feature" || pkgOrImport.startsWith("com.example.feature.") -> "feature"
            pkgOrImport == "com.example.domain" || pkgOrImport.startsWith("com.example.domain.") -> "domain"
            pkgOrImport == "com.example.data" || pkgOrImport.startsWith("com.example.data.") -> "data"
            pkgOrImport.startsWith("com.example.core.common") -> "core.common"
            pkgOrImport.startsWith("com.example.core.designsystem") -> "core.designsystem"
            pkgOrImport.startsWith("com.example.core.ui") -> "core.ui"
            else -> null
        }

        productionFiles.forEach { file ->
            val pkg = pkgOf(file)
            val fromLayer = layerOf(pkg)
            if (fromLayer != null) {
                layerGraph.getOrPut(fromLayer) { mutableSetOf() }
                file.imports().forEach { imp ->
                    val toLayer = layerOf(imp)
                    if (toLayer != null && toLayer != fromLayer) {
                        layerGraph.getOrPut(fromLayer) { mutableSetOf() }.add(toLayer)
                    }
                }
            }
            if (pkg.startsWith("com.example.feature.")) {
                val fromFeat = pkg.removePrefix("com.example.feature.").substringBefore('.')
                featureGraph.getOrPut(fromFeat) { mutableSetOf() }
                file.imports().filter { it.startsWith("com.example.feature.") }.forEach { imp ->
                    val toFeat = imp.removePrefix("com.example.feature.").substringBefore('.')
                    if (toFeat != fromFeat) {
                        featureGraph.getOrPut(fromFeat) { mutableSetOf() }.add(toFeat)
                    }
                }
            }
        }

        val layerCycles = findCycles(layerGraph)
        val featureCycles = findCycles(featureGraph)
        assertTrue(
            "ARQ-012 cycles detected. Layers=$layerCycles, Features=$featureCycles",
            layerCycles.isEmpty() && featureCycles.isEmpty()
        )
    }

    private fun findCycles(graph: Map<String, Set<String>>): List<String> {
        val state = mutableMapOf<String, Int>() // 0=unvisited, 1=visiting, 2=visited
        val stack = ArrayDeque<String>()
        val cycles = mutableListOf<String>()

        fun dfs(node: String) {
            state[node] = 1
            stack.addLast(node)
            graph[node].orEmpty().forEach { next ->
                when (state[next] ?: 0) {
                    0 -> dfs(next)
                    1 -> {
                        val cycleStart = stack.indexOf(next)
                        cycles += stack.drop(cycleStart).plus(next).joinToString(" -> ")
                    }
                }
            }
            stack.removeLast()
            state[node] = 2
        }

        graph.keys.forEach { node ->
            if ((state[node] ?: 0) == 0) dfs(node)
        }
        return cycles
    }
}
