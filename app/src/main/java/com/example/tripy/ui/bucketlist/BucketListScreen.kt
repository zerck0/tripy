package com.example.tripy.ui.bucketlist

import androidx.compose.runtime.Composable
import com.example.tripy.ui.components.TabTopBar

// Coquille provisoire (étape Journal).
@Composable
fun BucketListScreen(onOpenProfile: () -> Unit) {
    TabTopBar(title = "Bucket list", onOpenProfile = onOpenProfile)
}
