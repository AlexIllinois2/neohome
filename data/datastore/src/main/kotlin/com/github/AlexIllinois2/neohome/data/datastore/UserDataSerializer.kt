/*
 *
 *   Copyright 2023 Einstein Blanco
 *
 *   Licensed under the GNU General Public License v3.0 (the "License");
 *   you may not use this file except in compliance with the License.
 *   You may obtain a copy of the License at
 *
 *       https://www.gnu.org/licenses/gpl-3.0
 *
 *   Unless required by applicable law or agreed to in writing, software
 *   distributed under the License is distributed on an "AS IS" BASIS,
 *   WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *   See the License for the specific language governing permissions and
 *   limitations under the License.
 *
 */
package com.github.AlexIllinois2.neohome.data.datastore

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import com.github.AlexIllinois2.neohome.data.datastore.proto.UserDataProto
import com.github.AlexIllinois2.neohome.data.datastore.proto.appdrawer.AppDrawerSettingsProto
import com.github.AlexIllinois2.neohome.data.datastore.proto.appdrawer.AppDrawerTypeProto
import com.github.AlexIllinois2.neohome.data.datastore.proto.appdrawer.SearchBarTypeProto
import com.github.AlexIllinois2.neohome.data.datastore.proto.experimental.ExperimentalSettingsProto
import com.github.AlexIllinois2.neohome.data.datastore.proto.folder.FolderSettingsProto
import com.github.AlexIllinois2.neohome.data.datastore.proto.general.ColorSchemeContrastPresetProto
import com.github.AlexIllinois2.neohome.data.datastore.proto.general.ColorSchemePaletteStyleProto
import com.github.AlexIllinois2.neohome.data.datastore.proto.general.ColorSourceProto
import com.github.AlexIllinois2.neohome.data.datastore.proto.general.GeneralSettingsProto
import com.github.AlexIllinois2.neohome.data.datastore.proto.general.IconShapeProto
import com.github.AlexIllinois2.neohome.data.datastore.proto.general.ThemeProto
import com.github.AlexIllinois2.neohome.data.datastore.proto.gesture.GestureSettingsProto
import com.github.AlexIllinois2.neohome.data.datastore.proto.home.GridItemSettingsProto
import com.github.AlexIllinois2.neohome.data.datastore.proto.home.HomeSettingsProto
import com.github.AlexIllinois2.neohome.data.datastore.proto.home.HorizontalAlignmentProto
import com.github.AlexIllinois2.neohome.data.datastore.proto.home.LayoutTypeProto
import com.github.AlexIllinois2.neohome.data.datastore.proto.home.PageIndicatorTypeProto
import com.github.AlexIllinois2.neohome.data.datastore.proto.home.PagerTransitionEffectProto
import com.github.AlexIllinois2.neohome.data.datastore.proto.home.ScreenOrientationProto
import com.github.AlexIllinois2.neohome.data.datastore.proto.home.TextColorProto
import com.github.AlexIllinois2.neohome.data.datastore.proto.home.VerticalAlignmentProto
import com.github.AlexIllinois2.neohome.data.datastore.proto.home.VerticalArrangementProto
import com.github.AlexIllinois2.neohome.data.datastore.proto.model.BackgroundColorProto
import com.github.AlexIllinois2.neohome.domain.model.userdata.EblanAction
import com.github.AlexIllinois2.neohome.domain.model.userdata.EblanActionType
import com.google.protobuf.InvalidProtocolBufferException
import java.io.InputStream
import java.io.OutputStream
import javax.inject.Inject

class UserDataSerializer @Inject constructor() : Serializer<UserDataProto> {
    private val defaultGeneralSettingsProto = GeneralSettingsProto.newBuilder().apply {
        themeProto = ThemeProto.ThemeSystem
        systemBarsThemeProto = ThemeProto.ThemeSystem
        colorSourceProto = ColorSourceProto.ColorSourceNone
        customSeedColor = 0xFF6750A4.toInt()
        colorSchemePaletteStyleProto = ColorSchemePaletteStyleProto.ColorSchemePaletteStyleTonalSpot
        colorSchemeContrastPresetProto = ColorSchemeContrastPresetProto.ColorSchemeContrastPresetStandard
        amoledBlack = false
        iconPackPackageName = ""
        iconTint = false
        // 默认全部圆形图标（文件夹预览使用应用图标，随之变圆）。
        // IconShapeNone 是 proto3 枚举默认值不会被序列化，旧数据读取时同样落到这里。
        iconShapeProto = IconShapeProto.IconShapeCircle
    }.build()

