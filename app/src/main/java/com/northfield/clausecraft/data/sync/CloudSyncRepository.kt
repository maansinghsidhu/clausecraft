package com.northfield.clausecraft.data.sync

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.northfield.clausecraft.BuildConfig
import com.northfield.clausecraft.data.ai.AiRedlinePacket
import com.northfield.clausecraft.domain.ContractScanResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class CloudSyncState(
    val isFirebaseConfigured: Boolean = false,
    val signedInEmail: String? = null,
    val userUid: String? = null,
    val isSyncing: Boolean = false,
    val lastSyncedEpochMs: Long? = null,
    val statusMessage: String = "",
)

class CloudSyncRepository(
    private val context: Context,
) {
    private val stateFlow = MutableStateFlow(
        CloudSyncState(
            isFirebaseConfigured = isFirebaseInitialized(),
        ),
    )
    val syncState: StateFlow<CloudSyncState> = stateFlow.asStateFlow()

    fun refreshSession() {
        val auth = resolveTenantAuth() ?: run {
            stateFlow.update {
                it.copy(
                    isFirebaseConfigured = false,
                    signedInEmail = null,
                    userUid = null,
                )
            }
            return
        }
        val user = auth.currentUser
        stateFlow.update {
            it.copy(
                isFirebaseConfigured = true,
                signedInEmail = user?.email,
                userUid = user?.uid,
            )
        }
    }

    suspend fun signInWithGoogle(activityContext: Context): Result<String> = withContext(Dispatchers.Main) {
        val auth = resolveTenantAuth()
            ?: return@withContext Result.failure(IllegalStateException("Cloud sync not configured in this build"))

        val clientIdRes = activityContext.resources.getIdentifier(
            "default_web_client_id",
            "string",
            activityContext.packageName,
        )
        if (clientIdRes == 0) {
            return@withContext Result.failure(
                IllegalStateException("Google OAuth client ID is not provisioned yet"),
            )
        }
        val webClientId = activityContext.getString(clientIdRes)
        if (webClientId.isBlank()) {
            return@withContext Result.failure(
                IllegalStateException("Google OAuth client ID is empty"),
            )
        }

        runCatching {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val credentialManager = CredentialManager.create(activityContext)
            val result = credentialManager.getCredential(activityContext, request)
            val googleCredential = GoogleIdTokenCredential.createFrom(result.credential.data)
            val firebaseCred = GoogleAuthProvider.getCredential(googleCredential.idToken, null)
            val authResult = withContext(Dispatchers.IO) {
                auth.signInWithCredential(firebaseCred).await()
            }
            val user = authResult.user
            stateFlow.update {
                it.copy(
                    signedInEmail = user?.email,
                    userUid = user?.uid,
                    statusMessage = "Connected as ${user?.email ?: "creator"}",
                )
            }
            user?.email ?: "Connected"
        }.onFailure { err ->
            stateFlow.update { it.copy(statusMessage = err.message ?: "Sign-in cancelled") }
        }
    }

    fun signOut() {
        resolveTenantAuth()?.signOut()
        stateFlow.update {
            it.copy(
                signedInEmail = null,
                userUid = null,
                statusMessage = "Signed out",
            )
        }
    }

    suspend fun syncVault(
        contracts: List<ContractScanResult>,
        latestAiPacket: AiRedlinePacket? = null,
    ): Result<Int> = withContext(Dispatchers.IO) {
        val auth = resolveTenantAuth()
            ?: return@withContext Result.failure(IllegalStateException("Cloud sync unavailable"))
        val uid = auth.currentUser?.uid
            ?: return@withContext Result.failure(IllegalStateException("Sign in to sync contracts"))
        val db = resolveNamedFirestore()
            ?: return@withContext Result.failure(IllegalStateException("Firestore unavailable"))

        stateFlow.update { it.copy(isSyncing = true) }
        runCatching {
            var synced = 0
            contracts.take(50).forEach { scan ->
                val docRef = db.collection("users")
                    .document(uid)
                    .collection("records")
                    .document("contracts")
                    .collection("items")
                    .document(scan.id)

                val payload = mapOf(
                    "id" to scan.id,
                    "title" to scan.title,
                    "clientName" to scan.clientName,
                    "preset" to scan.preset.name,
                    "dealSafetyScore" to scan.dealSafetyScore,
                    "paymentDueDays" to scan.paymentDueDays,
                    "killFeePercent" to scan.killFeePercent,
                    "effectiveHourlyRate" to scan.simulation.effectiveHourlyRate,
                    "createdAtEpochMs" to scan.createdAtEpochMs,
                )
                docRef.set(payload, SetOptions.merge()).await()
                synced++
            }

            if (latestAiPacket != null) {
                db.collection("users")
                    .document(uid)
                    .collection("ai_history")
                    .document("latest_redline")
                    .set(
                        mapOf(
                            "executiveSummary" to latestAiPacket.executiveSummary,
                            "negotiationPriority" to latestAiPacket.negotiationPriority,
                            "updatedAtEpochMs" to System.currentTimeMillis(),
                        ),
                        SetOptions.merge(),
                    ).await()
            }

            val now = System.currentTimeMillis()
            stateFlow.update {
                it.copy(
                    isSyncing = false,
                    lastSyncedEpochMs = now,
                    statusMessage = "Synced $synced contract(s) to cloud vault",
                )
            }
            synced
        }.onFailure { err ->
            stateFlow.update {
                it.copy(
                    isSyncing = false,
                    statusMessage = err.message ?: "Sync failed",
                )
            }
        }
    }

    private fun isFirebaseInitialized(): Boolean {
        return runCatching {
            FirebaseApp.getApps(context.applicationContext).isNotEmpty()
        }.getOrDefault(false)
    }

    private fun resolveTenantAuth(): FirebaseAuth? {
        if (!isFirebaseInitialized()) return null
        return runCatching {
            FirebaseAuth.getInstance().apply {
                setTenantId(BuildConfig.FIREBASE_TENANT_ID)
            }
        }.getOrNull()
    }

    private fun resolveNamedFirestore(): FirebaseFirestore? {
        if (!isFirebaseInitialized()) return null
        return runCatching {
            FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)
        }.getOrNull()
    }
}
