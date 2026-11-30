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
package com.github.AlexIllinois2.neohome.activity.pin

import android.content.Intent
import android.content.pm.LauncherApps.PinItemRequest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.AlexIllinois2.neohome.domain.model.userdata.GeneralSettings
import com.github.AlexIllinois2.neohome.domain.model.userdata.Theme
import com.github.AlexIllinois2.neohome.feature.pin.PinScreen
import com.github.AlexIllinois2.neohome.platform.colorscheme.MaterialColorSchemeResolver
import com.github.AlexIllinois2.neohome.platform.launcherapps.AndroidLauncherAppsWrapper
import com.github.AlexIllinois2.neohome.platform.launcherapps.PinItemRequestWrapper
import com.github.AlexIllinois2.neohome.platform.usermanager.AndroidUserManagerWrapper
import com.github.AlexIllinois2.neohome.platform.wallpapermanager.AndroidWallpaperManagerWrapper
import com.github.AlexIllinois2.neohome.platform.widgetmanager.AndroidAppWidgetHostWrapper
import com.github.AlexIllinois2.neohome.platform.widgetmanager.AndroidAppWidgetManagerWrapper
import com.github.AlexIllinois2.neohome.ui.local.LocalAppWidgetHost
import com.github.AlexIllinois2.neohome.ui.local.LocalAppWidgetManager
import com.github.AlexIllinois2.neohome.ui.local.LocalLauncherApps
import com.github.AlexIllinois2.neohome.ui.local.LocalMaterialColorSchemeResolver
import com.github.AlexIllinois2.neohome.ui.local.LocalPinItemRequest
import com.github.AlexIllinois2.neohome.ui.local.LocalUserManager
import com.github.AlexIllinois2.neohome.ui.local.LocalWallpaperManager
import com.github.AlexIllinois2.neohome.util.handleEdgeToEdge
import com.github.AlexIllinois2.neohome.util.produceApplicationThemeState
import com.github.AlexIllinois2.neohome.util.produceColorSchemeState
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class PinActivity : ComponentActivity() {

    @Inject
    lateinit var androidAppWidgetHostWrapper: AndroidAppWidgetHostWrapper

    @Inject
    lateinit var androidAppWidgetManagerWrapper: AndroidAppWidgetManagerWrapper

    @Inject
    lateinit var androidLauncherAppsWrapper: AndroidLauncherAppsWrapper

    @Inject
    lateinit var pinItemRequestWrapper: PinItemRequestWrapper

    @Inject
    lateinit var materialColorSchemeResolver: MaterialColorSchemeResolver

    @Inject
    lateinit var androidUserManagerWrapper: AndroidUserManagerWrapper

    @Inject
    lateinit var androidWallpaperManagerWrapper: AndroidWallpaperManagerWrapper

    private val viewModel: PinActivityViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()

        super.onCreate(savedInstanceState)

        val homeIntent = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_HOME)
            .setPackage(packageName)

        val pinItemRequest = androidLauncherAppsWrapper.getPinItemRequest(intent)

        setContent {
            CompositionLocalProvider(
                LocalAppWidgetHost provides androidAppWidgetHostWrapper,
                LocalAppWidgetManager provides androidAppWidgetManagerWrapper,
                LocalPinItemRequest provides pinItemRequestWrapper,
                LocalLauncherApps provides androidLauncherAppsWrapper,
                LocalMaterialColorSchemeResolver provides materialColorSchemeResolver,
                LocalUserManager provides androidUserManagerWrapper,
                LocalWallpaperManager provides androidWallpaperManagerWrapper,
            ) {
                val generalSettings: GeneralSettings? by viewModel.generalSettingsFlow.collectAsStateWithLifecycle(
                    initialValue = null,
                )

                val applicationTheme by produceApplicationThemeState(
                    theme = generalSettings?.theme,
                    systemBarsTheme = generalSettings?.systemBarsTheme,
                )

                val colorScheme by produceColorSchemeState(
                    theme = generalSettings?.theme,
                    colorSource = generalSettings?.colorSource,
                    customSeedColor = generalSettings?.customSeedColor,
                    colorSchemeSettings = generalSettings?.colorSchemeSettings,
                )

                MainContent(
                    systemBarsTheme = applicationTheme?.systemBarsTheme,
                    colorScheme = colorScheme,
                    pinItemRequest = pinItemRequest,
                    homeIntent = homeIntent,
                )
            }
        }
    }

    @Composable
    private fun MainContent(
        systemBarsTheme: Theme?,
        colorScheme: ColorScheme?,
        pinItemRequest: PinItemRequest,
        homeIntent: Intent,
    ) {
        when {
            systemBarsTheme == null || colorScheme == null -> {}

            else -> {
                val colorSchemeResolver = LocalMaterialColorSchemeResolver.current
                SideEffect {
                    handleEdgeToEdge(
                        theme = systemBarsTheme,
                        materialColorSchemeResolver = colorSchemeResolver,
                    )
                }

                MaterialTheme(colorScheme = colorScheme) {
                    PinScreen(
                        // Data and State
                        pinItemRequest = pinItemRequest,
                        // Callbacks
                        onDragStart = {
                            startActivity(homeIntent)
                            finish()
                        },
                        onFinish = ::finish,
                    )
                }
            }
        }
    }
}
