# The JavaScript bridge is called from the page by name, so keep every
# @JavascriptInterface member if minification is ever enabled.
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}
-keep class cc.hotpic.browser.PayloadBridge { *; }

# WebView JavaScript callbacks reference these names reflectively.
-keepattributes JavascriptInterface
-keepattributes *Annotation*

# Keep Media3 / OkHttp platform classes that R8 cannot see.
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
