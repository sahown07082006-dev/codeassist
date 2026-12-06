package dev.minimalide.build.kotlinc

import org.objectweb.asm.ClassVisitor

interface ArtPatchPass {
    val name: String
    fun handles(classFqn: String): Boolean
    fun visitor(classFqn: String, next: ClassVisitor): ClassVisitor
}

object ArtPatchPasses {

    val ALL: List<ArtPatchPass> = listOf(
        ManagementStubPass(),
        UnsafeFindTolerantPass(),
        PathUtilSelfLocatePass(),
        FastJarCleanerArtPass(),
        EclipseStreamArtPass(),
        ClassValueArtPass(),
        VarHandleArtPass(),
        IntrospectorArtPass(),
        EdtHeadlessArtPass(),
        CaffeineStripedBufferArtPass(),
        FastutilInterfaceDispatchArtPass(),
        R8CollectionArtPass(),
    )

    fun handles(classFqn: String): Boolean = ALL.any { it.handles(classFqn) }

    fun visitorFor(classFqn: String, next: ClassVisitor): ClassVisitor? {
        var chained = next
        var any = false
        for (pass in ALL) {
            if (pass.handles(classFqn)) {
                chained = pass.visitor(classFqn, chained)
                any = true
            }
        }
        return if (any) chained else null
    }
}