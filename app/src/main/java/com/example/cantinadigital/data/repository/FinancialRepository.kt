package com.example.cantinadigital.data.repository

import android.util.Log
import com.example.cantinadigital.data.model.FinancialTransaction
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FinancialRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
) {

    private val transactionPath: String = "movimentacoes"

    fun getTransactions(): Flow<List<FinancialTransaction>> = callbackFlow {
        val listener = firestore.collection(transactionPath)
            .orderBy("data_hora", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val transactions = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(FinancialTransaction::class.java)
                } ?: emptyList()

                trySend(transactions)

            }

        awaitClose { listener.remove() }
    }

    suspend fun addTransaction(transaction: FinancialTransaction): Boolean {
        return try {
            val docRef = firestore.collection(transactionPath).document()
            val transactionWithDetails = transaction.copy(
                id = docRef.id,
                dataHora = Timestamp.now()
            )
            docRef.set(transactionWithDetails).await()
            true
        } catch (e: Exception) {
            Log.e("FinancialRepository", "Falha ao registrar a transação financeira", e)
            false
        }
    }

}