package com.challenge.challengeliverpool.feature.search.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.ImageSearch
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.res.stringResource
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import coil.compose.AsyncImage
import com.challenge.challengeliverpool.R
import com.challenge.challengeliverpool.core.theme.LiverpoolSurface
import com.challenge.challengeliverpool.feature.search.domain.models.ProductModel
import java.text.NumberFormat
import java.util.Locale

private const val PRODUCT_IMAGE_SIZE_DP = 100

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(viewModel: SearchViewModel = hiltViewModel()) {
    val query by viewModel.query.collectAsStateWithLifecycle()
    var showMenu by remember { mutableStateOf(false) }
    val hasQuery = query.isNotBlank()

    val lazyPagingItems = viewModel.items.collectAsLazyPagingItems()
    val isRefreshing = hasQuery && lazyPagingItems.loadState.refresh is LoadState.Loading

    Scaffold(
        floatingActionButton = {
            Box(modifier = Modifier.wrapContentSize()) {
                FloatingActionButton(onClick = { showMenu = true }) {
                    Icon(
                        imageVector = Icons.Filled.Menu,
                        contentDescription = stringResource(R.string.sort_products)
                    )
                }
                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.sort_default)) },
                        onClick = {
                            viewModel.setMinSortPrice(null)
                            showMenu = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.sort_low_price)) },
                        onClick = {
                            viewModel.setMinSortPrice(true)
                            showMenu = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.sort_high_price)) },
                        onClick = {
                            viewModel.setMinSortPrice(false)
                            showMenu = false
                        }
                    )
                }
            }
        },
        topBar = {
            TopAppBar(title = { Text(text = stringResource(R.string.search_screen_title)) })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (isRefreshing) {
                CenterExpandingLinearProgress(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = viewModel::onQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(stringResource(R.string.search_placeholder)) },
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                if (hasQuery) {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            count = lazyPagingItems.itemCount,
                            key = { index ->
                                val item = lazyPagingItems[index]
                                item?.stableKey() ?: index
                            }
                        ) { index ->
                            lazyPagingItems[index]?.let { product ->
                                ProductItem(productModel = product)
                            }
                        }

                        when (val refreshState = lazyPagingItems.loadState.refresh) {
                            is LoadState.Loading -> Unit

                            is LoadState.Error -> {
                                item {
                                    Text(
                                        text = stringResource(
                                            R.string.error_prefix,
                                            refreshState.error.localizedMessage.orEmpty()
                                        ),
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            }

                            is LoadState.NotLoading -> {
                                if (lazyPagingItems.itemCount == 0) {
                                    item {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 48.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.ImageSearch,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(48.dp),
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Text(
                                                    text = stringResource(R.string.no_results_found),
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        when (val appendState = lazyPagingItems.loadState.append) {
                            is LoadState.Loading -> {
                                item {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        CircularProgressIndicator(modifier = Modifier.padding(16.dp))
                                    }
                                }
                            }

                            is LoadState.Error -> {
                                item {
                                    Text(
                                        text = stringResource(
                                            R.string.error_appending_prefix,
                                            appendState.error.localizedMessage.orEmpty()
                                        ),
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            }

                            else -> Unit
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProductItem(productModel: ProductModel) {
    val currencyFormat = rememberMxCurrencyFormat()

    Card(
        modifier = Modifier
            .fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = productModel.imageUrl,
                contentDescription = productModel.productDisplayName,
                modifier = Modifier.size(PRODUCT_IMAGE_SIZE_DP.dp),
                contentScale = ContentScale.Crop,
                placeholder = ColorPainter(LiverpoolSurface),
                error = ColorPainter(LiverpoolSurface)
            )
            Column(modifier = Modifier.padding(start = 16.dp)) {
                Text(
                    text = productModel.productDisplayName,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(4.dp))
                PriceRow(
                    listPrice = productModel.listPrice,
                    promoPrice = productModel.promoPrice,
                    currencyFormat = currencyFormat
                )
                Spacer(modifier = Modifier.height(4.dp))
                if (productModel.variantsColor.isNotBlank()) {
                    Text(
                        text = stringResource(R.string.colors_prefix, productModel.variantsColor),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

@Composable
private fun PriceRow(
    listPrice: Double,
    promoPrice: Double,
    currencyFormat: NumberFormat
) {
    val hasDiscount = promoPrice > 0.0 && listPrice > promoPrice

    Row {
        if (hasDiscount) {
            Text(
                text = currencyFormat.format(listPrice),
                style = MaterialTheme.typography.bodySmall,
                textDecoration = TextDecoration.LineThrough,
                modifier = Modifier.padding(end = 8.dp)
            )
        }

        Text(
            text = currencyFormat.format(if (promoPrice > 0.0) promoPrice else listPrice),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun rememberMxCurrencyFormat(): NumberFormat {
    return remember {
        NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-MX"))
    }
}

private fun ProductModel.stableKey(): Any = "${productDisplayName}_$imageUrl"

@Composable
private fun CenterExpandingLinearProgress(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = color.copy(alpha = 0.15f),
    barHeight: Dp = 4.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "centerProgress")
    val fraction by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "progressFraction"
    )

    Canvas(
        modifier = modifier.height(barHeight)
    ) {
        drawRect(color = trackColor)

        val halfWidth = size.width * fraction / 2f
        val centerX = size.width / 2f
        drawRect(
            color = color,
            topLeft = Offset(x = centerX - halfWidth, y = 0f),
            size = Size(width = halfWidth * 2f, height = size.height)
        )
    }
}
