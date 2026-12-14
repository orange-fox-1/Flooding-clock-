package com.example.model

import android.graphics.drawable.Drawable

data class InstalledAppInfo(
    val packageName: String,
    val label: String,
    val activityName: String,
    val icon: Drawable?
)
