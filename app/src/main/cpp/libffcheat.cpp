#include <jni.h>
#include <dlfcn.h>
#include <android/log.h>
#include <cstring>
#include <cstdio>

#define LOG_TAG "ffcheat"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

static char g_prefsPath[512] = {0};

static bool load_il2cpp() {
    void* h = dlopen("libil2cpp.so", RTLD_NOW);
    if (!h) {
        LOGE("libil2cpp.so not found: %s", dlerror());
        return false;
    }
    LOGI("libil2cpp.so loaded at %p", h);
    return true;
}

// versi awal: cuma cek lib + simpan path prefs.
// hook headshot nyusul setelah base ini kebuild & ke-load.
static void apply_flags() {
    if (g_prefsPath[0] == 0) return;
    FILE* f = fopen(g_prefsPath, "rb");
    if (!f) { LOGE("prefs not readable: %s", g_prefsPath); return; }
    fclose(f);
    LOGI("prefs ok, flags read from %s", g_prefsPath);
    load_il2cpp();
}

extern "C" JNIEXPORT void JNICALL
Java_com_zen_ffoverlay_FFBridge_nativeInit(JNIEnv* env, jobject thiz, jstring prefsPath) {
    if (!prefsPath) return;
    const char* p = env->GetStringUTFChars(prefsPath, nullptr);
    if (p) {
        strncpy(g_prefsPath, p, sizeof(g_prefsPath) - 1);
        env->ReleaseStringUTFChars(prefsPath, p);
    }
    apply_flags();
}

extern "C" JNIEXPORT jint JNICALL
JNI_OnLoad(JavaVM* vm, void* reserved) {
    LOGI("ffcheat loaded");
    return JNI_VERSION_1_6;
}
