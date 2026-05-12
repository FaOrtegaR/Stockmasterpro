// ui/screens/PrivacyScreen.kt
package com.example.stockmasterpro.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Cookie
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Update
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.stockmasterpro.ui.theme.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.style.TextAlign

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyScreen(onBackPressed: () -> Unit) {
    val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.5

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Política de Privacidad",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackPressed) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Volver",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Título principal y fecha
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Política de Privacidad de Datos",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Surface(
                            modifier = Modifier.clip(RoundedCornerShape(20.dp)),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                        ) {
                            Text(
                                text = "Última modificación: 07 Noviembre 2024",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Introducción
            item {
                PrivacySection(
                    title = "Introducción",
                    content = "En Ofimundo, nos comprometemos a proteger y respetar tu privacidad. Esta Política de Privacidad tiene como objetivo informarte sobre cómo recopilamos, utilizamos y protegemos tus datos personales, conforme a lo establecido por la Ley 19.496 de Protección de los Derechos de los Consumidores y la Ley 20.575 de Protección de la Vida Privada (Ley de Protección de Datos Personales). En Ofimundo, tu privacidad es nuestra prioridad.",
                    icon = Icons.Default.Info,
                    iconColor = OfimundoPurple
                )
            }

            // 1. Información que recopilamos
            item {
                PrivacySection(
                    title = "1. Información que recopilamos",
                    content = "Recopilamos datos personales que tú nos proporcionas de forma directa y que son los mínimos necesarios para poder contactarte y apoyarte con lo que tu empresa necesita, específicamente:",
                    icon = Icons.Default.Lock,
                    iconColor = MaterialTheme.colorScheme.primary
                )
            }

            // Lista de datos recopilados
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            "• Nombre y Apellido",
                            "• Correo electrónico laboral y/o personal",
                            "• Teléfono",
                            "• Nombre Empresa",
                            "• RUT Empresa"
                        ).forEach { item ->
                            Text(
                                text = item,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }
                }
            }

            // 2. Uso de la Información
            item {
                PrivacySection(
                    title = "2. Uso de la Información",
                    content = "Los datos antes mencionados son utilizados para los siguientes fines:",
                    icon = Icons.Default.Info,
                    iconColor = OfimundoRed
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            "• Responder a tu solicitud sobre algún producto o servicio que ofrecemos.",
                            "• Comunicarnos contigo sobre actualizaciones, promociones y novedades de Ofimundo.",
                            "• Pedir tu opinión sobre la experiencia que tuviste con nuestra empresa.",
                            "• Mejorar nuestra oferta de productos y servicios."
                        ).forEach { item ->
                            Text(
                                text = item,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }
                }
            }

            // 3. Almacenamiento
            item {
                PrivacySection(
                    title = "3. ¿Por cuánto tiempo almacenamos tus datos personales?",
                    content = "En Ofimundo, conservamos tus datos personales según la legislación aplicable. Durante este tiempo, tus datos se mantendrán en un formato seguro y controlado. Pero por supuesto, si en algún momento no quieres recibir más comunicación de nosotros puedes ejercer tu derecho a la cancelación de los mismos, contactándonos a través de cualquiera de nuestros canales oficiales.",
                    icon = Icons.Default.Schedule,
                    iconColor = MaterialTheme.colorScheme.secondary
                )
            }

            // 4. Cómo recabamos datos
            item {
                PrivacySection(
                    title = "4. ¿Cómo recabamos tus datos personales?",
                    content = "En Ofimundo, recopilamos tus datos personales a través de distintos medios: formulario de nuestra sitio corporativo, formularios de landings asociados a campañas puntuales, solicitudes a nuestro call center y bases de datos formales como por ejemplo: bases del servicio de impuestos internos o la base del libro rojo de empresas chilenas. Recuerda que recopilamos y almacenamos tus datos personales únicamente para los fines establecidos en esta política, y siempre puedes solicitar más información o ejercer tus derechos sobre el tratamiento de tus datos.",
                    icon = Icons.Default.Storage,
                    iconColor = OfimundoPurple
                )
            }

            // 5. Derechos ARCO
            item {
                PrivacySection(
                    title = "5. Derechos de los titulares de los datos",
                    content = "Tienes derecho a ejercer en cualquier momento tus Derechos ARCO (Acceso, Rectificación, Cancelación o Supresión y Oposición) de acuerdo con la legislación chilena:",
                    icon = Icons.Default.Gavel,
                    iconColor = MaterialTheme.colorScheme.primary
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        listOf(
                            "Acceso: Derecho a solicitar información sobre los datos personales que tenemos sobre ti.",
                            "Rectificación: Derecho a corregir cualquier dato personal incorrecto o incompleto.",
                            "Cancelación: Derecho a solicitar la eliminación de tus datos personales, en los casos permitidos por la ley.",
                            "Oposición: Derecho a oponerte al tratamiento de tus datos personales bajo ciertos supuestos establecidos por la ley."
                        ).forEach { item ->
                            Text(
                                text = item,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }
                }
            }

            // 6. Compartición
            item {
                PrivacySection(
                    title = "6. Compartición de información",
                    content = "Ofimundo no vende ni alquila tus datos personales. Sin embargo, podemos compartirlos con terceros en los siguientes casos:\n\n• Proveedores y colaboradores que nos ayuden a ofrecer nuestros servicios, como empresas de logística o plataformas de pago.\n• Para cumplir con obligaciones legales o en caso de ser requerido por una autoridad competente.",
                    icon = Icons.Default.Share,
                    iconColor = OfimundoRed
                )
            }

            // 7. Medidas de seguridad
            item {
                PrivacySection(
                    title = "7. Medidas de seguridad",
                    content = "Implementamos medidas técnicas y organizativas adecuadas para proteger tus datos personales de accesos no autorizados, alteraciones, divulgación o destrucción. Nos esforzamos continuamente en mantener actualizadas nuestras medidas de seguridad conforme a las mejores prácticas del sector. Si bien no es posible asegurar completamente la protección de datos en entornos digitales, los sistemas de seguridad de Ofimundo están diseñados para minimizar riesgos y prevenir accesos no autorizados o amenazas externas.",
                    icon = Icons.Default.Security,
                    iconColor = MaterialTheme.colorScheme.secondary
                )
            }

            // 8. Cookies
            item {
                PrivacySection(
                    title = "8. Uso de cookies",
                    content = "Para mejorar tu experiencia en nuestro sitio corporativo, utilizamos cookies. Estas son pequeñas piezas de información almacenadas en tu dispositivo que nos permiten ofrecerte contenido personalizado y analizar el tráfico del sitio. Puedes gestionar las preferencias de cookies a través de la configuración de tu navegador.",
                    icon = Icons.Default.Cookie,
                    iconColor = OfimundoPurple
                )
            }

            // 9. Cambios
            item {
                PrivacySection(
                    title = "9. Cambios a la política de privacidad",
                    content = "Podemos actualizar esta Política de privacidad en cualquier momento. Cualquier cambio será notificado a través de nuestro sitio corporativo o mediante otros medios de comunicación apropiados. Te recomendamos revisar esta política periódicamente.",
                    icon = Icons.Default.Update,
                    iconColor = MaterialTheme.colorScheme.primary
                )
            }

            // 10. Contacto
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PrivacyTip,
                                contentDescription = "Contacto",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = "10. Contacto",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Divider(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                        )

                        Text(
                            text = "Si tienes alguna pregunta o inquietud sobre esta Política de Privacidad, o si deseas ejercer cualquiera de tus derechos en relación con tus datos personales, por favor contáctanos a:",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        ContactInfoRow(
                            label = "Correo electrónico:",
                            value = "hola@ofimundo.cl",
                            isDarkTheme = isDarkTheme
                        )

                        ContactInfoRow(
                            label = "Teléfono:",
                            value = "(2) 2810 4700",
                            isDarkTheme = isDarkTheme
                        )

                        ContactInfoRow(
                            label = "Dirección:",
                            value = "Lota 2305, Providencia, Santiago",
                            isDarkTheme = isDarkTheme
                        )
                    }
                }
            }

            // Footer
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp, bottom = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "© 2026 Ofimundo SpA",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                    Text(
                        text = "Todos los derechos reservados",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun PrivacySection(
    title: String,
    content: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Text(
                text = content,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
fun ContactInfoRow(
    label: String,
    value: String,
    isDarkTheme: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(120.dp)
        )
        Text(
            text = value,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold
        )
    }
}