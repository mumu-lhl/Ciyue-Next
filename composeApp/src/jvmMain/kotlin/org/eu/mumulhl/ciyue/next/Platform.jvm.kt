package org.eu.mumulhl.ciyue.next

import java.awt.FileDialog
import java.awt.Frame

class JVMPlatform : Platform {
    override val name: String = "Java ${System.getProperty("java.version")}"
    override suspend fun selectFiles(): List<String> {
        val frame: Frame? = null
        val fileDialog = FileDialog(frame, "Select Mdx dictionary files", FileDialog.LOAD)
        fileDialog.isMultipleMode = true
        fileDialog.setFilenameFilter { _, name ->
            name.endsWith(".mdx")
        }
        fileDialog.isVisible = true
        if (fileDialog.files.isNotEmpty()) {
            return fileDialog.files.map { it.absolutePath }
        }
        return emptyList()
    }
}

actual fun getPlatform(): Platform = JVMPlatform()
