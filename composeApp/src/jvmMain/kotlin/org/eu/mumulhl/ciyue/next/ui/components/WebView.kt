package org.eu.mumulhl.ciyue.next.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.awt.SwingPanel
import javafx.embed.swing.JFXPanel
import javafx.scene.Scene
import javafx.scene.web.WebView
import java.awt.BorderLayout
import javax.swing.JPanel

@Composable
actual fun WebView(
    modifier: Modifier,
    htmlContent: String?,
    dictionaryId: Long,
) {
    val jfxPanel = JFXPanel()
    val jPanel = JPanel(BorderLayout())
    jPanel.add(jfxPanel, BorderLayout.CENTER)
    val webView = WebView()
    val scene = Scene(webView)

    jfxPanel.scene = scene

    webView.engine.loadContent(htmlContent)

    SwingPanel(
        factory = { jPanel },
        modifier = modifier,
    )
}
