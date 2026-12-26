package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.MovieCreation
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.ClipType
import com.example.data.model.StudioTemplate
import com.example.data.model.VideoProject
import com.example.data.model.colorFromLong
import com.example.data.model.defaultStudioTemplates
import com.example.data.model.formatRelativeTimeBn
import com.example.data.model.formatTimeShort
import com.example.media.MediaInspector
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.MonoBadgeStyle
import com.example.ui.theme.MonoTimecodeStyle
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianPanel
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SagarCyan
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioBorderSubtle
import com.example.ui.theme.StudioCoral
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun HomeScreen(
    projects: List<VideoProject>,
    importInProgress: Boolean,
    onNewProjectClick: () -> Unit,
    onImportMediaClick: () -> Unit,
    onTemplateClick: (StudioTemplate) -> Unit,
    onOpenProject: (VideoProject) -> Unit,
    onDuplicateProject: (VideoProject) -> Unit,
    onDeleteProject: (String) -> Unit,
    onShowShortcuts: () -> Unit,
) {
    val templates = remember { defaultStudioTemplates() }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        val isWide = maxWidth >= 840.dp
        val isMedium = maxWidth >= 600.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            // Top Studio Bar
            item {
                HomeTopBar(
                    isWide = isWide,
                    onShowShortcuts = onShowShortcuts,
                    onImportMediaClick = onImportMediaClick,
                )
            }

            // Hero Studio Banner
            item {
                HeroBanner(
                    isWide = isWide,
                    importInProgress = importInProgress,
                    onNewProjectClick = onNewProjectClick,
                    onImportMediaClick = onImportMediaClick,
                    modifier = Modifier.padding(horizontal = if (isWide) 32.dp else 16.dp),
                )
            }

            // Quick Studio Templates
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = if (isWide) 32.dp else 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = SagarCyan,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = "দ্রুত শুরু করার টেমপ্লেট",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary,
                            )
                        }
                        Text(
                            text = "এক ক্লিকেই এডিটর খুলুন",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted,
                        )
                    }

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = if (isWide) 32.dp else 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        items(templates, key = { it.id }) { template ->
                            TemplateCard(
                                template = template,
                                onClick = { onTemplateClick(template) },
                                modifier = Modifier.width(if (isWide) 280.dp else 248.dp),
                            )
                        }
                    }
                }
            }

            // Saved Projects Section Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = if (isWide) 32.dp else 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.MovieCreation,
                            contentDescription = null,
                            tint = StudioCoral,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = "আমার প্রজেক্টসমূহ",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                        )
                        if (projects.isNotEmpty()) {
                            Surface(
                                color = ObsidianElevated,
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(1.dp, StudioBorder),
                            ) {
                                Text(
                                    text = "${projects.size}",
                                    style = MonoBadgeStyle,
                                    color = SagarCyan,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Projects Grid or Empty State
            if (projects.isEmpty()) {
                item {
                    EmptyProjectsCard(
                        isWide = isWide,
                        onNewProjectClick = onNewProjectClick,
                        onTemplateClick = { onTemplateClick(templates.first()) },
                        modifier = Modifier.padding(horizontal = if (isWide) 32.dp else 16.dp),
                    )
                }
            } else {
                val columns = when {
                    maxWidth >= 1200.dp -> 4
                    isWide -> 3
                    isMedium -> 2
                    else -> 1
                }
                val rows = projects.chunked(columns)
                items(rows) { rowProjects ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = if (isWide) 32.dp else 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        rowProjects.forEach { project ->
                            ProjectCard(
                                project = project,
                                onOpen = { onOpenProject(project) },
                                onDuplicate = { onDuplicateProject(project) },
                                onDelete = { onDeleteProject(project.id) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        repeat(columns - rowProjects.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeTopBar(
    isWide: Boolean,
    onShowShortcuts: () -> Unit,
    onImportMediaClick: () -> Unit,
) {
    Surface(
        color = ObsidianBase.copy(alpha = 0.92f),
        border = BorderStroke(0.dp, Color.Transparent),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (isWide) 32.dp else 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.linearGradient(listOf(Color(0xFF0A2438), Color(0xFF0E3E56)))
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_aisagar_fg),
                        contentDescription = stringResource(R.string.cd_app_logo),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Column {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                    )
                    Text(
                        text = stringResource(R.string.tagline),
                        style = MaterialTheme.typography.labelSmall,
                        color = SagarCyan,
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (isWide) {
                    Surface(
                        color = ObsidianElevated,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, StudioBorder),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF10B981))
                            )
                            Text(
                                text = "ChromeOS ডেস্কটপ মোড",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary,
                            )
                        }
                    }
                }
                IconButton(
                    onClick = onShowShortcuts,
                    modifier = Modifier.testTag("home_shortcuts_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Keyboard,
                        contentDescription = stringResource(R.string.action_shortcuts),
                        tint = TextSecondary,
                    )
                }
                if (isWide) {
                    OutlinedButton(
                        onClick = onImportMediaClick,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, StudioBorder),
                        modifier = Modifier.testTag("home_top_import_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.UploadFile,
                            contentDescription = null,
                            tint = SagarCyan,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "ইমপোর্ট",
                            color = TextPrimary,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroBanner(
    isWide: Boolean,
    importInProgress: Boolean,
    onNewProjectClick: () -> Unit,
    onImportMediaClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_studio)
    } else null

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(if (isWide) 248.dp else 236.dp),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, StudioBorder),
        color = ObsidianPanel,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = R.drawable.img_hero_studio,
                contentDescription = stringResource(R.string.cd_hero_banner),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            // Smooth readable gradient scrim on left
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            0.0f to ObsidianVoid.copy(alpha = 0.96f),
                            0.55f to ObsidianVoid.copy(alpha = 0.78f),
                            1.0f to ObsidianVoid.copy(alpha = 0.18f),
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(if (isWide) 32.dp else 20.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.widthIn(max = 560.dp),
                ) {
                    Surface(
                        color = SagarCyan.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, SagarCyan.copy(alpha = 0.45f)),
                    ) {
                        Text(
                            text = "ক্রোমবুক মাল্টি-ট্র্যাক স্টুডিও",
                            style = MaterialTheme.typography.labelMedium,
                            color = SagarCyan,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                    Text(
                        text = "আপনার ভিডিও তৈরি করুন সহজেই",
                        style = if (isWide) {
                            MaterialTheme.typography.displaySmall
                        } else {
                            MaterialTheme.typography.headlineMedium
                        },
                        color = TextPrimary,
                    )
                    Text(
                        text = "ট্রিম, স্প্লিট, কালার ফিল্টার, বাংলা টেক্সট ওভারলে এবং ফুল HD MP4 এক্সপোর্ট — কীবোর্ড শর্টকাট সহ সম্পূর্ণ ডেস্কটপ অভিজ্ঞতা।",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Button(
                        onClick = onNewProjectClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SagarCyan,
                            contentColor = TextOnAccent,
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                        modifier = Modifier.testTag("hero_new_project_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.action_new_project),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        )
                    }

                    OutlinedButton(
                        onClick = onImportMediaClick,
                        enabled = !importInProgress,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, TextPrimary.copy(alpha = 0.28f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = ObsidianBase.copy(alpha = 0.6f),
                            contentColor = TextPrimary,
                        ),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                        modifier = Modifier.testTag("hero_import_video_button"),
                    ) {
                        if (importInProgress) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = SagarCyan,
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.UploadFile,
                                contentDescription = null,
                                tint = SagarCyan,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.action_import_media),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TemplateCard(
    template: StudioTemplate,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("template_card_${template.id}"),
        colors = CardDefaults.cardColors(containerColor = ObsidianPanel),
        border = BorderStroke(1.dp, StudioBorderSubtle),
        shape = RoundedCornerShape(14.dp),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .background(
                        Brush.linearGradient(
                            listOf(
                                colorFromLong(template.primaryHex),
                                colorFromLong(template.accentHex).copy(alpha = 0.42f),
                            )
                        )
                    )
                    .padding(12.dp),
            ) {
                Surface(
                    color = ObsidianVoid.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.align(Alignment.TopEnd),
                ) {
                    Text(
                        text = template.aspectRatio.badge,
                        style = MonoBadgeStyle,
                        color = colorFromLong(template.accentHex),
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    )
                }

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .align(Alignment.Center)
                        .clip(CircleShape)
                        .background(ObsidianVoid.copy(alpha = 0.55f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = colorFromLong(template.accentHex),
                        modifier = Modifier.size(24.dp),
                    )
                }
            }

            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = template.titleBn,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = template.subtitleBn,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun ProjectCard(
    project: VideoProject,
    onOpen: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var thumbBitmap by remember(project.primaryThumbnailUri) { mutableStateOf<Bitmap?>(null) }
    var menuExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(project.primaryThumbnailUri) {
        val uri = project.primaryThumbnailUri
        if (!uri.isNullOrBlank()) {
            val isImage = project.clips.firstOrNull { it.uriString == uri }?.type == ClipType.IMAGE
            thumbBitmap = MediaInspector.loadThumbnail(context, uri, isImage, 400L)
        } else {
            thumbBitmap = null
        }
    }

    Card(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onOpen)
            .testTag("project_card_${project.id}"),
        colors = CardDefaults.cardColors(containerColor = ObsidianPanel),
        border = BorderStroke(1.dp, StudioBorder),
        shape = RoundedCornerShape(14.dp),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(
                        Brush.linearGradient(
                            listOf(
                                colorFromLong(project.primaryMatteColorHex),
                                colorFromLong(project.primaryMatteSecondaryHex).copy(alpha = 0.45f),
                            )
                        )
                    ),
            ) {
                val bmp = thumbBitmap
                if (bmp != null) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = project.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Movie,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.72f),
                            modifier = Modifier.size(30.dp),
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = project.clips.firstOrNull()?.matteSubtitle?.ifBlank { project.title }
                                ?: project.title,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                // Aspect ratio chip
                Surface(
                    color = ObsidianVoid.copy(alpha = 0.78f),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                ) {
                    Text(
                        text = project.aspectRatio.badge,
                        style = MonoBadgeStyle,
                        color = SagarCyan,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                    )
                }

                // Duration chip
                Surface(
                    color = ObsidianVoid.copy(alpha = 0.84f),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp),
                ) {
                    Text(
                        text = formatTimeShort(project.totalDurationMs),
                        style = MonoTimecodeStyle,
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = project.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${project.clips.size}টি ক্লিপ • ${formatRelativeTimeBn(project.updatedAtMs)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        maxLines = 1,
                    )
                }

                Box {
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier.testTag("project_menu_${project.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.MoreVert,
                            contentDescription = "প্রজেক্ট মেনু",
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        containerColor = ObsidianElevated,
                    ) {
                        DropdownMenuItem(
                            text = { Text("ডুপ্লিকেট করুন", color = TextPrimary) },
                            leadingIcon = {
                                Icon(Icons.Outlined.ContentCopy, null, tint = SagarCyan)
                            },
                            onClick = {
                                menuExpanded = false
                                onDuplicate()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("মুছে ফেলুন", color = ErrorCrimson) },
                            leadingIcon = {
                                Icon(Icons.Outlined.Delete, null, tint = ErrorCrimson)
                            },
                            onClick = {
                                menuExpanded = false
                                onDelete()
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyProjectsCard(
    isWide: Boolean,
    onNewProjectClick: () -> Unit,
    onTemplateClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_empty_timeline)
    } else null

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = ObsidianPanel,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, StudioBorderSubtle),
    ) {
        if (isWide) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(28.dp),
            ) {
                AsyncImage(
                    model = R.drawable.img_empty_timeline,
                    contentDescription = stringResource(R.string.cd_empty_projects),
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .width(240.dp)
                        .aspectRatio(4f / 3f)
                        .clip(RoundedCornerShape(14.dp)),
                )
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = "এখনও কোনো সংরক্ষিত প্রজেক্ট নেই",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                    )
                    Text(
                        text = "উপরের টেমপ্লেট থেকে শুরু করুন অথবা আপনার ক্রোমবুক থেকে ভিডিও ইমপোর্ট করে এডিটিং শুরু করুন। আপনার সব পরিবর্তন স্বয়ংক্রিয়ভাবে সংরক্ষিত হবে।",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = onNewProjectClick,
                            colors = ButtonDefaults.buttonColors(containerColor = SagarCyan, contentColor = TextOnAccent),
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Text("প্রথম প্রজেক্ট তৈরি করুন", style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = onTemplateClick,
                            border = BorderStroke(1.dp, StudioBorder),
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Text("ডেমো টেমপ্লেট খুলুন", color = TextPrimary)
                        }
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AsyncImage(
                    model = R.drawable.img_empty_timeline,
                    contentDescription = stringResource(R.string.cd_empty_projects),
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .width(200.dp)
                        .aspectRatio(4f / 3f)
                        .clip(RoundedCornerShape(12.dp)),
                )
                Text(
                    text = "এখনও কোনো প্রজেক্ট নেই",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                )
                Text(
                    text = "নতুন প্রজেক্ট তৈরি করুন বা একটি টেমপ্লেট বেছে নিয়ে এডিটিং শুরু করুন।",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
        }
    }
}
