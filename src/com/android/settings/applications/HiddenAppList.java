package com.android.settings.applications;

import android.app.AppLockManager;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.os.UserHandle;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/** One AppLock snapshot per list rebuild. Never apply personal rules to another profile. */
public final class HiddenAppList {
    private final int mUserId;
    private final Set<String> mPackages;

    public HiddenAppList(Context context) {
        mUserId = context.getUserId();
        AppLockManager manager = context.getSystemService(AppLockManager.class);
        mPackages = manager == null ? Collections.emptySet()
                : new HashSet<>(manager.getHiddenPackages());
    }

    public boolean contains(ApplicationInfo app) {
        return UserHandle.getUserId(app.uid) == mUserId && contains(app.packageName);
    }

    public boolean contains(String pkg) {
        return mPackages.contains(pkg);
    }
}
