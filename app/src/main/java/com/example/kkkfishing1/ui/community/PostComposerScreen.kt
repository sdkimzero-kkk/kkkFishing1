package com.example.kkkfishing1.ui.community

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.kkkfishing1.R
import com.example.kkkfishing1.data.model.BoardType
import com.example.kkkfishing1.data.model.FishSpecies
import com.example.kkkfishing1.data.model.PostCategory
import com.example.kkkfishing1.data.model.SeaRegion
import com.example.kkkfishing1.domain.PostValidator
import com.example.kkkfishing1.platform.ExtractedPhotoLocation
import com.example.kkkfishing1.ui.theme.DeepTeal
import com.example.kkkfishing1.ui.theme.InkPrimary
import com.example.kkkfishing1.ui.theme.InkSecondary
import com.example.kkkfishing1.ui.theme.SoftMint
import com.example.kkkfishing1.ui.theme.SosCrimson
import com.example.kkkfishing1.ui.theme.SurfaceWhite

private enum class ExifHintStatus {
    NONE,
    AUTO_FILLED,
    NOT_FOUND
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PostComposerScreen(
    boardType: BoardType,
    initialCategory: PostCategory,
    composerState: PostComposerUiState,
    onBackClick: () -> Unit,
    onExtractLocationFromPhotos: (List<Uri>, (ExtractedPhotoLocation?) -> Unit) -> Unit,
    onSubmit: (
        category: PostCategory,
        title: String,
        content: String,
        seaRegion: SeaRegion?,
        locationName: String,
        fishSpecies: List<FishSpecies>,
        photoUris: List<Uri>
    ) -> Unit,
    onClearError: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isCatchPhoto = boardType == BoardType.CATCH_PHOTO

    var selectedCategoryName by rememberSaveable {
        mutableStateOf(
            if (isCatchPhoto) PostCategory.CATCH_PHOTO.name
            else if (initialCategory.isChatCategory) initialCategory.name
            else PostCategory.CATCH_SHARE.name
        )
    }
    var title by rememberSaveable { mutableStateOf("") }
    var content by rememberSaveable { mutableStateOf("") }
    var selectedRegionName by rememberSaveable { mutableStateOf("") }
    var locationName by rememberSaveable { mutableStateOf("") }
    val selectedSpecies = remember { mutableStateListOf<FishSpecies>() }
    val selectedPhotoUris = remember { mutableStateListOf<Uri>() }
    var exifHintStatus by remember { mutableStateOf(ExifHintStatus.NONE) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = PostValidator.MAX_PHOTOS)
    ) { uris ->
        if (uris.isNotEmpty()) {
            onClearError()
            val combined = (selectedPhotoUris + uris).distinct().take(PostValidator.MAX_PHOTOS)
            selectedPhotoUris.clear()
            selectedPhotoUris.addAll(combined)

            onExtractLocationFromPhotos(combined) { extracted ->
                if (extracted != null) {
                    if (selectedRegionName.isBlank()) {
                        selectedRegionName = extracted.seaRegion.name
                    }
                    if (locationName.isBlank()) {
                        locationName = extracted.coarseLocationName
                    }
                    exifHintStatus = ExifHintStatus.AUTO_FILLED
                } else {
                    exifHintStatus = ExifHintStatus.NOT_FOUND
                }
            }
        }
    }

    val selectedCategory = PostCategory.entries.firstOrNull { it.name == selectedCategoryName }
        ?: if (isCatchPhoto) PostCategory.CATCH_PHOTO else PostCategory.CATCH_SHARE
    val selectedRegion = SeaRegion.entries.firstOrNull { it.name == selectedRegionName }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .navigationBarsPadding(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(
                            id = if (isCatchPhoto) R.string.composer_catch_title else R.string.composer_chat_title
                        )
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SurfaceWhite,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                ),
                navigationIcon = {
                    IconButton(onClick = onBackClick, enabled = !composerState.isSubmitting) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(id = R.string.nav_back)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (!isCatchPhoto) {
                Text(
                    text = stringResource(id = R.string.composer_category_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = InkPrimary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    PostCategory.chatCategories.forEach { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = {
                                selectedCategoryName = category.name
                                onClearError()
                            },
                            enabled = !composerState.isSubmitting,
                            label = { Text(text = stringResource(id = category.labelResId)) }
                        )
                    }
                }
            }

            Text(
                text = stringResource(
                    id = if (isCatchPhoto) R.string.composer_photos_required_label else R.string.composer_photos_label
                ),
                style = MaterialTheme.typography.labelLarge,
                color = InkPrimary
            )

            OutlinedButton(
                onClick = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                enabled = !composerState.isSubmitting && selectedPhotoUris.size < PostValidator.MAX_PHOTOS,
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.AddPhotoAlternate,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = stringResource(id = R.string.composer_add_photos))
            }

