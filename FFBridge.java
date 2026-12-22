package com.zen.ffoverlay;

import android.content.Context;
import android.content.SharedPreferences;
import android.webkit.JavascriptInterface;

public class FFBridge {
    private static final boolean NATIVE_OK;

    static {
        boolean ok = false;
        try {
            System.loadLibrary("ffcheat");
            ok = true;
        } catch (Throwable t) {
            ok = false;
        }
        NATIVE_OK = ok;
    }

    private final SharedPreferences prefs;
    private final Context ctx;

    public FFBridge(Context ctx) {
        this.ctx = ctx;
        this.prefs = ctx.getSharedPreferences("ff_overlay", Context.MODE_PRIVATE);
    }

    private String prefsPath() {
        return ctx.getApplicationInfo().dataDir + "/shared_prefs/ff_overlay.xml";
    }

    private native void nativeInit(String prefsPath);

    private void reload() {
        if (!NATIVE_OK) return;
        try { nativeInit(prefsPath()); } catch (Throwable t) {}
    }

    private void put(String k, boolean v) {
        prefs.edit().putBoolean(k, v).apply();
        reload();
    }
    private void put(String k, int v) { prefs.edit().putInt(k, v).apply(); }
    private void put(String k, float v) { prefs.edit().putFloat(k, v).apply(); }
    private void put(String k, String v) { prefs.edit().putString(k, v).apply(); }

    @JavascriptInterface public void setAimbot(boolean v)   { put("aimbot", v); }
    @JavascriptInterface public void setEsp(boolean v)      { put("esp", v); }
    @JavascriptInterface public void setSpeed(boolean v)    { put("speed", v); }
    @JavascriptInterface public void setFov(int v)          { put("fov", v); }
    @JavascriptInterface public void setSmooth(float v)     { put("smooth", v); }
    @JavascriptInterface public void setNoRecoil(boolean v) { put("norecoil", v); }
    @JavascriptInterface public void setAimMode(String v)   { put("aimmode", v); }
    @JavascriptInterface public void setAutoHead(boolean v) { put("autohead", v); }
    @JavascriptInterface public void setMagic(boolean v)    { put("magic", v); }

    @JavascriptInterface
    public String getEntities() {
        return "[]";
    }
}
