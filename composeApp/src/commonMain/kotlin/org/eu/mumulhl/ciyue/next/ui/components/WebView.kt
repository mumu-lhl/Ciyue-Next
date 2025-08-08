package org.eu.mumulhl.ciyue.next.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
expect fun WebView(
    modifier: Modifier,
    htmlContent: String? = null,
    dictionaryId: Long,
)
