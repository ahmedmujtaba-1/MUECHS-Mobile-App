package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val password: String,
    val fullName: String,
    val role: String, // "Manager", "Resident", "Guard"
    val flatNumber: String? = null,
    val phone: String = ""
)

@Entity(tableName = "flats")
data class Flat(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val flatNumber: String,
    val block: String,
    val status: String, // "Occupied", "Vacant"
    val ownerName: String
)

@Entity(tableName = "staff")
data class Staff(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val role: String,
    val phone: String,
    val salary: Double,
    val workingHours: String
)

@Entity(tableName = "parking_slots")
data class ParkingSlot(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val slotNumber: String,
    val assignedToFlat: String? = null,
    val status: String // "Occupied", "Available"
)

@Entity(tableName = "payments")
data class Payment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val tenantName: String,
    val flatNumber: String,
    val amount: Double,
    val paymentDate: String, // YYYY-MM-DD
    val type: String, // "Monthly Dues", "Security Charges", "Other"
    val status: String, // "Paid", "Pending"
    val invoiceNumber: String
)

@Entity(tableName = "complaints")
data class Complaint(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val residentName: String,
    val title: String,
    val description: String,
    val dateSubmitted: String, // YYYY-MM-DD
    val status: String // "Pending", "In Progress", "Resolved"
)

@Entity(tableName = "notices")
data class Notice(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val datePosted: String, // YYYY-MM-DD
    val postedBy: String
)

@Entity(tableName = "visitor_entries")
data class VisitorEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val visitorName: String,
    val phone: String,
    val flatNumber: String,
    val vehicleNumber: String,
    val entryTime: String, // YYYY-MM-DD HH:MM
    val exitTime: String? = null, // YYYY-MM-DD HH:MM
    val purpose: String
)

@Entity(tableName = "staff_attendance")
data class StaffAttendance(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val staffName: String,
    val role: String,
    val action: String, // "In", "Out"
    val timestamp: String // YYYY-MM-DD HH:MM
)
