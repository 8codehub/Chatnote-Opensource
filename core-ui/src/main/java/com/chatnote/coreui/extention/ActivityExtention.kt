package com.chatnote.coreui.extention

import android.app.Activity
import com.google.android.play.core.review.ReviewManager

fun Activity.launchInAppReview(
    reviewManagerProvider: () -> ReviewManager
) {
    val reviewManager = reviewManagerProvider()

    reviewManager.requestReviewFlow().addOnCompleteListener { task ->
        if (task.isSuccessful) {
            reviewManager.launchReviewFlow(this, task.result)
        }
    }
}
