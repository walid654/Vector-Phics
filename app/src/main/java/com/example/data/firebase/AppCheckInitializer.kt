package com.example.data.firebase

import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.example.BuildConfig
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory

private const val TAG = "AppCheckInit"
private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

fun isFirebaseConfigured(context: Context): Boolean =
  try {
    FirebaseApp.getApps(context).isNotEmpty() || FirebaseApp.initializeApp(context) != null
  } catch (_: Exception) {
    false
  }

fun configureAppCheck(context: Context, intent: Intent?) {
  try {
    val firebaseApp = if (FirebaseApp.getApps(context).isEmpty()) {
      FirebaseApp.initializeApp(context)
    } else {
      FirebaseApp.getInstance()
    }
    if (firebaseApp == null) {
      if (BuildConfig.DEBUG) Log.i(TAG, "FirebaseApp is not configured; skipping App Check initialization.")
      return
    }

    if (BuildConfig.DEBUG) {
      val persistenceKey = firebaseApp.persistenceKey
      val prefs =
        context.getSharedPreferences(
          "$DEBUG_STORE_PREFIX$persistenceKey",
          Context.MODE_PRIVATE,
        )
      val debugToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)
      if (!debugToken.isNullOrEmpty()) {
        // Synchronous commit() avoids race conditions with DebugAppCheckProviderFactory
        prefs.edit().putString(DEBUG_SECRET_KEY, debugToken).commit()
        Log.d(TAG, "App Check debug secret configured successfully.")
        FirebaseAppCheck.getInstance()
          .installAppCheckProviderFactory(DebugAppCheckProviderFactory.getInstance())
        Log.d(TAG, "DebugAppCheckProviderFactory installed.")
        return
      }

      val hasPersistedDebugSecret = !prefs.getString(DEBUG_SECRET_KEY, null).isNullOrEmpty()
      val siteKey = resolveRecaptchaSiteKey(context)
      if (!hasPersistedDebugSecret && !isProbablyEmulator() && !siteKey.isNullOrBlank()) {
        // Real device sideloaded APK with no debug secret: use reCAPTCHA Enterprise key so network AI works
        FirebaseAppCheck.getInstance()
          .installAppCheckProviderFactory(RecaptchaAppCheckProviderFactory.getInstance(siteKey))
        Log.d(TAG, "RecaptchaAppCheckProviderFactory installed for standalone device.")
      } else {
        if (!hasPersistedDebugSecret) {
          Log.w(TAG, "No debug token found in Intent extra.")
        }
        FirebaseAppCheck.getInstance()
          .installAppCheckProviderFactory(DebugAppCheckProviderFactory.getInstance())
        Log.d(TAG, "DebugAppCheckProviderFactory installed.")
      }
    } else {
      val siteKey = resolveRecaptchaSiteKey(context)
      if (!siteKey.isNullOrBlank()) {
        FirebaseAppCheck.getInstance()
          .installAppCheckProviderFactory(RecaptchaAppCheckProviderFactory.getInstance(siteKey))
      } else {
        Log.e(TAG, "recaptcha_site_key string resource not found or blank.")
      }
    }
  } catch (e: Exception) {
    Log.e(TAG, "Failed to initialize Firebase App Check", e)
  }
}

private fun resolveRecaptchaSiteKey(context: Context): String? {
  val resId =
    context.resources.getIdentifier(RECAPTCHA_SITE_KEY_RES, "string", context.packageName)
  if (resId == 0) return null
  return context.getString(resId).trim().takeIf { it.isNotBlank() }
}

private fun isProbablyEmulator(): Boolean =
  (Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic")) ||
    Build.FINGERPRINT.startsWith("generic") ||
    Build.FINGERPRINT.startsWith("unknown") ||
    Build.HARDWARE.contains("goldfish") ||
    Build.HARDWARE.contains("ranchu") ||
    Build.MODEL.contains("google_sdk") ||
    Build.MODEL.contains("Emulator") ||
    Build.MODEL.contains("Android SDK built for") ||
    Build.MANUFACTURER.contains("Genymotion") ||
    Build.PRODUCT.contains("sdk_gphone") ||
    Build.PRODUCT.contains("emulator") ||
    Build.PRODUCT.contains("simulator")

