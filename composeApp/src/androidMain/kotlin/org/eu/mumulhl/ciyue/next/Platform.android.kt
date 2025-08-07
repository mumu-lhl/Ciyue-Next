package org.eu.mumulhl.ciyue.next

import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import kotlinx.coroutines.CompletableDeferred
import java.io.File

class AndroidPlatform(private val activity: ComponentActivity) : Platform {
    override val name: String = "Android ${Build.VERSION.SDK_INT}"

    override suspend fun selectFiles(): List<String> {
        val deferred = CompletableDeferred<List<String>>()
        val launcher = activity.registerForActivityResult(
            ActivityResultContracts.OpenDocumentTree()
        ) { uri ->
            if (uri != null) {
                // TODO: Find a better way to get the real path
                val path = uri.path?.replace("/tree/primary:", "/storage/emulated/0/")
                if (path != null) {
                    val files = File(path).walk()
                        .filter { it.isFile && (it.extension == "mdx" || it.extension == "mdd") }
                        .map { it.absolutePath }
                        .toList()
                    deferred.complete(files)
                } else {
                    deferred.complete(emptyList())
                }
            } else {
                deferred.complete(emptyList())
            }
        }
        launcher.launch(null)
        return deferred.await()
    }
}

actual fun getPlatform(): Platform {
    throw NotImplementedError("getPlatform() is not implemented on Android. Use Platform.current instead.")
}
