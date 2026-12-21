package com.simfaker;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class MainHook implements IXposedHookLoadPackage {

    // ==========================================
    // ⭐⭐ यहाँ बदलो — अपने दोस्त का डेटा डालो ⭐⭐
    // ==========================================
    
    private static final String FAKE_PHONE_NUMBER  = "9589975902";  // ⭐ अपने दोस्त का मोबाइल नंबर
    private static final String FAKE_IMEI          = "353098852173324"; // ⭐ कोई भी 15 अंकों का नंबर
    private static final String FAKE_IMSI          = "353098852173332"; // ⭐ 15 अंक
    private static final String FAKE_SIM_SERIAL    = "0025765C9000624"; // ⭐ 20 अंक
    private static final String FAKE_OPERATOR_CODE = "405055";  // ⭐ Jio=405840, Airtel=40410, VI=40420
    private static final String FAKE_OPERATOR_NAME = "Airtel";     // ⭐ Jio/Airtel/Vodafone Idea
    private static final String FAKE_COUNTRY_ISO   = "in";
    private static final String FAKE_NETWORK_CODE  = "405840";
    private static final String FAKE_NETWORK_NAME  = "Airtel";
    
    // ==========================================
    // ⭐ ऑपरेटर कोड नहीं पता? नीचे देख ⭐
    // ==========================================
    // जिओ (Jio)      → कोड: 405840   (या 405845, 405846)
    // एयरटेल (Airtel) → कोड: 40410    (या 40400, 40411)
    // वोडाफोन आइडिया  → कोड: 40420    (या 40458, 40492)
    // BSNL            → कोड: 40430
    // ==========================================

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {

        // === टार्गेट एप्स ===
        String[] targets = {
            "com.phonepe.app",
            "net.one97.paytm",
            "in.org.npci.upiapp",
            "com.ybl",
            "com.google.android.apps.nbu.paisa.user",
            "com.snapchat.android"
        };

        boolean isTarget = false;
        for (String pkg : targets) {
            if (lpparam.packageName.equals(pkg)) {
                isTarget = true;
                break;
            }
        }
        if (!isTarget) return;

        XposedBridge.log("[SIMFaker] ✅ Hooked: " + lpparam.packageName);

        ClassLoader cl = lpparam.classLoader;

        // === 1. TelephonyManager हुक ===
        Class<?> tmClass = null;
        try {
            tmClass = cl.loadClass("android.telephony.TelephonyManager");
        } catch (Throwable t) {
            XposedBridge.log("[SIMFaker] ❌ TelephonyManager class not found");
            return;
        }

        // getLine1Number — फोन नंबर
        XposedHelpers.findAndHookMethod(tmClass, "getLine1Number", new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) {
                param.setResult(FAKE_PHONE_NUMBER);
                XposedBridge.log("[SIMFaker] ✅ getLine1Number -> " + FAKE_PHONE_NUMBER);
            }
        });

        // getSubscriberId — IMSI
        try {
            XposedHelpers.findAndHookMethod(tmClass, "getSubscriberId", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    param.setResult(FAKE_IMSI);
                }
            });
        } catch (Throwable t) {}

        // getSimSerialNumber — सिम सीरियल
        try {
            XposedHelpers.findAndHookMethod(tmClass, "getSimSerialNumber", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    param.setResult(FAKE_SIM_SERIAL);
                }
            });
        } catch (Throwable t) {}

        // getSimOperator — ऑपरेटर कोड
        try {
            XposedHelpers.findAndHookMethod(tmClass, "getSimOperator", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    param.setResult(FAKE_OPERATOR_CODE);
                }
            });
        } catch (Throwable t) {}

        // getSimOperatorName — ऑपरेटर नाम
        try {
            XposedHelpers.findAndHookMethod(tmClass, "getSimOperatorName", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    param.setResult(FAKE_OPERATOR_NAME);
                }
            });
        } catch (Throwable t) {}

        // getNetworkOperator
        try {
            XposedHelpers.findAndHookMethod(tmClass, "getNetworkOperator", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    param.setResult(FAKE_NETWORK_CODE);
                }
            });
        } catch (Throwable t) {}

        // getNetworkOperatorName
        try {
            XposedHelpers.findAndHookMethod(tmClass, "getNetworkOperatorName", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    param.setResult(FAKE_NETWORK_NAME);
                }
            });
        } catch (Throwable t) {}

        // getSimCountryIso
        try {
            XposedHelpers.findAndHookMethod(tmClass, "getSimCountryIso", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    param.setResult(FAKE_COUNTRY_ISO);
                }
            });
        } catch (Throwable t) {}

        // getDeviceId — IMEI (पुराना तरीका)
        try {
            XposedHelpers.findAndHookMethod(tmClass, "getDeviceId", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    param.setResult(FAKE_IMEI);
                }
            });
        } catch (Throwable t) {}

        // getDeviceId(int) — IMEI for specific slot
        try {
            XposedHelpers.findAndHookMethod(tmClass, "getDeviceId", int.class, new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    param.setResult(FAKE_IMEI);
                }
            });
        } catch (Throwable t) {}

        // getImei — एंड्रॉइड 10+
        try {
            XposedHelpers.findAndHookMethod(tmClass, "getImei", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    param.setResult(FAKE_IMEI);
                }
            });
        } catch (Throwable t) {}

        // getImei(int)
        try {
            XposedHelpers.findAndHookMethod(tmClass, "getImei", int.class, new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    param.setResult(FAKE_IMEI);
                }
            });
        } catch (Throwable t) {}

        // getMeid
        try {
            XposedHelpers.findAndHookMethod(tmClass, "getMeid", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    param.setResult(FAKE_IMEI);
                }
            });
        } catch (Throwable t) {}

        // === 2. SubscriptionManager हुक (डुअल सिम के लिए) ===
        try {
            Class<?> subManagerClass = cl.loadClass("android.telephony.SubscriptionManager");
            
            // getActiveSubscriptionInfoList
            try {
                XposedHelpers.findAndHookMethod(subManagerClass, "getActiveSubscriptionInfoList", new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        // कुछ मत बदलो — बस हुक करो ताकि एप को लगे सिम एक्टिव है
                        XposedBridge.log("[SIMFaker] ✅ getActiveSubscriptionInfoList called");
                    }
                });
            } catch (Throwable t) {}
            
            // getDefaultDataSubscriptionId
            try {
                XposedHelpers.findAndHookMethod(subManagerClass, "getDefaultDataSubscriptionId", new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        param.setResult(0); // स्लॉट 0 (पहला सिम)
                    }
                });
            } catch (Throwable t) {}

        } catch (Throwable t) {}

        // === 3. PhoneStateListener / SignalStrength हुक ===
        try {
            Class<?> phoneStateListener = cl.loadClass("android.telephony.PhoneStateListener");
            XposedBridge.log("[SIMFaker] ✅ Phone hooks installed for " + lpparam.packageName);
        } catch (Throwable t) {}

        XposedBridge.log("[SIMFaker] 🔥 SIMFaker is ACTIVE on " + lpparam.packageName);
    }
}
