package com.example.cantinadigital.data.repository

import android.util.Log
import com.example.cantinadigital.data.model.Product
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class ProductRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
) {

    private val path: String = "produtos"

    private companion object {
        const val TAG = "ProductRepository"
    }

    fun getProductFlow(): Flow<List<Product>> = callbackFlow {
        val listener = firestore.collection(path)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val products = snapshot.toObjects(Product::class.java)
                    trySend(products)
                }
            }

        awaitClose { listener.remove() }
    }

    suspend fun addProduct(product: Product): Boolean =
        execute("adicionar produto") {
            firestore.collection(path)
                .add(product)
                .await()
        }

    suspend fun updateProduct(product: Product): Boolean {
        if (product.id.isBlank()) return false

        return execute("atualizar produto") {
            firestore.collection(path)
                .document(product.id)
                .set(product)
                .await()
        }
    }

    suspend fun deleteProduct(product: Product): Boolean {
        if (product.id.isBlank()) return false

        return execute("excluir produto") {
            firestore.collection(path)
                .document(product.id)
                .delete()
                .await()
        }
    }

    /**
     * Executa a operação e devolve true/false, no mesmo padrão do OrderRepository.
     * O cancelamento da coroutine é repassado, não tratado como erro.
     */
    private suspend fun execute(operation: String, block: suspend () -> Unit): Boolean =
        try {
            block()
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Falha ao $operation", e)
            false
        }

}
