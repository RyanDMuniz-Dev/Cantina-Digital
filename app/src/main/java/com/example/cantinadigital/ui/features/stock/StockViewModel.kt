package com.example.cantinadigital.ui.features.stock

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cantinadigital.data.model.Product
import com.example.cantinadigital.data.repository.AuditLogRepository
import com.example.cantinadigital.data.repository.AuthRepository
import com.example.cantinadigital.data.repository.ProductRepository
import com.example.cantinadigital.ui.features.stock.model.AddProductUiState
import com.example.cantinadigital.ui.features.stock.model.DeleteProductUiState
import com.example.cantinadigital.ui.features.stock.model.UpdateProductUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StockViewModel @Inject constructor(
    private val repository: ProductRepository,
    private val auditLogRepository: AuditLogRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _addProductState = MutableStateFlow<AddProductUiState>(AddProductUiState.Idle)
    private val _updateProductState = MutableStateFlow<UpdateProductUiState>(UpdateProductUiState.Idle)
    private val _deleteProductState = MutableStateFlow<DeleteProductUiState>(DeleteProductUiState.Idle)

    val addProductState: StateFlow<AddProductUiState> = _addProductState.asStateFlow()
    val products: StateFlow<List<Product>> = repository.getProductFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private suspend fun getUserData(): Pair<String, String> {
        val userResult = authRepository.getDadosUsuarioLogado()
        val userData = userResult.getOrNull()
        val name = userData?.get("nome") as? String ?: "Atendente"
        val userClass = userData?.get("turma") as? String ?: ""
        return Pair(name, userClass)
    }

    /**
     * registra a ação no log de auditoria. Uma falha aqui não deve afetar
     * o resultado da operação principal (nem derrubar o app).
     */
    private suspend fun logProductAction(action: String, description: String) {
        try {
            val (userName, userClass) = getUserData()
            auditLogRepository.logAction(
                type = "PRODUTO",
                action = action,
                description = description,
                username = userName,
                userClass = userClass
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("StockViewModel", "Falha ao registrar o log de auditoria", e)
        }
    }

    fun addProduct(product: Product) {
        if (_addProductState.value is AddProductUiState.Loading) return

        viewModelScope.launch {
            _addProductState.value = AddProductUiState.Loading

            if (repository.addProduct(product)) {
                _addProductState.value = AddProductUiState.Success
                logProductAction(
                    action = "CRIAR",
                    description = "Cadastrou o produto '${product.nome}' (${product.vendedor})"
                )
            } else {
                _addProductState.value = AddProductUiState.Error("Falha ao salvar produto no banco.")
            }
        }
    }

    fun updateProduct(oldProduct: Product, newProduct: Product) {
        viewModelScope.launch {
            if (repository.updateProduct(newProduct)) {
                _updateProductState.value = UpdateProductUiState.Success
                logProductAction(
                    action = "ATUALIZAR",
                    description = describeChanges(oldProduct, newProduct)
                )
            } else {
                _updateProductState.value = UpdateProductUiState.Error("Falha ao atualizar produto no banco")
            }
        }
    }

    fun deleteProduct(product: Product) {
        viewModelScope.launch {
            if (repository.deleteProduct(product)) {
                _deleteProductState.value = DeleteProductUiState.Success
                logProductAction(
                    action = "EXCLUIR",
                    description = "Removeu o produto '${product.nome}'"
                )
            } else {
                _deleteProductState.value = DeleteProductUiState.Error("Falha ao deletar produto no banco")
            }
        }
    }

    fun resetAddProductState() {
        _addProductState.value = AddProductUiState.Idle
    }

    /** Monta a descrição do log com o que mudou entre os dois produtos. */
    private fun describeChanges(oldProduct: Product, newProduct: Product): String {
        val changes = mutableListOf<String>()

        if (oldProduct.nome != newProduct.nome) {
            changes.add("nome de '${oldProduct.nome}' para '${newProduct.nome}'")
        }
        if (oldProduct.valor != newProduct.valor) {
            changes.add("preço de R$ %.2f para R$ %.2f".format(oldProduct.valor, newProduct.valor))
        }
        if (oldProduct.quantidade != newProduct.quantidade) {
            changes.add("estoque de ${oldProduct.quantidade} para ${newProduct.quantidade}")
        }
        if (oldProduct.vendedor != newProduct.vendedor) {
            changes.add("vendedor de '${oldProduct.vendedor}' para '${newProduct.vendedor}'")
        }

        return if (changes.isNotEmpty()) {
            "Atualizou ${newProduct.nome}: " + changes.joinToString(", ")
        } else {
            "Atualizou informações de '${newProduct.nome}'"
        }
    }

}
