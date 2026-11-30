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
package com.github.AlexIllinois2.neohome.activity.settings

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.github.AlexIllinois2.neohome.activity.main.MainActivity
import com.github.AlexIllinois2.neohome.designsystem.theme.getDefaultColorScheme
import com.github.AlexIllinois2.neohome.domain.model.userdata.GeneralSettings
import com.github.AlexIllinois2.neohome.domain.model.userdata.Theme
import com.github.AlexIllinois2.neohome.navigation.SettingsNavHost
import com.github.AlexIllinois2.neohome.platform.accessibilitymanager.AndroidAccessibilityManagerWrapper
import com.github.AlexIllinois2.neohome.platform.colorscheme.MaterialColorSchemeResolver
import com.github.AlexIllinois2.neohome.platform.locale.LocaleWrapper
import com.github.AlexIllinois2.neohome.platform.packagemanager.AndroidPackageManagerWrapper
import com.github.AlexIllinois2.neohome.platform.rolemanager.AndroidRoleManagerWrapper
import com.github.AlexIllinois2.neohome.platform.settings.AndroidSettingsWrapper
import com.github.AlexIllinois2.neohome.platform.wallpapermanager.AndroidWallpaperManagerWrapper
import com.github.AlexIllinois2.neohome.ui.local.LocalAccessibilityManager
import com.github.AlexIllinois2.neohome.ui.local.LocalLocaleWrapper
import com.github.AlexIllinois2.neohome.ui.local.LocalMaterialColorSchemeResolver
import com.github.AlexIllinois2.neohome.ui.local.LocalPackageManager
import com.github.AlexIllinois2.neohome.ui.local.LocalRoleManager
import com.github.AlexIllinois2.neohome.ui.local.LocalSettings
import com.github.AlexIllinois2.neohome.ui.local.LocalWallpaperManager
import com.github.AlexIllinois2.neohome.util.handleEdgeToEdge
import com.github.AlexIllinois2.neohome.util.produceApplicationThemeState
import com.github.AlexIllinois2.neohome.util.produceColorSchemeState
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class SettingsActivity : AppCompatActivity() {
    private val viewModel: SettingsActivityViewModel by viewModels()

    @Inject
    lateinit var androidPackageManagerWrapper: AndroidPackageManagerWrapper

    @Inject
    lateinit var androidRoleManagerWrapper: AndroidRoleManagerWrapper

    @Inject
    lateinit var androidSettingsWrapper: AndroidSettingsWrapper

    @Inject
    lateinit var androidAccessibilityManagerWrapper: AndroidAccessibilityManagerWrapper

    @Inject
    lateinit var localeWrapper: LocaleWrapper

    @Inject
    lateinit var materialColorSchemeResolver: MaterialColorSchemeResolver

    @Inject
    lateinit var androidWallpaperManagerWrapper: AndroidWallpaperManagerWrapper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            CompositionLocalProvider(
                LocalPackageManager provides androidPackageManagerWrapper,
                LocalRoleManager provides androidRoleManagerWrapper,
                LocalSettings provides androidSettingsWrapper,
                LocalAccessibilityManager provides androidAccessibilityManagerWrapper,
                LocalLocaleWrapper provides localeWrapper,
                LocalMaterialColorSchemeResolver provides materialColorSchemeResolver,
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
                )
            }
        }
    }

    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    @Composable
    private fun MainContent(
        systemBarsTheme: Theme?,
        colorScheme: ColorScheme?,
    ) {
        when {
            systemBarsTheme == null || colorScheme == null -> {
                SideEffect {
                    enableEdgeToEdge()
                }

                MaterialExpressiveTheme(
                    colorScheme = getDefaultColorScheme(isSystemInDarkTheme()),
                    motionScheme = MotionScheme.expressive(),
                ) {
                    Surface(modifier = Modifier.fillMaxSize()) {
                        Box(modifier = Modifier.fillMaxSize())
                    }
                }
            }

            else -> {
                val colorSchemeResolver = LocalMaterialColorSchemeResolver.current

                val navController = rememberNavController()

                SideEffect {
                    handleEdgeToEdge(
                        theme = systemBarsTheme,
                        materialColorSchemeResolver = colorSchemeResolver,
                    )
                }

                MaterialExpressiveTheme(
                    colorScheme = colorScheme,
                    motionScheme = MotionScheme.expressive(),
                ) {
                    Surface {
                        SettingsNavHost(
                            navController = navController,
                            onFinish = {
                                startActivity(Intent(this, MainActivity::class.java))

                                finish()
                            },
                        )
                    }
                }
            }
        }
    }
}
