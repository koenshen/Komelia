package snd.komelia.ui.settings.imagereader

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import cafe.adriel.voyager.core.model.rememberScreenModel
import cafe.adriel.voyager.core.screen.Screen
import io.github.snd_r.komelia.ui.komelia_ui.generated.resources.Res
import io.github.snd_r.komelia.ui.komelia_ui.generated.resources.settings_image_title
import org.jetbrains.compose.resources.stringResource
import snd.komelia.settings.model.ContinuousPageTurnMode
import snd.komelia.settings.model.DefaultReaderMode
import snd.komelia.settings.model.ReaderTapAction
import snd.komelia.ui.LocalViewModelFactory
import snd.komelia.ui.settings.SettingsScreenContainer

class ImageReaderSettingsScreen : Screen {

    @Composable
    override fun Content() {
        val viewModelFactory = LocalViewModelFactory.current
        val vm = rememberScreenModel { viewModelFactory.getImageReaderSettingsViewModel() }
        LaunchedEffect(Unit) { vm.initialize() }

        SettingsScreenContainer(stringResource(Res.string.settings_image_title)) {
            ImageReaderSettingsContent(
                defaultReaderMode = vm.defaultReaderMode.collectAsState(DefaultReaderMode.AUTO).value,
                onDefaultReaderModeChange = vm::onDefaultReaderModeChange,
                continuousPageTurnMode = vm.continuousPageTurnMode.collectAsState(ContinuousPageTurnMode.SCREEN).value,
                onContinuousPageTurnModeChange = vm::onContinuousPageTurnModeChange,
                leftTapAction = vm.leftTapAction.collectAsState(ReaderTapAction.AUTO).value,
                onLeftTapActionChange = vm::onLeftTapActionChange,
                rightTapAction = vm.rightTapAction.collectAsState(ReaderTapAction.AUTO).value,
                onRightTapActionChange = vm::onRightTapActionChange,

                loadThumbnailPreviews = vm.loadThumbnailsPreview.collectAsState().value,
                onLoadThumbnailPreviewsChange = vm::onLoadThumbnailsPreviewChange,
                volumeKeysNavigation = vm.volumeKeysNavigation.collectAsState().value,
                onVolumeKeysNavigationChange = vm::onVolumeKeysNavigationChange,

                onCacheClear = vm::onClearImageCache,
                onnxRuntimeSettingsState = vm.onnxRuntimeSettingsState,
            )
        }
    }
}
