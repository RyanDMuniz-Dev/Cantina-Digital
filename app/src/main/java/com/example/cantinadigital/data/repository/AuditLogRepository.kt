package com.example.cantinadigital.data.repository

import com.example.cantinadigital.data.model.AuditLog
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class AuditLogRepository @Inject constructor (
  private val firestore: FirebaseFirestore,
) {

    private val logPath: String = "audit_logs"

    // Nome do campo no Firestore (veja @PropertyName em AuditLog.dateTime).
    private val dateTimeField: String = "data_hora"

    suspend fun logAction(
        type: String,
        action: String,
        description: String,
        username: String,
        userClass: String = ""
    ) {

        val log = AuditLog(
            type = type,
            action = action,
            description = description,
            username = username,
            userClass = userClass,
            dateTime = Timestamp.now()
        )

        firestore.collection(logPath).add(log).await()

    }

    /**
     * Escuta em tempo real apenas os [limit] logs mais recentes.
     */
    fun getRecentLogs(limit: Long = 5): Flow<List<AuditLog>> = callbackFlow {
        val listener = firestore.collection(logPath)
            .orderBy(dateTimeField, Query.Direction.DESCENDING)
            .limit(limit)
            .addSnapshotListener { snapshots, error ->

                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val logs = snapshots?.toObjects(AuditLog::class.java) ?: emptyList()
                trySend(logs)

            }
        awaitClose { listener.remove() }
    }

    /**
     * Busca única dos logs mais recentes (tela de Logs). Limitada a [limit] documentos.
     */
    suspend fun getLogsOnce(limit: Long = 200): List<AuditLog> {
        val snapshot = firestore.collection(logPath)
            .orderBy(dateTimeField, Query.Direction.DESCENDING)
            .limit(limit)
            .get()
            .await()
        return snapshot.toObjects(AuditLog::class.java)
    }

}
