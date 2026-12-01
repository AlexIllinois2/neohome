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
plugins {
    alias(libs.plugins.com.github.alexillinois2.neohome.application)
    alias(libs.plugins.com.github.alexillinois2.neohome.hilt)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.github.AlexIllinois2.neohome"

    defaultConfig {
        applicationId = "com.github.AlexIllinois2.neohome"
        versionCode = 117
        versionName = "1.1.7-alpha"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )

            // AGP 在 release 没有签名配置时不会生成 installRelease 任务（未签名 APK 无法安装）。
            // 本地用 debug 密钥签名以便直接安装 release 变体；CI 中的正式签名由 Release
            // workflow（r0adkll/sign-android-release）完成，通过 CI 环境变量跳过本地签名。
            if (System.getenv("CI") == null) {
                signingConfig = signingConfigs.getByName("debug")
            }
        }
    }
}

dependencies {
    // Projects
    implementation(projects.data.repository)
    implementation(projects.designSystem)
    implementation(projects.domain.common)
    implementation(projects.domain.platform)
    implementation(projects.domain.model)
    implementation(projects.domain.repository)
    implementation(projects.feature.action)
    implementation(projects.feature.editApplicationInfo)
    implementation(projects.feature.editFolderApplicationInfo)
    implementation(projects.feature.editGridItem)
    implementation(projects.feature.home)
    implementation(projects.feature.pin)
    implementation(projects.feature.settings.experimental)
    implementation(projects.feature.settings.folder)
    implementation(projects.feature.settings.general)
    implementation(projects.feature.settings.gestures)
    implementation(projects.feature.settings.home)
    implementation(projects.feature.settings.settings)
    implementation(projects.platform)
    implementation(projects.ui)

    // Libraries
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.kotlinx.serialization.json)

    // Tests
    androidTestImplementation(libs.androidx.test.core.ktx)
    androidTestImplementation(libs.androidx.test.ext.junit.ktx)
    androidTestImplementation(libs.androidx.test.rules)
    androidTestImplementation(libs.androidx.test.runner)
}