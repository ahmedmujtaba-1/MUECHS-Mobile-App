package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SocietyViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = SocietyRepository(database.societyDao())

    // Current Logged-in User
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    // Login Form State
    var loginUsername = MutableStateFlow("")
    var loginPassword = MutableStateFlow("")
    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    // Master flows from repository
    val flats = repository.allFlats.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val users = repository.allUsers.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val staffList = repository.allStaff.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val parkingSlots = repository.allParkingSlots.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val payments = repository.allPayments.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val complaints = repository.allComplaints.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val notices = repository.allNotices.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val visitorEntries = repository.allVisitorEntries.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val staffAttendance = repository.allStaffAttendance.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Search and Filter States
    val flatSearchQuery = MutableStateFlow("")
    val userSearchQuery = MutableStateFlow("")
    val staffSearchQuery = MutableStateFlow("")
    val parkingSearchQuery = MutableStateFlow("")
    val paymentSearchQuery = MutableStateFlow("")
    val paymentFilterType = MutableStateFlow("All") // "All", "Monthly Dues", "Security Charges", "Other"
    val paymentFilterStatus = MutableStateFlow("All") // "All", "Paid", "Pending"
    val complaintSearchQuery = MutableStateFlow("")
    val noticeSearchQuery = MutableStateFlow("")
    
    // Guard Filter States
    val visitorSearchQuery = MutableStateFlow("")
    val visitorDateFilter = MutableStateFlow("") // format YYYY-MM-DD
    val attendanceSearchQuery = MutableStateFlow("")
    val attendanceDateFilter = MutableStateFlow("") // format YYYY-MM-DD

    // Filtered lists (MVI/Reactive style)
    val filteredFlats = combine(flats, flatSearchQuery) { list, query ->
        if (query.isBlank()) list else list.filter {
            it.flatNumber.contains(query, ignoreCase = true) || it.ownerName.contains(query, ignoreCase = true) || it.block.contains(query, ignoreCase = true)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredUsers = combine(users, userSearchQuery) { list, query ->
        if (query.isBlank()) list else list.filter {
            it.fullName.contains(query, ignoreCase = true) || it.username.contains(query, ignoreCase = true) || (it.flatNumber?.contains(query, ignoreCase = true) == true)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredStaff = combine(staffList, staffSearchQuery) { list, query ->
        if (query.isBlank()) list else list.filter {
            it.name.contains(query, ignoreCase = true) || it.role.contains(query, ignoreCase = true)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredParkingSlots = combine(parkingSlots, parkingSearchQuery) { list, query ->
        if (query.isBlank()) list else list.filter {
            it.slotNumber.contains(query, ignoreCase = true) || (it.assignedToFlat?.contains(query, ignoreCase = true) == true)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredPayments = combine(payments, paymentSearchQuery, paymentFilterType, paymentFilterStatus) { list, query, type, status ->
        var result = list
        if (query.isNotBlank()) {
            result = result.filter {
                it.tenantName.contains(query, ignoreCase = true) || it.flatNumber.contains(query, ignoreCase = true) || it.invoiceNumber.contains(query, ignoreCase = true)
            }
        }
        if (type != "All") {
            result = result.filter { it.type == type }
        }
        if (status != "All") {
            result = result.filter { it.status == status }
        }
        result
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredComplaints = combine(complaints, complaintSearchQuery) { list, query ->
        if (query.isBlank()) list else list.filter {
            it.title.contains(query, ignoreCase = true) || it.description.contains(query, ignoreCase = true) || it.residentName.contains(query, ignoreCase = true)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredNotices = combine(notices, noticeSearchQuery) { list, query ->
        if (query.isBlank()) list else list.filter {
            it.title.contains(query, ignoreCase = true) || it.content.contains(query, ignoreCase = true)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredVisitors = combine(visitorEntries, visitorSearchQuery, visitorDateFilter) { list, query, date ->
        var result = list
        if (query.isNotBlank()) {
            result = result.filter {
                it.visitorName.contains(query, ignoreCase = true) || it.flatNumber.contains(query, ignoreCase = true) || it.vehicleNumber.contains(query, ignoreCase = true)
            }
        }
        if (date.isNotBlank()) {
            result = result.filter { it.entryTime.startsWith(date) }
        }
        result
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredAttendance = combine(staffAttendance, attendanceSearchQuery, attendanceDateFilter) { list, query, date ->
        var result = list
        if (query.isNotBlank()) {
            result = result.filter {
                it.staffName.contains(query, ignoreCase = true) || it.role.contains(query, ignoreCase = true)
            }
        }
        if (date.isNotBlank()) {
            result = result.filter { it.timestamp.startsWith(date) }
        }
        result
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Form Action Status / Dialog Messages
    private val _uiMessage = MutableStateFlow<String?>(null)
    val uiMessage: StateFlow<String?> = _uiMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repository.prepopulateIfNeeded()
        }
    }

    fun clearUiMessage() {
        _uiMessage.value = null
    }

    // Authentication Logic
    fun login() {
        viewModelScope.launch {
            val username = loginUsername.value.trim()
            val password = loginPassword.value.trim()

            if (username.isBlank() || password.isBlank()) {
                _loginError.value = "Please enter both username and password"
                return@launch
            }

            val user = repository.getUserByUsername(username)
            if (user != null && user.password == password) {
                _currentUser.value = user
                _loginError.value = null
            } else {
                _loginError.value = "Invalid username or password"
            }
        }
    }

    fun logout() {
        _currentUser.value = null
        loginUsername.value = ""
        loginPassword.value = ""
        _loginError.value = null
    }

    // Helper: current date and time strings
    fun getCurrentDateString(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    fun getCurrentDateTimeString(): String {
        return SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
    }

    // PROFILE MANAGEMENT (Manager, Resident)
    fun updateProfile(fullName: String, phone: String, newPassword: String) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val updatedUser = user.copy(
                fullName = fullName.ifBlank { user.fullName },
                phone = phone,
                password = newPassword.ifBlank { user.password }
            )
            repository.updateUser(updatedUser)
            _currentUser.value = updatedUser
            _uiMessage.value = "Profile updated successfully!"
        }
    }

    // FLAT CRUD
    fun addFlat(flatNumber: String, block: String, status: String, ownerName: String) {
        if (flatNumber.isBlank() || block.isBlank()) {
            _uiMessage.value = "Flat number and Block cannot be empty"
            return
        }
        viewModelScope.launch {
            repository.insertFlat(Flat(flatNumber = flatNumber, block = block, status = status, ownerName = ownerName.ifBlank { "N/A" }))
            _uiMessage.value = "Flat $flatNumber added successfully"
        }
    }

    fun updateFlat(flat: Flat) {
        viewModelScope.launch {
            repository.updateFlat(flat)
            _uiMessage.value = "Flat ${flat.flatNumber} updated successfully"
        }
    }

    fun deleteFlat(flat: Flat) {
        viewModelScope.launch {
            repository.deleteFlat(flat)
            _uiMessage.value = "Flat ${flat.flatNumber} deleted"
        }
    }

    // USER CRUD
    fun addUser(username: String, pword: String, fullName: String, role: String, flatNumber: String?, phone: String) {
        if (username.isBlank() || pword.isBlank() || fullName.isBlank()) {
            _uiMessage.value = "Username, password, and full name are required"
            return
        }
        viewModelScope.launch {
            val exists = repository.getUserByUsername(username)
            if (exists != null) {
                _uiMessage.value = "Username already exists"
                return@launch
            }
            repository.insertUser(User(username = username, password = pword, fullName = fullName, role = role, flatNumber = flatNumber, phone = phone))
            _uiMessage.value = "User $fullName ($role) created successfully"
        }
    }

    fun updateUser(user: User) {
        viewModelScope.launch {
            repository.updateUser(user)
            if (user.id == _currentUser.value?.id) {
                _currentUser.value = user
            }
            _uiMessage.value = "User ${user.fullName} updated successfully"
        }
    }

    fun deleteUser(user: User) {
        viewModelScope.launch {
            repository.deleteUser(user)
            _uiMessage.value = "User ${user.fullName} deleted"
        }
    }

    // STAFF CRUD
    fun addStaff(name: String, role: String, phone: String, salary: Double, workingHours: String) {
        if (name.isBlank() || role.isBlank()) {
            _uiMessage.value = "Staff name and role are required"
            return
        }
        viewModelScope.launch {
            repository.insertStaff(Staff(name = name, role = role, phone = phone, salary = salary, workingHours = workingHours))
            _uiMessage.value = "Staff $name added successfully"
        }
    }

    fun updateStaff(staff: Staff) {
        viewModelScope.launch {
            repository.updateStaff(staff)
            _uiMessage.value = "Staff ${staff.name} updated successfully"
        }
    }

    fun deleteStaff(staff: Staff) {
        viewModelScope.launch {
            repository.deleteStaff(staff)
            _uiMessage.value = "Staff ${staff.name} deleted"
        }
    }

    // PARKING SLOT CRUD
    fun addParkingSlot(slotNumber: String, assignedToFlat: String?, status: String) {
        if (slotNumber.isBlank()) {
            _uiMessage.value = "Slot number is required"
            return
        }
        viewModelScope.launch {
            repository.insertParkingSlot(ParkingSlot(slotNumber = slotNumber, assignedToFlat = assignedToFlat, status = status))
            _uiMessage.value = "Parking slot $slotNumber added"
        }
    }

    fun updateParkingSlot(slot: ParkingSlot) {
        viewModelScope.launch {
            repository.updateParkingSlot(slot)
            _uiMessage.value = "Parking slot ${slot.slotNumber} updated"
        }
    }

    fun deleteParkingSlot(slot: ParkingSlot) {
        viewModelScope.launch {
            repository.deleteParkingSlot(slot)
            _uiMessage.value = "Parking slot ${slot.slotNumber} deleted"
        }
    }

    // PAYMENT CRUD
    fun addPayment(tenantName: String, flatNumber: String, amount: Double, paymentDate: String, type: String, status: String) {
        if (tenantName.isBlank() || flatNumber.isBlank() || amount <= 0.0) {
            _uiMessage.value = "Tenant name, flat number, and valid amount are required"
            return
        }
        val invoiceNo = "INV-${(100..999).random()}-${(1000..9999).random()}"
        viewModelScope.launch {
            repository.insertPayment(Payment(
                tenantName = tenantName,
                flatNumber = flatNumber,
                amount = amount,
                paymentDate = paymentDate.ifBlank { getCurrentDateString() },
                type = type,
                status = status,
                invoiceNumber = invoiceNo
            ))
            _uiMessage.value = "Payment record created with invoice $invoiceNo"
        }
    }

    fun updatePayment(payment: Payment) {
        viewModelScope.launch {
            repository.updatePayment(payment)
            _uiMessage.value = "Invoice ${payment.invoiceNumber} updated"
        }
    }

    fun deletePayment(payment: Payment) {
        viewModelScope.launch {
            repository.deletePayment(payment)
            _uiMessage.value = "Invoice ${payment.invoiceNumber} deleted"
        }
    }

    fun markPaymentAsPaid(payment: Payment) {
        viewModelScope.launch {
            val updated = payment.copy(status = "Paid", paymentDate = getCurrentDateString())
            repository.updatePayment(updated)
            _uiMessage.value = "Payment of ${payment.amount} successfully confirmed!"
        }
    }

    // COMPLAINTS CRUD
    fun addComplaint(title: String, description: String) {
        val user = currentUser.value ?: return
        if (title.isBlank() || description.isBlank()) {
            _uiMessage.value = "Title and description cannot be empty"
            return
        }
        viewModelScope.launch {
            repository.insertComplaint(Complaint(
                residentName = user.fullName,
                title = title,
                description = description,
                dateSubmitted = getCurrentDateString(),
                status = "Pending"
            ))
            _uiMessage.value = "Complaint submitted successfully"
        }
    }

    fun updateComplaint(complaint: Complaint) {
        viewModelScope.launch {
            repository.updateComplaint(complaint)
            _uiMessage.value = "Complaint updated successfully"
        }
    }

    fun deleteComplaint(complaint: Complaint) {
        viewModelScope.launch {
            repository.deleteComplaint(complaint)
            _uiMessage.value = "Complaint deleted"
        }
    }

    // NOTICE CRUD
    fun addNotice(title: String, content: String) {
        val user = currentUser.value ?: return
        if (title.isBlank() || content.isBlank()) {
            _uiMessage.value = "Title and content cannot be empty"
            return
        }
        viewModelScope.launch {
            repository.insertNotice(Notice(
                title = title,
                content = content,
                datePosted = getCurrentDateString(),
                postedBy = user.fullName
            ))
            _uiMessage.value = "Notice posted successfully"
        }
    }

    fun updateNotice(notice: Notice) {
        viewModelScope.launch {
            repository.updateNotice(notice)
            _uiMessage.value = "Notice updated successfully"
        }
    }

    fun deleteNotice(notice: Notice) {
        viewModelScope.launch {
            repository.deleteNotice(notice)
            _uiMessage.value = "Notice deleted"
        }
    }

    // VISITOR ENTRY CRUD (Guard)
    fun addVisitorEntry(visitorName: String, phone: String, flatNumber: String, vehicleNumber: String, purpose: String) {
        if (visitorName.isBlank() || phone.isBlank() || flatNumber.isBlank()) {
            _uiMessage.value = "Visitor name, phone number, and flat number are required"
            return
        }
        viewModelScope.launch {
            repository.insertVisitorEntry(VisitorEntry(
                visitorName = visitorName,
                phone = phone,
                flatNumber = flatNumber,
                vehicleNumber = vehicleNumber.ifBlank { "N/A" },
                entryTime = getCurrentDateTimeString(),
                purpose = purpose
            ))
            _uiMessage.value = "Visitor entry registered successfully"
        }
    }

    fun updateVisitorExit(visitorEntry: VisitorEntry) {
        viewModelScope.launch {
            val updated = visitorEntry.copy(exitTime = getCurrentDateTimeString())
            repository.updateVisitorEntry(updated)
            _uiMessage.value = "Visitor exit registered at ${updated.exitTime}"
        }
    }
    
    fun updateVisitorEntry(visitorEntry: VisitorEntry) {
        viewModelScope.launch {
            repository.updateVisitorEntry(visitorEntry)
            _uiMessage.value = "Visitor log updated"
        }
    }

    fun deleteVisitorEntry(visitorEntry: VisitorEntry) {
        viewModelScope.launch {
            repository.deleteVisitorEntry(visitorEntry)
            _uiMessage.value = "Visitor entry deleted"
        }
    }

    // STAFF ATTENDANCE CRUD (Guard)
    fun recordStaffAttendance(staffName: String, role: String, action: String) {
        if (staffName.isBlank() || role.isBlank()) {
            _uiMessage.value = "Staff name and role are required"
            return
        }
        viewModelScope.launch {
            repository.insertStaffAttendance(StaffAttendance(
                staffName = staffName,
                role = role,
                action = action,
                timestamp = getCurrentDateTimeString()
            ))
            _uiMessage.value = "Staff $staffName marked $action successfully"
        }
    }
    
    fun deleteStaffAttendance(attendance: StaffAttendance) {
        viewModelScope.launch {
            repository.deleteStaffAttendance(attendance)
            _uiMessage.value = "Staff attendance record deleted"
        }
    }
}
