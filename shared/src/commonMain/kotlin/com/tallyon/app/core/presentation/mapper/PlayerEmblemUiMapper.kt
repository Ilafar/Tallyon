package com.tallyon.app.core.presentation.mapper

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Dangerous
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.ui.graphics.vector.ImageVector
import com.tallyon.app.core.domain.model.PlayerEmblem

val PlayerEmblem.icon: ImageVector
    get() = when (this) {
        PlayerEmblem.Gamepad -> Icons.Filled.SportsEsports
        PlayerEmblem.Thunder -> Icons.Filled.Bolt
        PlayerEmblem.Phoenix -> Icons.Filled.LocalFireDepartment
        PlayerEmblem.Mecha -> Icons.Filled.SmartToy
        PlayerEmblem.Skull -> Icons.Filled.Dangerous
        PlayerEmblem.Shield -> Icons.Filled.Shield
        PlayerEmblem.Arcade -> Icons.Filled.Star
        PlayerEmblem.Sniper -> Icons.Filled.GpsFixed
        PlayerEmblem.Stealth -> Icons.Filled.VisibilityOff
        PlayerEmblem.Saber -> Icons.Filled.ContentCut
        PlayerEmblem.Strike -> Icons.Filled.FitnessCenter
        PlayerEmblem.Apex -> Icons.Filled.Pets
    }
