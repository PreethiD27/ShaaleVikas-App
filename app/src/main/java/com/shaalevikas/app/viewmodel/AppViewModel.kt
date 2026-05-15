package com.shaalevikas.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import com.shaalevikas.app.data.Need
import com.shaalevikas.app.data.Pledge
import com.shaalevikas.app.data.User
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class AppViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()

    // --- Authentication State ---
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser

    // --- Data State (Real-time Flows) ---
    private val _needs = MutableStateFlow<List<Need>>(emptyList())
    val needs: StateFlow<List<Need>> = _needs

    private val _pledges = MutableStateFlow<List<Pledge>>(emptyList())
    val pledges: StateFlow<List<Pledge>> = _pledges

    private val _alumni = MutableStateFlow<List<User>>(emptyList())
    val alumni: StateFlow<List<User>> = _alumni

    // --- UI State ---
    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        startRealtimeListeners()
    }

    private fun startRealtimeListeners() {
        viewModelScope.launch {
            // 1. Listen for School Needs
            db.collection("needs").orderBy("createdAt")
                .addSnapshotListener { snapshot, e ->
                    if (e != null) return@addSnapshotListener
                    _needs.value = snapshot?.toObjects(Need::class.java) ?: emptyList()
                    _isLoading.value = false
                }

            // 2. Listen for Alumni Profiles
            db.collection("users").whereEqualTo("role", "alumni")
                .addSnapshotListener { snapshot, e ->
                    if (e != null) return@addSnapshotListener
                    _alumni.value = snapshot?.toObjects(User::class.java) ?: emptyList()
                }

            // 3. Listen for Pledges
            db.collection("pledges").orderBy("date")
                .addSnapshotListener { snapshot, e ->
                    if (e != null) return@addSnapshotListener
                    _pledges.value = snapshot?.toObjects(Pledge::class.java) ?: emptyList()
                }
        }
    }

    // --- Auth Logic (Using Firestore for Role-Based Simulation) ---
    fun login(userIdInput: String, passwordInput: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            val normalizedId = userIdInput.trim().lowercase()

            // Query user from Firestore
            db.collection("users")
                .whereEqualTo("userId", normalizedId)
                .get()
                .addOnSuccessListener { result ->
                    val user = result.toObjects(User::class.java).firstOrNull()
                    if (user != null) {
                        if (user.password == passwordInput) {
                            _currentUser.value = user
                            onResult(true, "Success")
                        } else {
                            onResult(false, "Invalid Password")
                        }
                    } else {
                        // Auto-provision admin if database is new (matching React logic)
                        if (normalizedId.contains("admin")) {
                            val newAdmin = User(
                                id = UUID.randomUUID().toString(),
                                userId = normalizedId,
                                role = "headmaster",
                                name = "Headmaster",
                                password = passwordInput.ifEmpty { "admin" }
                            )
                            db.collection("users").document(newAdmin.userId).set(newAdmin)
                            _currentUser.value = newAdmin
                            onResult(true, "Admin Provisioned Successfully")
                        } else {
                            onResult(false, "User not found")
                        }
                    }
                    _isLoading.value = false
                }
                .addOnFailureListener {
                    onResult(false, "Network error: ${it.message}")
                    _isLoading.value = false
                }
        }
    }

    fun logout() {
        _currentUser.value = null
    }

    fun changePassword(oldPass: String, newPass: String, onResult: (Boolean, String) -> Unit) {
        val user = _currentUser.value ?: return onResult(false, "Not logged in")
        if (user.password != oldPass) {
            return onResult(false, "Incorrect old password")
        }
        
        db.collection("users").document(user.userId)
            .update("password", newPass)
            .addOnSuccessListener {
                _currentUser.value = user.copy(password = newPass)
                onResult(true, "Password updated successfully!")
            }
            .addOnFailureListener {
                onResult(false, "Update failed: ${it.message}")
            }
    }

    // --- Needs Logic (Cloud Persistence) ---
    fun addNeed(title: String, category: String, targetCost: Double, description: String, beforePhoto: String?) {
        val id = UUID.randomUUID().toString()
        val newNeed = Need(
            id = id,
            title = title,
            category = category,
            description = description,
            targetCost = targetCost,
            beforePhotoUrl = beforePhoto
        )
        db.collection("needs").document(id).set(newNeed)
    }

    fun deleteNeed(id: String) {
        db.collection("needs").document(id).delete()
    }

    // --- Pledge Logic (Atomic Updates in Firestore) ---
    fun addPledge(needId: String, donorName: String, amount: Double) {
        val pledgeId = UUID.randomUUID().toString()
        val newPledge = Pledge(
            id = pledgeId,
            needId = needId,
            donorName = donorName,
            amount = amount
        )

        // 1. Add the pledge document
        db.collection("pledges").document(pledgeId).set(newPledge)

        // 2. Increment the 'currentFunds' in the Need document
        val needRef = db.collection("needs").document(needId)
        db.runTransaction { transaction ->
            val snapshot = transaction.get(needRef)
            val currentFunds = snapshot.getDouble("currentFunds") ?: 0.0
            val targetCost = snapshot.getDouble("targetCost") ?: 0.0
            val newFunds = currentFunds + amount
            
            val status = if (newFunds >= targetCost) "Work in Progress" else "Pledged"
            
            transaction.update(needRef, "currentFunds", newFunds)
            transaction.update(needRef, "status", status)
        }.addOnFailureListener {
            println("Transaction failed: ${it.message}")
        }
    }

    // --- Alumni Management Logic ---
    fun addAlumnus(name: String, batch: String, phone: String) {
        val cleanName = name.lowercase().replace("\\s+".toRegex(), "")
        val batchYear = batch.ifEmpty { "2024" }
        val generatedId = "${cleanName}_$batchYear"
        val generatedPass = (100000..999999).random().toString()

        val newAlumnus = User(
            id = UUID.randomUUID().toString(),
            userId = generatedId,
            role = "alumni",
            name = name,
            password = generatedPass,
            batch = batch,
            phone = phone
        )
        
        db.collection("users").document(newAlumnus.userId).set(newAlumnus)
    }

    fun deleteAlumnus(id: String) {
        // Find the user by ID field and delete from Firestore
        db.collection("users").whereEqualTo("id", id).get().addOnSuccessListener { result ->
            for (doc in result) {
                doc.reference.delete()
            }
        }
    }
}
