package com.tactileband.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Drawer content: Home, Settings, Keyboard Check, Key Guide (ASDF - JKL;),
 * About & Credits — always in that exact order, About & Credits last.
 */
@Composable
fun AppDrawerContent(
    currentDestination: DrawerDestination?,
    onDestinationSelected: (DrawerDestination) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ModalDrawerSheet(modifier = modifier) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TactileBandLogo(size = 44.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "TactileBand",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.semantics { heading() },
                    )
                    Text(
                        text = "Offline instrument studio",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                VectorIconButton(
                    icon = TopBarIcon.CLOSE,
                    contentDescription = "Close navigation drawer",
                    onClick = onClose,
                )
            }
            Spacer(Modifier.height(16.dp))
            TactileDivider()
            Spacer(Modifier.height(12.dp))
            DrawerDestination.entries.forEach { destination ->
                val isCurrent = destination == currentDestination
                NavigationDrawerItem(
                    label = {
                        Text(
                            text = destination.label,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                        )
                    },
                    selected = isCurrent,
                    onClick = { onDestinationSelected(destination) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = PrimaryActionHeight)
                        .semantics {
                            contentDescription = destination.spokenLabel
                            selected = isCurrent
                            if (isCurrent) stateDescription = "Selected"
                        },
                )
                Spacer(Modifier.height(4.dp))
            }
        }
    }
}

/**
 * Modal drawer wrapper. Swipe gestures are enabled only on Home via
 * [gesturesEnabled] so users never accidentally pull open the drawer from
 * Setup, Settings, Keyboard Check, Key Guide, About, or Play Mode.
 */
@Composable
fun TactileBandModalDrawer(
    isOpen: Boolean,
    gesturesEnabled: Boolean,
    currentDestination: DrawerDestination?,
    onDestinationSelected: (DrawerDestination) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val drawerState = rememberDrawerState(
        initialValue = if (isOpen) DrawerValue.Open else DrawerValue.Closed,
    )
    LaunchedEffect(isOpen) {
        if (isOpen) drawerState.open() else drawerState.close()
    }
    LaunchedEffect(drawerState.currentValue) {
        if (drawerState.currentValue == DrawerValue.Closed && isOpen) onClose()
    }
    ModalNavigationDrawer(
        drawerState = drawerState,
        modifier = modifier,
        gesturesEnabled = gesturesEnabled,
        drawerContent = {
            AppDrawerContent(
                currentDestination = currentDestination,
                onDestinationSelected = onDestinationSelected,
                onClose = onClose,
            )
        },
        content = content,
    )
}
