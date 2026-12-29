package snd.komelia.ui.settings.imagereader

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.snd_r.komelia.ui.komelia_ui.generated.resources.Res
import io.github.snd_r.komelia.ui.komelia_ui.generated.resources.reader_type_continuous
import io.github.snd_r.komelia.ui.komelia_ui.generated.resources.reader_type_paged
import io.github.snd_r.komelia.ui.komelia_ui.generated.resources.settings_image_clear_cache
import io.github.snd_r.komelia.ui.komelia_ui.generated.resources.settings_image_continuous_page_turn
import io.github.snd_r.komelia.ui.komelia_ui.generated.resources.settings_image_default_reader_mode
import io.github.snd_r.komelia.ui.komelia_ui.generated.resources.settings_image_reader_mode_auto
import io.github.snd_r.komelia.ui.komelia_ui.generated.resources.settings_image_tap_auto
import io.github.snd_r.komelia.ui.komelia_ui.generated.resources.settings_image_tap_center_hint
import io.github.snd_r.komelia.ui.komelia_ui.generated.resources.settings_image_tap_left
import io.github.snd_r.komelia.ui.komelia_ui.generated.resources.settings_image_tap_next
import io.github.snd_r.komelia.ui.komelia_ui.generated.resources.settings_image_tap_previous
import io.github.snd_r.komelia.ui.komelia_ui.generated.resources.settings_image_tap_right
import io.github.snd_r.komelia.ui.komelia_ui.generated.resources.settings_image_tap_title
import io.github.snd_r.komelia.ui.komelia_ui.generated.resources.settings_image_turn_by_page
import io.github.snd_r.komelia.ui.komelia_ui.generated.resources.settings_image_turn_by_screen
import io.github.snd_r.komelia.ui.komelia_ui.generated.resources.settings_image_volume_key_navigation
import org.jetbrains.compose.resources.stringResource
import snd.komelia.settings.model.ContinuousPageTurnMode
import snd.komelia.settings.model.DefaultReaderMode
import snd.komelia.settings.model.ReaderTapAction
import snd.komelia.ui.LocalPlatform
import snd.komelia.ui.common.components.DropdownChoiceMenu
import snd.komelia.ui.common.components.LabeledEntry
import snd.komelia.ui.common.components.SwitchWithLabel
import snd.komelia.ui.platform.PlatformType
import snd.komelia.ui.settings.imagereader.onnxruntime.OnnxRuntimeSettingsContent
import snd.komelia.ui.settings.imagereader.onnxruntime.OnnxRuntimeSettingsState
import snd.komelia.ui.settings.imagereader.onnxruntime.isOnnxRuntimeSupported

