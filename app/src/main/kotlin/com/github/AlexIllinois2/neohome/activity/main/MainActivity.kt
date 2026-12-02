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
package com.github.AlexIllinois2.neohome.activity.main

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.hardware.display.DisplayManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Display
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.github.AlexIllinois2.neohome.activity.settings.SettingsActivity
import com.github.AlexIllinois2.neohome.domain.model.userdata.Theme
import com.github.AlexIllinois2.neohome.navigation.MainNavHost
import com.github.AlexIllinois2.neohome.platform.accessibilitymanager.AndroidAccessibilityManagerWrapper
import com.github.AlexIllinois2.neohome.platform.colorscheme.MaterialColorSchemeResolver
import com.github.AlexIllinois2.neohome.platform.iconpackmanager.AndroidIconPackManager
import com.github.AlexIllinois2.neohome.platform.imageserializer.AndroidImageSerializer
import com.github.AlexIllinois2.neohome.platform.launcherapps.AndroidLauncherAppsWrapper
import com.github.AlexIllinois2.neohome.platform.launcherapps.PinItemRequestWrapper
import com.github.AlexIllinois2.neohome.platform.packagemanager.AndroidPackageManagerWrapper
import com.github.AlexIllinois2.neohome.platform.rolemanager.AndroidRoleManagerWrapper
import com.github.AlexIllinois2.neohome.platform.settings.AndroidSettingsWrapper
import com.github.AlexIllinois2.neohome.platform.statusbarmanager.AndroidStatusBarManagerWrapper
import com.github.AlexIllinois2.neohome.platform.usermanager.AndroidUserManagerWrapper
import com.github.AlexIllinois2.neohome.platform.wallpapermanager.AndroidWallpaperManagerWrapper
import com.github.AlexIllinois2.neohome.platform.widgetmanager.AndroidAppWidgetHostWrapper
import com.github.AlexIllinois2.neohome.platform.widgetmanager.AndroidAppWidgetManagerWrapper
import com.github.AlexIllinois2.neohome.ui.local.LocalAccessibilityManager
import com.github.AlexIllinois2.neohome.ui.local.LocalAppWidgetHost
import com.github.AlexIllinois2.neohome.ui.local.LocalAppWidgetManager
import com.github.AlexIllinois2.neohome.ui.local.LocalIconPackManager
import com.github.AlexIllinois2.neohome.ui.local.LocalImageSerializer
import com.github.AlexIllinois2.neohome.ui.local.LocalLauncherApps
import com.github.AlexIllinois2.neohome.ui.local.LocalMaterialColorSchemeResolver
import com.github.AlexIllinois2.neohome.ui.local.LocalPackageManager
import com.github.AlexIllinois2.neohome.ui.local.LocalPinItemRequest
import com.github.AlexIllinois2.neohome.ui.local.LocalRoleManager
import com.github.AlexIllinois2.neohome.ui.local.LocalSettings
import com.github.AlexIllinois2.neohome.ui.local.LocalStatusBarManager
import com.github.AlexIllinois2.neohome.ui.local.LocalUserManager
import com.github.AlexIllinois2.neohome.ui.local.LocalWallpaperManager
import com.github.AlexIllinois2.neohome.util.produceApplicationThemeState
import com.github.AlexIllinois2.neohome.util.produceColorSchemeState
import com.github.AlexIllinois2.neohome.util.produceIsLightSystemBarsState
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    @Inject
    lateinit var androidAppWidgetHostWrapper: AndroidAppWidgetHostWrapper

    @Inject
    lateinit var androidAppWidgetManagerWrapper: AndroidAppWidgetManagerWrapper

    @Inject
    lateinit var androidLauncherAppsWrapper: AndroidLauncherAppsWrapper

    @Inject
    lateinit var pinItemRequestWrapper: PinItemRequestWrapper

    @Inject
    lateinit var androidWallpaperManagerWrapper: AndroidWallpaperManagerWrapper

    @Inject
    lateinit var androidPackageManagerWrapper: AndroidPackageManagerWrapper

    @Inject
    lateinit var androidRoleManagerWrapper: AndroidRoleManagerWrapper

    @Inject
    lateinit var imageSerializer: AndroidImageSerializer

    @Inject
    lateinit var materialColorSchemeResolver: MaterialColorSchemeResolver

    @Inject
    lateinit var androidUserManagerWrapper: AndroidUserManagerWrapper

    @Inject
    lateinit var androidSettingsWrapper: AndroidSettingsWrapper

    @Inject
    lateinit var androidIconPackManager: AndroidIconPackManager

    @Inject
    lateinit var androidAccessibilityManagerWrapper: AndroidAccessibilityManagerWrapper

    @Inject
    lateinit var androidStatusBarManagerWrapper: AndroidStatusBarManagerWrapper

    private val viewModel: MainActivityViewModel by viewModels()

    private var configureResultCode by mutableStateOf<Int?>(null)

    private companion object {
        const val ROTATION_REAPPLY_DELAY_MS = 300L
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            CompositionLocalProvider(
                LocalAppWidgetHost provides androidAppWidgetHostWrapper,
                LocalAppWidgetManager provides androidAppWidgetManagerWrapper,
                LocalLauncherApps provides androidLauncherAppsWrapper,
                LocalPinItemRequest provides pinItemRequestWrapper,
                LocalWallpaperManager provides androidWallpaperManagerWrapper,
                LocalPackageManager provides androidPackageManagerWrapper,
                LocalRoleManager provides androidRoleManagerWrapper,
                LocalImageSerializer provides imageSerializer,
                LocalMaterialColorSchemeResolver provides materialColorSchemeResolver,
                LocalUserManager provides androidUserManagerWrapper,
                LocalSettings provides androidSettingsWrapper,
                LocalIconPackManager provides androidIconPackManager,
                LocalAccessibilityManager provides androidAccessibilityManagerWrapper,
                LocalStatusBarManager provides androidStatusBarManagerWrapper,
            ) {
                val generalSettings by viewModel.generalSettingsFlow.collectAsStateWithLifecycle(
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
                    theme = generalSettings?.theme,
                    systemBarsTheme = applicationTheme?.systemBarsTheme,
                    colorScheme = colorScheme,
                )
            }
        }
    }

    @Suppress("DEPRECATION")
    @Deprecated("This method has been deprecated in favor of using the Activity Result API\n      which brings increased type safety via an {@link ActivityResultContract} and the prebuilt\n      contracts for common intents available in\n      {@link androidx.activity.result.contract.ActivityResultContracts}, provides hooks for\n      testing, and allow receiving results in separate, testable classes independent from your\n      activity. Use\n      {@link #registerForActivityResult(ActivityResultContract, ActivityResultCallback)}\n      with the appropriate {@link ActivityResultContract} and handling the result in the\n      {@link ActivityResultCallback#onActivityResult(Object) callback}.")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == AndroidAppWidgetHostWrapper.CONFIGURE_REQUEST_CODE) {
            configureResultCode = resultCode
        }
    }

    @Composable
    private fun MainContent(
        theme: Theme?,
        systemBarsTheme: Theme?,
        colorScheme: ColorScheme?,
    ) {
        when {
            systemBarsTheme == null || colorScheme == null -> {
                SideEffect {
                    enableEdgeToEdge()
                }
            }

            else -> {
                val navController = rememberNavController()

                // 桌面的系统栏外观（图标明暗 + 导航栏透明）以壁纸为准，作为唯一事实来源。
                // 之前这里用一个无 key 的 SideEffect 调 handleEdgeToEdge，每次重组都会
                // 重新执行：Theme.System 时 enableEdgeToEdge() 的默认导航栏样式带约
                // 90% 不透明的白色 scrim、图标明暗跟随系统深色模式，把壁纸驱动的
                // 正确外观覆盖掉，造成“状态栏图标变黑、传统导航栏变不透明”的
                // 间歇性沉浸失效。
                val isLightSystemBars by produceIsLightSystemBarsState(
                    theme = theme,
                )

                val context = LocalContext.current

                DisposableEffect(isLightSystemBars) {
                    fun applySystemBars() {
                        when (val isLight = isLightSystemBars) {
                            null -> enableEdgeToEdge()

                            else -> {
                                // 亮色系统栏 = 深色图标；两种样式都用透明 scrim，
                                // 传统三键导航栏保持透明沉浸。
                                val style = if (isLight) {
                                    SystemBarStyle.light(
                                        scrim = Color.TRANSPARENT,
                                        darkScrim = Color.TRANSPARENT,
                                    )
                                } else {
                                    SystemBarStyle.dark(scrim = Color.TRANSPARENT)
                                }

                                enableEdgeToEdge(
                                    statusBarStyle = style,
                                    navigationBarStyle = style,
                                )

                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                    window.isNavigationBarContrastEnforced = false
                                }
                            }
                        }
                    }

                    applySystemBars()

                    // 部分场景（从其他应用返回、壁纸切换过渡等）系统可能重置窗口的
                    // 系统栏外观，回到桌面时重新申明一次。
                    val lifecycleObserver = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME) {
                            applySystemBars()
                        }
                    }

                    lifecycle.addObserver(lifecycleObserver)

                    // 180° 旋转（竖屏 ↔ 倒立竖屏）不会触发 Activity 重建，也不触发
                    // ON_RESUME，但系统在旋转过程中可能重置窗口的系统栏外观，导致
                    // 状态栏图标 / 传统导航栏透明度失效。监听 Display 旋转变化，
                    // 旋转后重新申明；立即申明一次之外再延迟补申明一次，覆盖系统
                    // 在旋转完成后才重置外观的时序。
                    val mainHandler = Handler(Looper.getMainLooper())

                    val displayManager =
                        context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager

                    var lastRotation = displayManager.getDisplay(
                        Display.DEFAULT_DISPLAY,
                    )?.rotation

                    val displayListener = object : DisplayManager.DisplayListener {
                        override fun onDisplayChanged(displayId: Int) {
                            val rotation = displayManager.getDisplay(displayId)?.rotation

                            if (rotation != null && rotation != lastRotation) {
                                lastRotation = rotation

                                applySystemBars()

                                mainHandler.postDelayed(
                                    {
                                        applySystemBars()
                                    },
                                    ROTATION_REAPPLY_DELAY_MS,
                                )
                            }
                        }

                        override fun onDisplayAdded(displayId: Int) {}

                        override fun onDisplayRemoved(displayId: Int) {}
                    }

                    displayManager.registerDisplayListener(
                        displayListener,
                        mainHandler,
                    )

                    onDispose {
                        mainHandler.removeCallbacksAndMessages(null)
                        displayManager.unregisterDisplayListener(displayListener)
                        lifecycle.removeObserver(lifecycleObserver)
                    }
                }

                MaterialTheme(colorScheme = colorScheme) {
                    MainNavHost(
                        configureResultCode = configureResultCode,
                        navController = navController,
                        onResetConfigureResultCode = {
                            configureResultCode = null
                        },
                        onSettings = {
                            startActivity(Intent(this, SettingsActivity::class.java))
                        },
                    )
                }
            }
        }
    }
}
