package com.skysoftsolutions.localaiapp.feature.bhajan.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.skysoftsolutions.localaiapp.R
import com.skysoftsolutions.localaiapp.core.designsystem.DevotionalPalette
import com.skysoftsolutions.localaiapp.core.designsystem.RadheTheme
import com.skysoftsolutions.localaiapp.core.designsystem.component.DevotionalTopBar
import com.skysoftsolutions.localaiapp.core.designsystem.component.GoldenGradientButton
import com.skysoftsolutions.localaiapp.core.designsystem.component.LotusDivider
import com.skysoftsolutions.localaiapp.core.datastore.UserPreferencesDataStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import javax.inject.Inject

@HiltViewModel
class RadhaNaamViewModel @Inject constructor(
    preferencesDataStore: UserPreferencesDataStore
) : ViewModel() {
    val isHindi = preferencesDataStore.preferencesFlow
        .map { it.languageCode == "hi" }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), true)
}

@Composable
fun RadhaNaamRoute(
    contentPadding: PaddingValues,
    onBackClick: () -> Unit,
    onStartJaapClick: () -> Unit,
    onOpenAudioClick: () -> Unit,
    viewModel: RadhaNaamViewModel = hiltViewModel()
) {
    val isHindi by viewModel.isHindi.collectAsStateWithLifecycle()
    RadhaNaamScreen(
        isHindi = isHindi,
        contentPadding = contentPadding,
        onBackClick = onBackClick,
        onStartJaapClick = onStartJaapClick,
        onOpenAudioClick = onOpenAudioClick
    )
}

@Composable
fun RadhaNaamScreen(
    isHindi: Boolean,
    contentPadding: PaddingValues,
    onBackClick: () -> Unit,
    onStartJaapClick: () -> Unit,
    onOpenAudioClick: () -> Unit
) {
    val colors = RadheTheme.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = contentPadding.calculateBottomPadding() + 24.dp)
    ) {
        DevotionalTopBar(
            title = stringResource(id = R.string.shortcut_radha_naam),
            subtitle = if (isHindi) "नाम महिमा एवं साधना विधि" else "Radha Naam Mahima & Guide",
            onBackClick = onBackClick,
            rightIcon = null
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = colors.cardSurface,
                border = BorderStroke(1.2.dp, DevotionalPalette.DivineGold),
                shadowElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.premanand_maharaj),
                        contentDescription = "Shri Premanand Ji Maharaj devotional artwork",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (isHindi) "श्री राधा नाम साधना" else "Shri Radha Naam Sadhana",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = colors.accentRose,
                            fontWeight = FontWeight.Bold
                        ),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LotusDivider()
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (isHindi) {
                            "राधा नाम का निरंतर स्मरण मन को शांत, पवित्र और प्रेममयी बनाता है। प्रतिदिन प्रातः एवं सायं भावपूर्वक कम से कम 1 माला (108 मनके) का जप करें।"
                        } else {
                            "Steady remembrance of Radha Naam brings inner calm, clarity, and devotion. Practice at least one full mala (108 beads) daily with serene attention."
                        },
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = colors.textPrimary
                        ),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = colors.cardSurface,
                border = BorderStroke(1.dp, colors.cardBorder),
                shadowElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (isHindi) "जप विधि के मुख्य बिंदु" else "Simple Practice Guidelines",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = colors.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    val points = if (isHindi) {
                        listOf(
                            "1. शुद्ध एवं शांत स्थान पर बैठकर एक दैनिक संकल्प (108 या अधिक) चुनें।",
                            "2. प्रत्येक मनके के साथ धीरे-धीरे ‘राधे राधे’ का उच्चारण व स्मरण करें।",
                            "3. 108 मनके पूर्ण होने पर एक माला पूर्ण होती है और आपका डेटा सुरक्षित रहता है।",
                            "4. नियमितता बनाए रखने हेतु प्रातः और सायं का रिमाइंडर सेट करें।"
                        )
                    } else {
                        listOf(
                            "1. Choose a calm time and set a realistic daily Sankalp (108 or more).",
                            "2. Tap each bead gently while reciting 'Radhe Radhe' with devotion.",
                            "3. Every 108 chants completes one traditional mala and saves automatically.",
                            "4. Configure morning or evening reminders to sustain daily consistency."
                        )
                    }
                    points.forEach { point ->
                        Row(verticalAlignment = Alignment.Top) {
                            Image(
                                painter = painterResource(id = R.drawable.lotus),
                                contentDescription = null,
                                modifier = Modifier
                                    .padding(top = 3.dp, end = 8.dp)
                                    .size(16.dp)
                            )
                            Text(
                                text = point,
                                style = MaterialTheme.typography.bodyMedium.copy(color = colors.textSecondary)
                            )
                        }
                    }
                }
            }

            GoldenGradientButton(
                text = stringResource(id = R.string.start_naam_jaap),
                onClick = onStartJaapClick,
                leadingPainter = painterResource(id = R.drawable.ic_mala)
            )

            OutlinedButton(
                onClick = onOpenAudioClick,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, colors.accentRose),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = if (isHindi) "राधा नाम ऑडियो खोलें" else "Open Radha Naam Audio",
                    color = colors.accentRose,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
