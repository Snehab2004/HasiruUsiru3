package com.example.hasiru_usiru

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.hasiru_usiru.ui.map.GoogleMapScreen
import com.example.hasiru_usiru.ui.map.OxygenDashboard
import com.example.hasiru_usiru.ui.map.SpeciesGuideScreen
import com.example.hasiru_usiru.ui.theme.*
import com.example.hasiru_usiru.viewmodel.TreeViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContent {

            HasiruUsiruTheme {

                val viewModel: TreeViewModel = viewModel()

                val trees by viewModel.trees.observeAsState(
                    emptyList()
                )

                var selectedMode by remember {
                    mutableStateOf("tree")
                }

                var showGuide by remember {
                    mutableStateOf(false)
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = EcoDark
                ) {

                    Box(
                        modifier = Modifier.fillMaxSize()
                    ) {

                        if (showGuide) {

                            SpeciesGuideScreen()

                        } else {

                            GoogleMapScreen(
                                selectedMode = selectedMode,
                                viewModel = viewModel
                            )

                            // 🌍 Dashboard
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 50.dp)
                            ) {

                                OxygenDashboard(
                                    trees = trees
                                )
                            }

                            // 🌳 Bottom Controls
                            Row(

                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 90.dp)
                                    .clip(RoundedCornerShape(50.dp))
                                    .background(
                                        EcoCard.copy(alpha = 0.92f)
                                    )
                                    .padding(
                                        horizontal = 14.dp,
                                        vertical = 10.dp
                                    ),

                                horizontalArrangement =
                                    Arrangement.Center
                            ) {

                                ModeButton(
                                    text = "🌳 Trees",
                                    selected = selectedMode == "tree"
                                ) {

                                    selectedMode = "tree"
                                }

                                Spacer(
                                    modifier = Modifier.width(12.dp)
                                )

                                ModeButton(
                                    text = "🚫 Empty",
                                    selected = selectedMode == "empty"
                                ) {

                                    selectedMode = "empty"
                                }
                            }
                        }

                        FloatingActionButton(

                            onClick = {
                                showGuide = !showGuide
                            },

                            containerColor = EcoAccent,

                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(20.dp)

                        ) {

                            Text(
                                if (showGuide)
                                    "🗺"
                                else
                                    "🌿"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ModeButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {

    val bg = if (selected) {

        Brush.horizontalGradient(
            listOf(EcoAccent, EcoGreen)
        )

    } else {

        Brush.horizontalGradient(
            listOf(EcoCard, EcoCard)
        )
    }

    Button(

        onClick = onClick,

        shape = RoundedCornerShape(50.dp),

        colors = ButtonDefaults.buttonColors(
            containerColor =
                androidx.compose.ui.graphics.Color.Transparent
        ),

        contentPadding = PaddingValues()

    ) {

        Box(

            modifier = Modifier
                .background(
                    bg,
                    RoundedCornerShape(50.dp)
                )
                .padding(
                    horizontal = 20.dp,
                    vertical = 12.dp
                )
        ) {

            Text(text)
        }
    }
}