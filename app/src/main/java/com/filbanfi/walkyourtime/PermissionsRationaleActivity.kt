package com.filbanfi.walkyourtime

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.filbanfi.walkyourtime.ui.theme.expressiveBounce
import com.filbanfi.walkyourtime.ui.theme.WalkYourTimeTheme

/**
 * Schermata di spiegazione (Rationale) per i permessi di Health Connect.
 * Richiesta da Android e Health Connect per mostrare le motivazioni dell'accesso ai dati
 * e la relativa informativa sulla privacy.
 */
class PermissionsRationaleActivity : AppCompatActivity() {

    override fun attachBaseContext(newBase: Context) {
        val sp = newBase.getSharedPreferences(PrefsKeys.WALK_PREFS, MODE_PRIVATE)
        val lang = sp.getString(PrefsKeys.KEY_LANGUAGE, "system") ?: "system"
        super.attachBaseContext(MainActivity.updateLocale(newBase, lang))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences(PrefsKeys.WALK_PREFS, MODE_PRIVATE)
        val themeMode = prefs.getInt(PrefsKeys.KEY_THEME_MODE, 0)

        setContent {
            WalkYourTimeTheme(themeMode = themeMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    RationaleContent(
                        onOpenPrivacyPolicy = {
                            try {
                                val url = "https://github.com/FilBanfi/WalkYourTime/blob/main/PRIVACY.md"
                                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                            } catch (_: Exception) {}
                        },
                        onClose = { finish() }
                    )
                }
            }
        }
    }
}

@Composable
private fun RationaleContent(
    onOpenPrivacyPolicy: () -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.HealthAndSafety,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(72.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = stringResource(R.string.health_rationale_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.W900,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.health_rationale_desc),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(28.dp))

        val privacyInteraction = remember { MutableInteractionSource() }
        OutlinedButton(
            onClick = onOpenPrivacyPolicy,
            interactionSource = privacyInteraction,
            modifier = Modifier
                .fillMaxWidth()
                .expressiveBounce(privacyInteraction)
        ) {
            Icon(Icons.Default.PrivacyTip, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.health_rationale_privacy_btn),
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.width(6.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        val okInteraction = remember { MutableInteractionSource() }
        Button(
            onClick = onClose,
            interactionSource = okInteraction,
            modifier = Modifier
                .fillMaxWidth()
                .expressiveBounce(okInteraction)
        ) {
            Text(
                text = stringResource(R.string.btn_ok),
                fontWeight = FontWeight.Bold
            )
        }
    }
}
