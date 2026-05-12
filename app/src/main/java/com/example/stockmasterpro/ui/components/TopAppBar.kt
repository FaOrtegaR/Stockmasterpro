// ui/components/TopAppBar.kt
package com.example.stockmasterpro.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background  // ✅ IMPORT AGREGADO
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip  // ✅ IMPORT AGREGADO
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.stockmasterpro.R
import com.example.stockmasterpro.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockMasterTopAppBar(
    title: String = "STOCKMASTER PRO",
    showLogo: Boolean = true,
    navigationIcon: ImageVector? = null,
    onNavigationClick: () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {}
) {
    CenterAlignedTopAppBar(
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (showLogo) {
                    // ✅ LOGO CORPORATIVO CON FONDO BLANCO - CORREGIDO
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(White)
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ofimundo1),
                            contentDescription = "Logo Ofimundo",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "OfiLab",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = OfimundoDarkBlue
                    )
                    Text(
                        text = "STOCKMASTER PRO",
                        style = MaterialTheme.typography.labelMedium,
                        color = OfimundoPurple,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        navigationIcon = {
            if (navigationIcon != null) {
                IconButton(onClick = onNavigationClick) {
                    Icon(
                        imageVector = navigationIcon,
                        contentDescription = "Navegación",
                        tint = OfimundoPurple
                    )
                }
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = White,
            navigationIconContentColor = OfimundoPurple,
            titleContentColor = OfimundoDarkBlue,
            actionIconContentColor = OfimundoPurple
        )
    )
}

// Versión simple
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimpleStockMasterTopAppBar(
    title: String,
    navigationIcon: ImageVector? = null,
    onNavigationClick: () -> Unit = {}
) {
    TopAppBar(
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                // ✅ LOGO CORPORATIVO CON FONDO BLANCO - CORREGIDO
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(White)
                        .padding(4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ofimundo1),
                        contentDescription = "Logo Ofimundo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    fontWeight = FontWeight.SemiBold,
                    color = OfimundoDarkBlue
                )
            }
        },
        navigationIcon = {
            if (navigationIcon != null) {
                IconButton(onClick = onNavigationClick) {
                    Icon(
                        imageVector = navigationIcon,
                        contentDescription = "Atrás",
                        tint = OfimundoPurple
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = White,
            titleContentColor = OfimundoDarkBlue,
            navigationIconContentColor = OfimundoPurple
        )
    )
}

// Versión con scroll
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScrollableStockMasterTopAppBar(
    title: String,
    scrollBehavior: TopAppBarScrollBehavior? = null
) {
    LargeTopAppBar(
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                // ✅ LOGO CORPORATIVO CON FONDO BLANCO - CORREGIDO
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(White)
                        .padding(6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ofimundo1),
                        contentDescription = "Logo Ofimundo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    color = OfimundoDarkBlue
                )
            }
        },
        scrollBehavior = scrollBehavior,
        colors = TopAppBarDefaults.largeTopAppBarColors(
            containerColor = White,
            scrolledContainerColor = White,
            titleContentColor = OfimundoDarkBlue
        )
    )
}

// Versión Dashboard
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardTopAppBar(
    navigationIcon: ImageVector? = Icons.Filled.Menu,
    onNavigationClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {
    TopAppBar(
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                // ✅ LOGO CORPORATIVO CON FONDO BLANCO - CORREGIDO
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(White)
                        .padding(4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ofimundo1),
                        contentDescription = "Logo Ofimundo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "OfiLab",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = OfimundoDarkBlue
                    )
                    Text(
                        text = "Panel de Control",
                        style = MaterialTheme.typography.labelSmall,
                        color = DarkGray.copy(alpha = 0.7f)
                    )
                }
            }
        },
        navigationIcon = {
            if (navigationIcon != null) {
                IconButton(onClick = onNavigationClick) {
                    Icon(
                        imageVector = navigationIcon,
                        contentDescription = "Menú",
                        tint = OfimundoPurple
                    )
                }
            }
        },
        actions = {
            IconButton(onClick = onNotificationsClick) {
                Icon(
                    imageVector = Icons.Filled.Notifications,
                    contentDescription = "Notificaciones",
                    tint = OfimundoPurple
                )
            }
            IconButton(onClick = onProfileClick) {
                Icon(
                    imageVector = Icons.Filled.AccountCircle,
                    contentDescription = "Perfil",
                    tint = OfimundoPurple
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = White,
            titleContentColor = OfimundoDarkBlue,
            navigationIconContentColor = OfimundoPurple,
            actionIconContentColor = OfimundoPurple
        )
    )
}