plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
 namespace="com.readnest.app"
 compileSdk=35
 defaultConfig { applicationId="com.readnest.app"; minSdk=23; targetSdk=35; versionCode=1; versionName="1.0.0"; testInstrumentationRunner="androidx.test.runner.AndroidJUnitRunner" }
 buildTypes { debug { applicationIdSuffix=".debug"; versionNameSuffix="-debug" }; release { isMinifyEnabled=false } }
 compileOptions { sourceCompatibility=JavaVersion.VERSION_17; targetCompatibility=JavaVersion.VERSION_17 }
 kotlinOptions { jvmTarget="17" }
}
dependencies {
 testImplementation("junit:junit:4.13.2")
 androidTestImplementation("androidx.test:runner:1.6.2")
 androidTestImplementation("androidx.test:core:1.6.1")
 androidTestImplementation("androidx.test.ext:junit:1.2.1")
}