    private val defaultGridItemSettingsProto = GridItemSettingsProto.newBuilder().apply {
        iconSize = 50
        textColorProto = TextColorProto.TextColorSystem
        textSize = 10
        singleLineLabel = false
        horizontalAlignmentProto = HorizontalAlignmentProto.HorizontalAlignmentCenterHorizontally
        verticalArrangementProto = VerticalArrangementProto.VerticalArrangementCenter
        verticalAlignmentProto = VerticalAlignmentProto.VerticalAlignmentCenterVertically
        customTextColor = 0x00000000
        backgroundColorProto = BackgroundColorProto.BackgroundColorSystem
        customBackgroundColor = 0x00000000
        padding = 0
        cornerRadius = 0
        layoutTypeProto = LayoutTypeProto.LayoutTypeTopIconBottomLabel
        iconPadding = 0
        textPadding = 0
    }.build()

    private val defaultDockGridItemSettingsProto = defaultGridItemSettingsProto.toBuilder().apply {
        layoutTypeProto = LayoutTypeProto.LayoutTypeIconOnly
    }.build()

    private val defaultHomeSettingsProto = HomeSettingsProto.newBuilder().apply {
        columns = 5
        rows = 5
        pageCount = 2
        infiniteScroll = false
        dockColumns = 5
        dockRows = 1
        initialPage = 0
        wallpaperScroll = false
        gridItemSettingsProto = defaultGridItemSettingsProto
        screenOrientationProto = ScreenOrientationProto.ScreenOrientationSystem
        dockPageCount = 1
        dockInfiniteScroll = false
        addNewAppsToHomeScreen = true
        pageIndicatorTypeProto = PageIndicatorTypeProto.PageIndicatorTypeDots
        dockBackgroundColorProto = BackgroundColorProto.BackgroundColorSystem
        dockCustomBackgroundColor = 0x00000000
        dockPadding = 0
        dockTopStartCornerRadius = 0
        dockTopEndCornerRadius = 0
        dockBottomStartCornerRadius = 0
        dockBottomEndCornerRadius = 0
        addDockBottomPadding = true
        pagerTransitionEffectProto = PagerTransitionEffectProto.PagerTransitionEffectNone
        showStatusBar = true
        showNavigationBar = true
        dockGridItemSettingsProto = defaultDockGridItemSettingsProto
        enableDock = true
    }.build()

    private val defaultAppDrawerSettingsProto = AppDrawerSettingsProto.newBuilder().apply {
        appDrawerColumns = 5
        appDrawerRowsHeight = 100
        gridItemSettingsProto = defaultGridItemSettingsProto
        backgroundColorProto = BackgroundColorProto.BackgroundColorSystem
        customBackgroundColor = 0x00000000
        appDrawerTypeProto = AppDrawerTypeProto.Vertical
        horizontalAppDrawerColumns = 5
        horizontalAppDrawerRows = 5
        excludeTaggedApps = false
        showKeyboard = false
        fuzzySearch = false
        blurBehind = false
        searchBarTypeProto = SearchBarTypeProto.SearchBarTypeTop
    }.build()

    private val defaultGestureSettingsProto = GestureSettingsProto.newBuilder().apply {
        doubleTapProto = EblanAction(
            eblanActionType = EblanActionType.None,
            serialNumber = 0L,
            componentName = "",
        ).toEblanActionProto()

        swipeUpProto = EblanAction(
            eblanActionType = EblanActionType.None,
            serialNumber = 0L,
            componentName = "",
        ).toEblanActionProto()

        swipeDownProto = EblanAction(
            eblanActionType = EblanActionType.None,
            serialNumber = 0L,
            componentName = "",
        ).toEblanActionProto()
    }.build()

    private val defaultExperimentalSettings = ExperimentalSettingsProto.newBuilder().apply {
        syncData = true
        firstLaunch = true
        lockMovement = false
        gridItemAnimation = true
        cleanCache = false
    }.build()

    private val defaultFolderSettingsProto = FolderSettingsProto.newBuilder().apply {
        folderCellWidth = 64
        folderCellHeight = 96
        maxFolderColumns = 5
        maxFolderRows = 4
        folderCornerRadius = 5
        folderBackgroundColorProto = BackgroundColorProto.BackgroundColorSystem
        customFolderBackgroundColor = 0x00000000
        folderBorderColorProto = BackgroundColorProto.BackgroundColorSystem
        customFolderBorderColor = 0x00000000
        borderWidth = 0
    }.build()

    override val defaultValue: UserDataProto = UserDataProto.newBuilder().apply {
        homeSettingsProto = defaultHomeSettingsProto
        appDrawerSettingsProto = defaultAppDrawerSettingsProto
        gestureSettingsProto = defaultGestureSettingsProto
        generalSettingsProto = defaultGeneralSettingsProto
        experimentalSettingsProto = defaultExperimentalSettings
        folderSettingsProto = defaultFolderSettingsProto
    }.build()

    override suspend fun readFrom(input: InputStream): UserDataProto = try {
        defaultValue.toBuilder()
            .mergeFrom(UserDataProto.parseFrom(input))
            .build()
    } catch (exception: InvalidProtocolBufferException) {
        throw CorruptionException("Cannot read proto.", exception)
    }

    override suspend fun writeTo(t: UserDataProto, output: OutputStream) {
        t.writeTo(output)
    }
}