@Composable
fun ImageReaderSettingsContent(
    defaultReaderMode: DefaultReaderMode,
    onDefaultReaderModeChange: (DefaultReaderMode) -> Unit,
    continuousPageTurnMode: ContinuousPageTurnMode,
    onContinuousPageTurnModeChange: (ContinuousPageTurnMode) -> Unit,
    leftTapAction: ReaderTapAction,
    onLeftTapActionChange: (ReaderTapAction) -> Unit,
    rightTapAction: ReaderTapAction,
    onRightTapActionChange: (ReaderTapAction) -> Unit,

    loadThumbnailPreviews: Boolean,
    onLoadThumbnailPreviewsChange: (Boolean) -> Unit,

    volumeKeysNavigation: Boolean,
    onVolumeKeysNavigationChange: (Boolean) -> Unit,

    onCacheClear: () -> Unit,
    onnxRuntimeSettingsState: OnnxRuntimeSettingsState,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        val platform = LocalPlatform.current
        val readerModes = listOf(
            LabeledEntry(DefaultReaderMode.AUTO, stringResource(Res.string.settings_image_reader_mode_auto)),
            LabeledEntry(DefaultReaderMode.PAGED, stringResource(Res.string.reader_type_paged)),
            LabeledEntry(DefaultReaderMode.CONTINUOUS, stringResource(Res.string.reader_type_continuous)),
        )
        DropdownChoiceMenu(
            selectedOption = readerModes.first { it.value == defaultReaderMode },
            options = readerModes,
            onOptionChange = { onDefaultReaderModeChange(it.value) },
            label = { Text(stringResource(Res.string.settings_image_default_reader_mode)) },
            inputFieldModifier = Modifier.fillMaxWidth(),
        )

        val pageTurnModes = listOf(
            LabeledEntry(ContinuousPageTurnMode.SCREEN, stringResource(Res.string.settings_image_turn_by_screen)),
            LabeledEntry(ContinuousPageTurnMode.PAGE, stringResource(Res.string.settings_image_turn_by_page)),
        )
        DropdownChoiceMenu(
            selectedOption = pageTurnModes.first { it.value == continuousPageTurnMode },
            options = pageTurnModes,
            onOptionChange = { onContinuousPageTurnModeChange(it.value) },
            label = { Text(stringResource(Res.string.settings_image_continuous_page_turn)) },
            inputFieldModifier = Modifier.fillMaxWidth(),
        )

        HorizontalDivider()
        Text(stringResource(Res.string.settings_image_tap_title), style = MaterialTheme.typography.titleMedium)
        val tapActions = listOf(
            LabeledEntry(ReaderTapAction.AUTO, stringResource(Res.string.settings_image_tap_auto)),
            LabeledEntry(ReaderTapAction.PREVIOUS, stringResource(Res.string.settings_image_tap_previous)),
            LabeledEntry(ReaderTapAction.NEXT, stringResource(Res.string.settings_image_tap_next)),
        )
        DropdownChoiceMenu(
            selectedOption = tapActions.first { it.value == leftTapAction },
            options = tapActions,
            onOptionChange = { onLeftTapActionChange(it.value) },
            label = { Text(stringResource(Res.string.settings_image_tap_left)) },
            inputFieldModifier = Modifier.fillMaxWidth(),
        )
        DropdownChoiceMenu(
            selectedOption = tapActions.first { it.value == rightTapAction },
            options = tapActions,
            onOptionChange = { onRightTapActionChange(it.value) },
            label = { Text(stringResource(Res.string.settings_image_tap_right)) },
            inputFieldModifier = Modifier.fillMaxWidth(),
        )
        Text(
            stringResource(Res.string.settings_image_tap_center_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        HorizontalDivider()

        SwitchWithLabel(
            checked = loadThumbnailPreviews,
            onCheckedChange = onLoadThumbnailPreviewsChange,
            label = { Text("Load small previews when dragging navigation slider") },
            supportingText = { Text("can be slow for high resolution images") },
        )

        if (platform == PlatformType.MOBILE) {
            SwitchWithLabel(
                checked = volumeKeysNavigation,
                onCheckedChange = onVolumeKeysNavigationChange,
                label = { Text(stringResource(Res.string.settings_image_volume_key_navigation)) },
            )
        }

        FilledTonalButton(
            onClick = onCacheClear,
        ) { Text(stringResource(Res.string.settings_image_clear_cache)) }

        if (isOnnxRuntimeSupported()) {
            HorizontalDivider(Modifier.padding(vertical = 10.dp))
            OnnxRuntimeSettingsContent(
                executionProvider = onnxRuntimeSettingsState.currentExecutionProvider,
                availableDevices = onnxRuntimeSettingsState.availableDevices,
                deviceId = onnxRuntimeSettingsState.deviceId.collectAsState().value,
                onDeviceIdChange = onnxRuntimeSettingsState::onDeviceIdChange,
                upscaleMode = onnxRuntimeSettingsState.upscaleMode.collectAsState().value,
                onUpscaleModeChange = onnxRuntimeSettingsState::onUpscaleModeChange,
                upscalerTileSize = onnxRuntimeSettingsState.upscalerTileSize.collectAsState().value,
                onUpscalerTileSizeChange = onnxRuntimeSettingsState::onTileSizeChange,
                upscaleModelPath = onnxRuntimeSettingsState.upscaleModelPath.collectAsState().value,
                onUpscaleModelPathChange = onnxRuntimeSettingsState::onUpscaleModelPathChange,
                onOrtInstall = onnxRuntimeSettingsState::onInstallRequest,
                mangaJaNaiIsInstalled = onnxRuntimeSettingsState.mangaJaNaiIsInstalled.collectAsState().value,
                onMangaJaNaiDownload = onnxRuntimeSettingsState::onMangaJaNaiDownloadRequest,
                panelModelIsDownloaded = onnxRuntimeSettingsState.panelModelIsDownloaded.collectAsState().value,
                onPanelDetectionModelDownloadRequest = onnxRuntimeSettingsState::onPanelDetectionModelDownloadRequest

            )
        }
    }
}

