package org.eu.mumulhl.ciyue.next.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.awt.SwingPanel
import javafx.application.Platform
import javafx.embed.swing.JFXPanel
import javafx.scene.Scene
import javafx.scene.web.WebView
import javax.swing.JPanel


@Composable
actual fun WebView(
    modifier: Modifier,
    htmlContent: String?,
    dictionaryId: Long,
) {
    SwingPanel(
        factory = {
            JFXPanel()
        },
        modifier = modifier,
        update = { jfxPanel ->
            Platform.runLater {
                if (jfxPanel.scene == null) {
                    val webView = WebView()
                    val webEngine = webView.engine
                    webEngine.userAgent =
                        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/58.0.3029.110 Safari/537.3"
                    jfxPanel.scene = Scene(webView)
                }

                val webView = jfxPanel.scene.root as WebView
                webView.engine.loadContent(htmlContent ?: "")
            }
        }
    )
}
