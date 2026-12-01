package com.paras.trackit.presentation.onboarding

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.paras.trackit.R
import com.paras.trackit.core.analytics.AnalyticsScreenClasses
import com.paras.trackit.core.analytics.AnalyticsScreenNames
import com.paras.trackit.core.analytics.TrackScreenView
import com.paras.trackit.core.ui.components.generic.ExpenseButton
import com.paras.trackit.core.ui.components.generic.ExpenseButtonType
import com.paras.trackit.core.util.htmlStringResource
import com.paras.trackit.presentation.navigation.Route
import kotlinx.coroutines.flow.collectLatest

@Composable
fun OnboardingScreen(
    navHostController: NavHostController,
    innerPadding: PaddingValues,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val state = viewModel.state.collectAsStateWithLifecycle()

    TrackScreenView(
        screenName = AnalyticsScreenNames.ONBOARDING_SCREEN,
        screenClass = AnalyticsScreenClasses.ONBOARDING_SCREEN,
        analyticsTracker = viewModel.analyticsTracker
    )
    LaunchedEffect(Unit) {
        viewModel.effect.collectLatest {
            when (it) {
                is OnboardingEffect.NavigateToHome -> {
                    navHostController.navigate(Route.Home.route) {
                        popUpTo(Route.Onboarding.route) {
                            inclusive = true
                        }
                    }
                }
            }
        }
    }
    OnboardingView(
        innerPadding = innerPadding,
        state = state.value,
        onSkipClicked = {
            viewModel.sendIntent(OnboardingIntent.Skip)
        },
        onCtaClicked = {
            viewModel.sendIntent(OnboardingIntent.NextPage(it))
        }
    )
}

@Composable
private fun OnboardingView(
    innerPadding: PaddingValues,
    state: OnboardingState,
    onSkipClicked: () -> Unit,
    onCtaClicked: (Int) -> Unit
) {
    val currentImage = state.images.getOrElse(state.currentPage) { state.images.first() }
    val currentTitleRes = state.titles.getOrElse(state.currentPage) { state.titles.first() }
    val currentDescRes =
        state.descriptions.getOrElse(state.currentPage) { state.descriptions.first() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                top = innerPadding.calculateTopPadding(),
                bottom = innerPadding.calculateBottomPadding()
            )
            .padding(16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            if (state.shouldShowSkip) {
                TextButton(onClick = onSkipClicked) {
                    Text(
                        text = stringResource(R.string.skip),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = true),
            verticalArrangement = Arrangement.SpaceAround,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AsyncImage(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9),
                    model = currentImage,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = stringResource(currentTitleRes),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = htmlStringResource(currentDescRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
            }
        }
        ExpenseButton(
            modifier = Modifier.fillMaxWidth(),
            buttonText = stringResource(state.buttonText),
            buttonType = ExpenseButtonType.Default,
            onClick = { onCtaClicked(state.currentPage) }
        )
    }
}

@Composable
@Preview
private fun OnboardingPreview() {
    OnboardingView(
        innerPadding = PaddingValues(10.dp),
        state = OnboardingState(),
        onSkipClicked = {},
        onCtaClicked = {}
    )
}