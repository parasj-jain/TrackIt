package com.paras.trackit.presentation.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.paras.trackit.R
import com.paras.trackit.core.analytics.AnalyticsScreenClasses
import com.paras.trackit.core.analytics.AnalyticsScreenNames
import com.paras.trackit.core.analytics.TrackScreenView
import com.paras.trackit.core.util.htmlStringResource
import com.paras.trackit.presentation.navigation.Route
import kotlinx.coroutines.flow.collectLatest

@Composable
fun SplashScreen(
    navHostController: NavHostController,
    innerPadding: PaddingValues,
    viewModel: SplashViewModel = hiltViewModel()
) {
    TrackScreenView(
        screenName = AnalyticsScreenNames.SPLASH_SCREEN,
        screenClass = AnalyticsScreenClasses.SPLASH_SCREEN,
        analyticsTracker = viewModel.analyticsTracker
    )

    LaunchedEffect(Unit) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is SplashEffect.Navigate -> {
                    navHostController.navigate(effect.route.route) {
                        popUpTo(Route.Splash.route) {
                            inclusive = true
                        }
                    }
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.sendIntent(SplashIntent.LoadData)
    }
    SplashView(
        innerPadding = innerPadding
    )
}

@Composable
private fun SplashView(
    innerPadding: PaddingValues
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(
                top = innerPadding.calculateTopPadding(),
                bottom = innerPadding.calculateBottomPadding()
            )
            .padding(all = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.displayLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = htmlStringResource(R.string.app_tagline),
                textAlign = TextAlign.Center,
                lineHeight = 20.sp,
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.primary
            )
            AsyncImage(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16 / 9f),
                model = R.drawable.trackit_splash,
                contentDescription = stringResource(R.string.app_tagline)
            )
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

@Composable
@Preview
private fun SplashPreview() {
    SplashView(
        innerPadding = PaddingValues(10.dp)
    )
}