            if (selectedPhotoUris.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(selectedPhotoUris, key = { it.toString() }) { uri ->
                        Box(modifier = Modifier.size(96.dp)) {
                            AsyncImage(
                                model = uri,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Surface(
                                shape = CircleShape,
                                color = InkPrimary.copy(alpha = 0.72f),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(4.dp)
                                    .size(24.dp)
                            ) {
                                IconButton(
                                    onClick = { selectedPhotoUris.remove(uri) },
                                    enabled = !composerState.isSubmitting
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = stringResource(id = R.string.composer_remove_photo),
                                        tint = SurfaceWhite,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            when (exifHintStatus) {
                ExifHintStatus.AUTO_FILLED -> {
                    Surface(
                        color = SoftMint,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = stringResource(id = R.string.composer_exif_auto_filled),
                            style = MaterialTheme.typography.bodyMedium,
                            color = DeepTeal,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                ExifHintStatus.NOT_FOUND -> {
                    Text(
                        text = stringResource(id = R.string.composer_exif_not_found),
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary
                    )
                }

                ExifHintStatus.NONE -> Unit
            }

            Text(
                text = stringResource(
                    id = if (isCatchPhoto) R.string.composer_region_required_label else R.string.composer_region_label
                ),
                style = MaterialTheme.typography.labelLarge,
                color = InkPrimary
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                SeaRegion.entries.forEach { region ->
                    FilterChip(
                        selected = selectedRegion == region,
                        onClick = {
                            selectedRegionName = if (selectedRegion == region && !isCatchPhoto) "" else region.name
                            onClearError()
                        },
                        enabled = !composerState.isSubmitting,
                        label = { Text(text = stringResource(id = region.labelResId)) }
                    )
                }
            }

            OutlinedTextField(
                value = locationName,
                onValueChange = {
                    locationName = it
                    onClearError()
                },
                label = {
                    Text(
                        text = stringResource(
                            id = if (isCatchPhoto) R.string.composer_location_required_label
                            else R.string.composer_location_label
                        )
                    )
                },
                singleLine = true,
                enabled = !composerState.isSubmitting,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = stringResource(id = R.string.composer_species_label),
                style = MaterialTheme.typography.labelLarge,
                color = InkPrimary
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                FishSpecies.entries.forEach { species ->
                    val isSelected = species in selectedSpecies
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            if (isSelected) {
                                selectedSpecies.remove(species)
                            } else if (selectedSpecies.size < PostValidator.MAX_SPECIES) {
                                selectedSpecies.add(species)
                            }
                            onClearError()
                        },
                        enabled = !composerState.isSubmitting,
                        label = { Text(text = stringResource(id = species.labelResId)) }
                    )
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    onClearError()
                },
                label = {
                    Text(
                        text = stringResource(
                            id = if (isCatchPhoto) R.string.composer_title_optional_label else R.string.composer_title_label
                        )
                    )
                },
                singleLine = true,
                enabled = !composerState.isSubmitting,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = content,
                onValueChange = {
                    content = it
                    onClearError()
                },
                label = {
                    Text(
                        text = stringResource(
                            id = if (isCatchPhoto) R.string.composer_memo_optional_label else R.string.composer_content_label
                        )
                    )
                },
                minLines = 4,
                maxLines = 8,
                enabled = !composerState.isSubmitting,
                modifier = Modifier.fillMaxWidth()
            )

            composerState.errorMessageResId?.let { resId ->
                Text(
                    text = stringResource(id = resId),
                    style = MaterialTheme.typography.bodyMedium,
                    color = SosCrimson
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    onSubmit(
                        selectedCategory,
                        title,
                        content,
                        selectedRegion,
                        locationName,
                        selectedSpecies.toList(),
                        selectedPhotoUris.toList()
                    )
                },
                enabled = !composerState.isSubmitting,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(vertical = 14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (composerState.isSubmitting) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = SurfaceWhite,
                            strokeWidth = 2.dp
                        )
                        Text(text = stringResource(id = R.string.composer_uploading))
                    }
                } else {
                    Text(text = stringResource(id = R.string.composer_submit_button))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
