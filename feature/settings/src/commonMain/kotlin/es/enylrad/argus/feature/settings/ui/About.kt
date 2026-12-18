package es.enylrad.argus.feature.settings.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.navigation3.runtime.NavKey
import es.enylrad.argus.core.designsystem.ArgusButton
import es.enylrad.argus.core.designsystem.ArgusColors
import es.enylrad.argus.core.designsystem.ArgusSpacing
import es.enylrad.argus.core.designsystem.ArgusText
import es.enylrad.argus.core.feature.AppVersion
import es.enylrad.argus.feature.settings.resources.Res
import es.enylrad.argus.feature.settings.resources.app_name
import es.enylrad.argus.feature.settings.resources.back
import es.enylrad.argus.feature.settings.resources.privacy
import es.enylrad.argus.feature.settings.resources.version
import es.enylrad.argus.feature.settings.resources.what_it_is
import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.stringResource

/** Opens the screen that says what Argus is. */
@Serializable
internal data object About : NavKey

@Composable
internal fun AboutScreen(version: AppVersion, onBack: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(ArgusSpacing.medium),
        verticalArrangement = Arrangement.spacedBy(ArgusSpacing.medium),
    ) {
        ArgusButton(text = stringResource(Res.string.back), onClick = onBack)
        ArgusText(text = stringResource(Res.string.app_name), modifier = Modifier.semantics { heading() })
        ArgusText(stringResource(Res.string.version, version.name))
        ArgusText(stringResource(Res.string.what_it_is))
        ArgusText(stringResource(Res.string.privacy))
    }
}

@PreviewLightDark
@Composable
private fun AboutScreenPreview() {
    AboutScreen(AppVersion("1.2.3"), onBack = {}, modifier = Modifier.background(ArgusColors.background))
}
