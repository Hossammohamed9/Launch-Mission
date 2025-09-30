package com.challenge.selaunchmission.common.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.challenge.selaunchmission.R
import com.challenge.selaunchmission.common.presentation.compose.PreviewTheme

@Composable
fun ThemeLoader(
    modifier: Modifier = Modifier,
) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.loader))
    LottieAnimation(
        modifier = modifier
            .testTag("loadingState"),
        composition = composition,
        iterations =  LottieConstants.IterateForever,
    )
}

@PreviewLightDark
@Composable
fun ThemeLoaderPreview() {
    PreviewTheme {
        ThemeLoader()
    }
}
