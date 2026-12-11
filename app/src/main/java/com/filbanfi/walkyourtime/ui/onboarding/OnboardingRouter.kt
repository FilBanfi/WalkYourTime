package com.filbanfi.walkyourtime.ui.onboarding

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import com.filbanfi.walkyourtime.OnboardingActivity
import com.filbanfi.walkyourtime.R
import com.filbanfi.walkyourtime.ui.theme.EmphasizedDecelerate
import com.filbanfi.walkyourtime.ui.theme.EmphasizedAccelerate

@Composable
fun OnboardingRouter(
    step: OnboardingActivity.OnboardingStep,
    onNext: () -> Unit,
    onRequestStepsPermission: () -> Unit,
    onRequestNotificationsPermission: () -> Unit,
    onRequestBatteryOptimization: () -> Unit,
    onRequestAccessibilityPermission: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onPrivacyAccepted: () -> Unit,
    onFinish: () -> Unit
) {
    AnimatedContent(
        targetState = step,
        transitionSpec = {
            (slideInHorizontally(animationSpec = tween(600, easing = EmphasizedDecelerate)) { it } + fadeIn(tween(400)))
                .togetherWith(
                    slideOutHorizontally(
                        animationSpec = tween(
                            600,
                            easing = EmphasizedAccelerate
                        )
                    ) { -it } + fadeOut(tween(400)))
        },
        label = "onboarding_transition"
    ) { currentStep ->
        when (currentStep) {
            OnboardingActivity.OnboardingStep.Welcome -> {
                OnboardingWelcomeScreen(onNext = onNext)
            }

            OnboardingActivity.OnboardingStep.StepsPermission -> {
                OnboardingPermissionScreen(
                    titleRes = R.string.onboarding_steps_title,
                    descriptionRes = R.string.onboarding_steps_description,
                    heroImageRes = R.drawable.onboarding_steps_hero,
                    buttonTextRes = R.string.onboarding_grant_button,
                    onRequestPermission = onRequestStepsPermission,
                    onPermissionAlreadyGranted = onNext
                )
            }

            OnboardingActivity.OnboardingStep.NotificationsPermission -> {
                OnboardingPermissionScreen(
                    titleRes = R.string.onboarding_notifications_title,
                    descriptionRes = R.string.onboarding_notifications_description,
                    heroImageRes = R.drawable.onboarding_notification_hero,
                    buttonTextRes = R.string.onboarding_grant_button,
                    onRequestPermission = onRequestNotificationsPermission,
                    onPermissionAlreadyGranted = onNext
                )
            }

            OnboardingActivity.OnboardingStep.BatteryPermission -> {
                OnboardingPermissionScreen(
                    titleRes = R.string.onboarding_battery_title,
                    descriptionRes = R.string.onboarding_battery_description,
                    heroImageRes = R.drawable.onboarding_battery_hero,
                    buttonTextRes = R.string.onboarding_open_settings_button,
                    onRequestPermission = onRequestBatteryOptimization,
                    onPermissionAlreadyGranted = onNext
                )
            }

            OnboardingActivity.OnboardingStep.AccessibilityPermission -> {
                OnboardingPermissionScreen(
                    titleRes = R.string.onboarding_accessibility_title,
                    descriptionRes = R.string.onboarding_accessibility_description,
                    heroImageRes = R.drawable.onboarding_accessibility_hero,
                    buttonTextRes = R.string.onboarding_accessibility_read_and_accept,
                    onRequestPermission = onRequestAccessibilityPermission,
                    onPermissionAlreadyGranted = onNext
                )
            }

            OnboardingActivity.OnboardingStep.Privacy -> {
                OnboardingPrivacyScreen(
                    heroImageRes = R.drawable.onboarding_privacy_hero,
                    titleRes = R.string.onboarding_privacy_title,
                    descriptionRes = R.string.onboarding_privacy_description,
                    onViewPrivacyPolicy = onOpenPrivacyPolicy, // Pass callback
                    onAccept = onPrivacyAccepted
                )
            }

            OnboardingActivity.OnboardingStep.Ready -> {
                OnboardingReadyScreen(
                    heroImageRes = R.drawable.onboarding_ready_hero,
                    titleRes = R.string.onboarding_ready_title,
                    descriptionRes = R.string.onboarding_ready_description,
                    onStart = onFinish
                )
            }
        }
    }
}
