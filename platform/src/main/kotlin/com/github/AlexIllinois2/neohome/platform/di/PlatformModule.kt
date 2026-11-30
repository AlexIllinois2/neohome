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
package com.github.AlexIllinois2.neohome.platform.di

import com.github.AlexIllinois2.neohome.domain.platform.AppWidgetHostWrapper
import com.github.AlexIllinois2.neohome.domain.platform.AppWidgetManagerWrapper
import com.github.AlexIllinois2.neohome.domain.platform.ContentResolverWrapper
import com.github.AlexIllinois2.neohome.domain.platform.FileManager
import com.github.AlexIllinois2.neohome.domain.platform.IconKeyGenerator
import com.github.AlexIllinois2.neohome.domain.platform.IconPackManager
import com.github.AlexIllinois2.neohome.domain.platform.JaroWinklerSimilarityWrapper
import com.github.AlexIllinois2.neohome.domain.platform.LauncherAppsWrapper
import com.github.AlexIllinois2.neohome.domain.platform.PackageManagerWrapper
import com.github.AlexIllinois2.neohome.platform.accessibilitymanager.AndroidAccessibilityManagerWrapper
import com.github.AlexIllinois2.neohome.platform.accessibilitymanager.DefaultAccessibilityManagerWrapper
import com.github.AlexIllinois2.neohome.platform.colorscheme.DefaultMaterialColorSchemeResolver
import com.github.AlexIllinois2.neohome.platform.colorscheme.MaterialColorSchemeResolver
import com.github.AlexIllinois2.neohome.platform.contentresolver.DefaultContentResolverWrapper
import com.github.AlexIllinois2.neohome.platform.filemanager.DefaultFileManager
import com.github.AlexIllinois2.neohome.platform.iconkeygenerator.DefaultIconKeyGenerator
import com.github.AlexIllinois2.neohome.platform.iconpackmanager.AndroidIconPackManager
import com.github.AlexIllinois2.neohome.platform.iconpackmanager.DefaultIconPackManager
import com.github.AlexIllinois2.neohome.platform.imageserializer.AndroidImageSerializer
import com.github.AlexIllinois2.neohome.platform.imageserializer.DefaultImageSerializer
import com.github.AlexIllinois2.neohome.platform.jarowinklersimilarity.DefaultJaroWinklerSimilarityWrapper
import com.github.AlexIllinois2.neohome.platform.launcherapps.AndroidLauncherAppsWrapper
import com.github.AlexIllinois2.neohome.platform.launcherapps.DefaultLauncherAppsWrapper
import com.github.AlexIllinois2.neohome.platform.launcherapps.DefaultPinItemRequestWrapper
import com.github.AlexIllinois2.neohome.platform.launcherapps.PinItemRequestWrapper
import com.github.AlexIllinois2.neohome.platform.locale.DefaultLocaleWrapper
import com.github.AlexIllinois2.neohome.platform.locale.LocaleWrapper
import com.github.AlexIllinois2.neohome.platform.notificationmanager.AndroidNotificationManagerWrapper
import com.github.AlexIllinois2.neohome.platform.notificationmanager.DefaultNotificationManagerWrapper
import com.github.AlexIllinois2.neohome.platform.packagemanager.AndroidPackageManagerWrapper
import com.github.AlexIllinois2.neohome.platform.packagemanager.DefaultPackageManagerWrapper
import com.github.AlexIllinois2.neohome.platform.rolemanager.AndroidRoleManagerWrapper
import com.github.AlexIllinois2.neohome.platform.rolemanager.DefaultRoleManagerWrapper
import com.github.AlexIllinois2.neohome.platform.settings.AndroidSettingsWrapper
import com.github.AlexIllinois2.neohome.platform.settings.DefaultSettingsWrapper
import com.github.AlexIllinois2.neohome.platform.statusbarmanager.AndroidStatusBarManagerWrapper
import com.github.AlexIllinois2.neohome.platform.statusbarmanager.DefaultStatusBarManagerWrapper
import com.github.AlexIllinois2.neohome.platform.usermanager.AndroidUserManagerWrapper
import com.github.AlexIllinois2.neohome.platform.usermanager.DefaultUserManagerWrapper
import com.github.AlexIllinois2.neohome.platform.wallpapermanager.AndroidWallpaperManagerWrapper
import com.github.AlexIllinois2.neohome.platform.wallpapermanager.DefaultWallpaperManagerWrapper
import com.github.AlexIllinois2.neohome.platform.widgetmanager.AndroidAppWidgetHostWrapper
import com.github.AlexIllinois2.neohome.platform.widgetmanager.AndroidAppWidgetManagerWrapper
import com.github.AlexIllinois2.neohome.platform.widgetmanager.DefaultAppWidgetHostWrapper
import com.github.AlexIllinois2.neohome.platform.widgetmanager.DefaultAppWidgetManagerWrapper
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal interface PlatformModule {
    @Binds
    @Singleton
    fun accessibilityManagerWrapper(impl: DefaultAccessibilityManagerWrapper): AndroidAccessibilityManagerWrapper

    @Binds
    @Singleton
    fun contentResolverWrapper(impl: DefaultContentResolverWrapper): ContentResolverWrapper

    @Binds
    @Singleton
    fun fileManager(impl: DefaultFileManager): FileManager

    @Binds
    @Singleton
    fun iconKeyGenerator(impl: DefaultIconKeyGenerator): IconKeyGenerator

    @Binds
    @Singleton
    fun iconPackManager(impl: DefaultIconPackManager): IconPackManager

    @Binds
    @Singleton
    fun androidIconPackManager(impl: DefaultIconPackManager): AndroidIconPackManager

    @Binds
    @Singleton
    fun jaroWinklerSimilarityWrapper(impl: DefaultJaroWinklerSimilarityWrapper): JaroWinklerSimilarityWrapper

    @Binds
    @Singleton
    fun launcherAppsWrapper(impl: DefaultLauncherAppsWrapper): LauncherAppsWrapper

    @Binds
    @Singleton
    fun androidLauncherAppsWrapper(impl: DefaultLauncherAppsWrapper): AndroidLauncherAppsWrapper

    @Binds
    @Singleton
    fun pinItemRequestWrapper(impl: DefaultPinItemRequestWrapper): PinItemRequestWrapper

    @Binds
    @Singleton
    fun localeWrapper(impl: DefaultLocaleWrapper): LocaleWrapper

    @Binds
    @Singleton
    fun notificationManagerWrapper(impl: DefaultNotificationManagerWrapper): AndroidNotificationManagerWrapper

    @Binds
    @Singleton
    fun packageManagerWrapper(impl: DefaultPackageManagerWrapper): PackageManagerWrapper

    @Binds
    @Singleton
    fun androidPackageManagerWrapper(impl: DefaultPackageManagerWrapper): AndroidPackageManagerWrapper

    @Binds
    @Singleton
    fun roleManagerWrapper(impl: DefaultRoleManagerWrapper): AndroidRoleManagerWrapper

    @Binds
    @Singleton
    fun settingsWrapper(impl: DefaultSettingsWrapper): AndroidSettingsWrapper

    @Binds
    @Singleton
    fun statusBarManagerWrapper(impl: DefaultStatusBarManagerWrapper): AndroidStatusBarManagerWrapper

    @Binds
    @Singleton
    fun userManagerWrapper(impl: DefaultUserManagerWrapper): AndroidUserManagerWrapper

    @Binds
    @Singleton
    fun wallpaperManagerWrapper(impl: DefaultWallpaperManagerWrapper): AndroidWallpaperManagerWrapper

    @Binds
    @Singleton
    fun androidAppWidgetManagerWrapper(impl: DefaultAppWidgetManagerWrapper): AndroidAppWidgetManagerWrapper

    @Binds
    @Singleton
    fun appWidgetManagerWrapper(impl: DefaultAppWidgetManagerWrapper): AppWidgetManagerWrapper

    @Binds
    @Singleton
    fun androidAppWidgetHostWrapper(impl: DefaultAppWidgetHostWrapper): AndroidAppWidgetHostWrapper

    @Binds
    @Singleton
    fun appWidgetHostWrapper(impl: DefaultAppWidgetHostWrapper): AppWidgetHostWrapper

    @Binds
    @Singleton
    fun androidImageSerializer(impl: DefaultImageSerializer): AndroidImageSerializer

    @Binds
    @Singleton
    fun materialColorSchemeResolver(impl: DefaultMaterialColorSchemeResolver): MaterialColorSchemeResolver
}
