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
package com.github.AlexIllinois2.neohome.ui.local

import androidx.compose.runtime.staticCompositionLocalOf
import com.github.AlexIllinois2.neohome.platform.accessibilitymanager.AndroidAccessibilityManagerWrapper
import com.github.AlexIllinois2.neohome.platform.colorscheme.MaterialColorSchemeResolver
import com.github.AlexIllinois2.neohome.platform.iconpackmanager.AndroidIconPackManager
import com.github.AlexIllinois2.neohome.platform.imageserializer.AndroidImageSerializer
import com.github.AlexIllinois2.neohome.platform.launcherapps.AndroidLauncherAppsWrapper
import com.github.AlexIllinois2.neohome.platform.launcherapps.PinItemRequestWrapper
import com.github.AlexIllinois2.neohome.platform.locale.LocaleWrapper
import com.github.AlexIllinois2.neohome.platform.packagemanager.AndroidPackageManagerWrapper
import com.github.AlexIllinois2.neohome.platform.rolemanager.AndroidRoleManagerWrapper
import com.github.AlexIllinois2.neohome.platform.settings.AndroidSettingsWrapper
import com.github.AlexIllinois2.neohome.platform.statusbarmanager.AndroidStatusBarManagerWrapper
import com.github.AlexIllinois2.neohome.platform.usermanager.AndroidUserManagerWrapper
import com.github.AlexIllinois2.neohome.platform.wallpapermanager.AndroidWallpaperManagerWrapper
import com.github.AlexIllinois2.neohome.platform.widgetmanager.AndroidAppWidgetHostWrapper
import com.github.AlexIllinois2.neohome.platform.widgetmanager.AndroidAppWidgetManagerWrapper

val LocalAppWidgetHost = staticCompositionLocalOf<AndroidAppWidgetHostWrapper> {
    error("No AppWidgetHost provided")
}

val LocalAppWidgetManager = staticCompositionLocalOf<AndroidAppWidgetManagerWrapper> {
    error("No AppWidgetManager provided")
}

val LocalLauncherApps = staticCompositionLocalOf<AndroidLauncherAppsWrapper> {
    error("No LauncherAppsWrapper provided")
}

val LocalPinItemRequest = staticCompositionLocalOf<PinItemRequestWrapper> {
    error("No PinItemRequest provided")
}

val LocalWallpaperManager = staticCompositionLocalOf<AndroidWallpaperManagerWrapper> {
    error("No AndroidWallpaperManagerWrapper provided")
}

val LocalPackageManager = staticCompositionLocalOf<AndroidPackageManagerWrapper> {
    error("No AndroidPackageManager provided")
}

val LocalRoleManager = staticCompositionLocalOf<AndroidRoleManagerWrapper> {
    error("No AndroidRoleManagerWrapper provided")
}

val LocalImageSerializer = staticCompositionLocalOf<AndroidImageSerializer> {
    error("No ImageSerializer provided")
}

val LocalMaterialColorSchemeResolver = staticCompositionLocalOf<MaterialColorSchemeResolver> {
    error("No MaterialColorSchemeResolver provided")
}

val LocalUserManager = staticCompositionLocalOf<AndroidUserManagerWrapper> {
    error("No UserManagerWrapper provided")
}

val LocalSettings = staticCompositionLocalOf<AndroidSettingsWrapper> {
    error("No AndroidSettingsWrapper provided")
}

val LocalIconPackManager = staticCompositionLocalOf<AndroidIconPackManager> {
    error("No AndroidIconPackManager provided")
}

val LocalAccessibilityManager = staticCompositionLocalOf<AndroidAccessibilityManagerWrapper> {
    error("No AndroidAccessibilityManagerWrapper provided")
}

val LocalStatusBarManager = staticCompositionLocalOf<AndroidStatusBarManagerWrapper> {
    error("No AndroidStatusBarManagerWrapper provided")
}

val LocalLocaleWrapper = staticCompositionLocalOf<LocaleWrapper> {
    error("No LocaleWrapper provided")
}
