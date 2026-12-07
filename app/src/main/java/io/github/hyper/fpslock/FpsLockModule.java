// SPDX-License-Identifier: AGPL-3.0-only
package io.github.hyper.fpslock;

import android.content.pm.ApplicationInfo;
import android.util.Log;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import io.github.libxposed.api.XposedModule;

public final class FpsLockModule extends XposedModule {
    private static final String TAG = "HyperFpsLock";
    private static final String POWERKEEPER = "com.miui.powerkeeper";
    private static final String DISPLAY_POLICY = POWERKEEPER + ".statemachine.DisplayFrameSetting";

    @Override
    public void onPackageReady(PackageReadyParam param) {
        if (!POWERKEEPER.equals(param.getPackageName())) {
            return;
        }
        int systemFlags = ApplicationInfo.FLAG_SYSTEM | ApplicationInfo.FLAG_UPDATED_SYSTEM_APP;
        if ((param.getApplicationInfo().flags & systemFlags) == 0) {
            log(Log.INFO, TAG, "Skipped: PowerKeeper is not a system app.");
            return;
        }

        try {
            Class<?> policy = Class.forName(DISPLAY_POLICY, false, param.getClassLoader());
            // The two-argument overload is a separate path and must remain untouched.
            Method entry = policy.getDeclaredMethod("setScreenEffect", String.class, int.class, int.class);
            int unsupported = Modifier.STATIC | Modifier.NATIVE | Modifier.ABSTRACT;
            if (entry.getReturnType() != void.class || entry.isSynthetic()
                    || (entry.getModifiers() & unsupported) != 0) {
                log(Log.WARN, TAG, "Skipped: PowerKeeper display policy signature changed.");
                return;
            }
            hook(entry).intercept(ignored -> null);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            log(Log.WARN, TAG, "Skipped: PowerKeeper display policy entry unavailable.", e);
            return;
        }
        log(Log.INFO, TAG, "Hook installed: PowerKeeper display policy entry.");
    }
}
