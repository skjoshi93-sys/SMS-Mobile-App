package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Female
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Male
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppUserEntity
import com.example.data.model.StudentRegisterEntity
import com.example.domain.CategoryStandardizer
import com.example.ui.DashboardStats
import com.example.ui.theme.BoysAccent
import com.example.ui.theme.CategoryGenColor
import com.example.ui.theme.CategoryObcColor
import com.example.ui.theme.CategoryScColor
import com.example.ui.theme.CategoryStColor
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GirlsAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueLight
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    user: AppUserEntity,
    stats: DashboardStats,
    registers: List<StudentRegisterEntity>,
    onOpenDirectory: (registerId: String?) -> Unit,
    onAddStudent: () -> Unit,
    onOpenTax: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formattedDate = remember {
        SimpleDateFormat("dd MMM yyyy • EEEE", Locale.getDefault()).format(Date())
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Institutional Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(RoyalBlue, RoyalBlueLight, Color(0xFF1E3A8A))
                        )
                    )
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.14f))
                                .border(1.5.dp, GoldBright, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_launcher_emblem),
                                contentDescription = stringResource(R.string.cd_school_emblem),
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.school_title_hi),
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stringResource(R.string.school_subtitle_hi),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFDBEAFE)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = Color.White.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "${user.fullName} • ${user.role}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                        Text(
                            text = formattedDate,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFFEF3C7)
                        )
                    }
                }
            }
        }

        // KPI Stat Cards (2x2 Grid)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatKpiCard(
                        title = "कुल छात्र (Total)",
                        value = stats.totalStudents.toString(),
                        icon = Icons.Default.Groups,
                        accent = RoyalBlueLight,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kpi_total_students"),
                        onClick = { onOpenDirectory(null) }
                    )
                    StatKpiCard(
                        title = "जारी टी.सी. (TC)",
                        value = stats.tcIssuedCount.toString(),
                        icon = Icons.Default.Description,
                        accent = EmeraldAccent,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kpi_tc_issued"),
                        onClick = { onOpenDirectory(null) }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatKpiCard(
                        title = "बालक (Boys)",
                        value = stats.boysCount.toString(),
                        icon = Icons.Default.Male,
                        accent = BoysAccent,
                        modifier = Modifier.weight(1f),
                        onClick = { onOpenDirectory(null) }
                    )
                    StatKpiCard(
                        title = "बालिका (Girls)",
                        value = stats.girlsCount.toString(),
                        icon = Icons.Default.Female,
                        accent = GirlsAccent,
                        modifier = Modifier.weight(1f),
                        onClick = { onOpenDirectory(null) }
                    )
                }
            }
        }

        // Quick Action Tiles
        item {
            Text(
                text = "त्वरित सेवाएं (Quick Actions)",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 4.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionTile(
                    label = "नया प्रवेश\nAdd Student",
                    icon = Icons.Default.PersonAdd,
                    tint = RoyalBlueLight,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("action_tile_add_student"),
                    onClick = onAddStudent
                )
                QuickActionTile(
                    label = "छात्र खोजें\nDirectory",
                    icon = Icons.Default.Search,
                    tint = EmeraldAccent,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("action_tile_directory"),
                    onClick = { onOpenDirectory(null) }
                )
                QuickActionTile(
                    label = "आयकर APA\nIncome Tax",
                    icon = Icons.Default.AccountBalance,
                    tint = GoldBright,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("action_tile_income_tax"),
                    onClick = onOpenTax
                )
                QuickActionTile(
                    label = "बैकअप\nBackup",
                    icon = Icons.Default.Backup,
                    tint = CategoryStColor,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("action_tile_backup"),
                    onClick = onOpenSettings
                )
            }
        }

        // Scholar Ledger Registers (Register 1..6)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "स्कॉलर रजिस्टर (Scholar Ledgers)",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "${registers.size} Ledgers",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(registers, key = { it.id }) { reg ->
                    val count = stats.registerCounts[reg.id] ?: 0
                    LedgerRegisterCard(
                        register = reg,
                        studentCount = count,
                        onClick = { onOpenDirectory(reg.id) }
                    )
                }
            }
        }

        // Social Category Breakdown Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Badge,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "श्रेणीवार छात्र संख्या (Category Stats)",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    val total = stats.totalStudents.coerceAtLeast(1)
                    val categoryItems = listOf(
                        Triple(CategoryStandardizer.HINDI_ST, stats.categoryCounts[CategoryStandardizer.HINDI_ST] ?: 0, CategoryStColor),
                        Triple(CategoryStandardizer.HINDI_SC, stats.categoryCounts[CategoryStandardizer.HINDI_SC] ?: 0, CategoryScColor),
                        Triple(CategoryStandardizer.HINDI_OBC, stats.categoryCounts[CategoryStandardizer.HINDI_OBC] ?: 0, CategoryObcColor),
                        Triple(CategoryStandardizer.HINDI_GENERAL, stats.categoryCounts[CategoryStandardizer.HINDI_GENERAL] ?: 0, CategoryGenColor)
                    )

                    categoryItems.forEach { (label, count, barColor) ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "$count (${if (stats.totalStudents == 0) 0 else (count * 100 / total)}%)",
                                    fontFamily = MonoFontFamily,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = barColor
                                )
                            }
                            LinearProgressIndicator(
                                progress = { if (stats.totalStudents == 0) 0f else count.toFloat() / total.toFloat() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = barColor,
                                trackColor = barColor.copy(alpha = 0.15f)
                            )
                        }
                    }

                    if (stats.totalStudents == 0) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "अभी कोई छात्र पंजीकृत नहीं है। नया छात्र जोड़ने के लिए 'नया प्रवेश' पर टैप करें या सेटिंग्स से JSON बैकअप रिस्टोर करें।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }
        }

        // Class-wise Distribution Chips
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "कक्षावार विवरण (Class Strength)",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CategoryStandardizer.CLASS_OPTIONS.forEach { cls ->
                            val count = stats.classCounts[cls] ?: 0
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = cls,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = count.toString(),
                                        fontFamily = MonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun StatKpiCard(
    title: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = accent)
            }
            Column {
                Text(
                    text = value,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 2,
                lineHeight = 14.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun LedgerRegisterCard(
    register: StudentRegisterEntity,
    studentCount: Int,
    onClick: () -> Unit
) {
    val isRunning = register.scholarTo >= 99999
    Card(
        modifier = Modifier
            .width(172.dp)
            .clickable(onClick = onClick)
            .testTag("register_card_${register.registerNumber}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isRunning) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                    contentDescription = null,
                    tint = if (isRunning) RoyalBlue else MaterialTheme.colorScheme.primary
                )
                Surface(
                    color = if (isRunning) EmeraldAccent else MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = if (isRunning) "RUNNING" else "ARCHIVE",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isRunning) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            Text(
                text = register.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Scholar ${register.scholarFrom} - ${if (isRunning) "Current" else register.scholarTo}",
                fontFamily = MonoFontFamily,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$studentCount छात्र",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "खोलें →",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}
