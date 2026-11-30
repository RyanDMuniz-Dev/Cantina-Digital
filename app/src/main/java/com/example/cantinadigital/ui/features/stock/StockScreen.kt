package com.example.cantinadigital.ui.features.stock

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.cantinadigital.data.model.Product
import com.example.cantinadigital.ui.components.cards.StockItemCard
import com.example.cantinadigital.ui.components.forms.AddProductBottomSheet
import com.example.cantinadigital.ui.components.forms.EditProductBottomSheet
import com.example.cantinadigital.ui.features.stock.model.AddProductUiState

@Composable
fun StockScreen(
    modifier: Modifier = Modifier,
    viewModel: StockViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val products by viewModel.products.collectAsStateWithLifecycle()
    val addProductState by viewModel.addProductState.collectAsStateWithLifecycle()

    var showAddBottomSheet by remember { mutableStateOf(false) }
    var productToEdit by remember { mutableStateOf<Product?>(null) }

    LaunchedEffect(addProductState) {
        when (val state = addProductState) {
            is AddProductUiState.Success -> {
                showAddBottomSheet = false
                Toast.makeText(context, "Produto cadastrado com sucesso!", Toast.LENGTH_SHORT).show()
                viewModel.resetAddProductState()
            }
            is AddProductUiState.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                viewModel.resetAddProductState()
            }
            else -> {}
        }
    }

    StockContent(
        modifier = modifier,
        products = products,
        showAddBottomSheet = showAddBottomSheet,
        isSavingProduct = addProductState is AddProductUiState.Loading,
        productToEdit = productToEdit,
        onAddClick = { showAddBottomSheet = true },
        onDismissBottomSheet = { showAddBottomSheet = false },
        onConfirmAddProduct = { newProduct ->
            viewModel.addProduct(newProduct)
        },
        onEditClick = { selectedProduct ->
            productToEdit = selectedProduct
        },
        onDismissEditBottomSheet = {
            productToEdit = null
        },
        onConfirmUpdateProduct = { oldProduct, updatedProduct ->
            viewModel.updateProduct(oldProduct, updatedProduct)
            productToEdit = null
        },
        onConfirmDeleteProduct = { productToDelete ->
            viewModel.deleteProduct(productToDelete)
            productToEdit = null
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockContent(
    modifier: Modifier = Modifier,
    products: List<Product>,
    showAddBottomSheet: Boolean,
    productToEdit: Product?,
    isSavingProduct: Boolean,
    onAddClick: () -> Unit,
    onDismissBottomSheet: () -> Unit,
    onConfirmAddProduct: (Product) -> Unit,
    onEditClick: (Product) -> Unit,
    onDismissEditBottomSheet: () -> Unit,
    onConfirmUpdateProduct: (Product, Product) -> Unit,
    onConfirmDeleteProduct: (Product) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }

    val filteredProducts = remember(searchQuery, products) {
        if (searchQuery.isBlank()) {
            products
        } else {
            products.filter { product ->
                product.nome.contains(searchQuery, ignoreCase = true) ||
                        product.vendedor.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Scaffold(
        modifier = modifier,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Adicionar produto"
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = 16.dp,
                                end = 16.dp,
                                top = 8.dp,
                                bottom = 4.dp
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Estoque",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "${products.size} produtos cadastrados",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                stickyHeader {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    horizontal = 16.dp,
                                    vertical = 8.dp
                                ),
                            placeholder = {
                                Text("Buscar produto ou vendedor")
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Buscar"
                                )
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = { searchQuery = "" }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Clear,
                                            contentDescription = "Limpar busca"
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp)
                        )
                    }
                }

                items(
                    items = filteredProducts,
                    key = { product -> product.id }
                ) { product ->
                    StockItemCard(
                        item = product,
                        onEditClick = onEditClick
                    )
                }
            }

            if (isSavingProduct) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }

        if (showAddBottomSheet) {
            AddProductBottomSheet(
                isLoading = isSavingProduct,
                onDismissRequest = onDismissBottomSheet,
                onConfirmRequest = onConfirmAddProduct
            )
        }

        productToEdit?.let { oldProduct ->
            EditProductBottomSheet(
                modifier = Modifier,
                productToEdit = oldProduct,
                onDismissRequest = onDismissEditBottomSheet,
                onConfirmUpdate = { updatedProduct ->
                    onConfirmUpdateProduct(oldProduct, updatedProduct)
                },
                onConfirmDelete = onConfirmDeleteProduct
            )
        }
    }
}