package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SocietyDao {

    // Users
    @Query("SELECT * FROM users ORDER BY fullName ASC")
    fun getAllUsers(): Flow<List<User>>

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): User?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User): Long

    @Update
    suspend fun updateUser(user: User)

    @Delete
    suspend fun deleteUser(user: User)

    // Flats
    @Query("SELECT * FROM flats ORDER BY flatNumber ASC")
    fun getAllFlats(): Flow<List<Flat>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFlat(flat: Flat): Long

    @Update
    suspend fun updateFlat(flat: Flat)

    @Delete
    suspend fun deleteFlat(flat: Flat)

    // Staff
    @Query("SELECT * FROM staff ORDER BY name ASC")
    fun getAllStaff(): Flow<List<Staff>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStaff(staff: Staff): Long

    @Update
    suspend fun updateStaff(staff: Staff)

    @Delete
    suspend fun deleteStaff(staff: Staff)

    // Parking Slots
    @Query("SELECT * FROM parking_slots ORDER BY slotNumber ASC")
    fun getAllParkingSlots(): Flow<List<ParkingSlot>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertParkingSlot(slot: ParkingSlot): Long

    @Update
    suspend fun updateParkingSlot(slot: ParkingSlot)

    @Delete
    suspend fun deleteParkingSlot(slot: ParkingSlot)

    // Payments
    @Query("SELECT * FROM payments ORDER BY paymentDate DESC")
    fun getAllPayments(): Flow<List<Payment>>

    @Query("SELECT * FROM payments WHERE flatNumber = :flatNumber ORDER BY paymentDate DESC")
    fun getPaymentsByFlat(flatNumber: String): Flow<List<Payment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: Payment): Long

    @Update
    suspend fun updatePayment(payment: Payment)

    @Delete
    suspend fun deletePayment(payment: Payment)

    // Complaints
    @Query("SELECT * FROM complaints ORDER BY dateSubmitted DESC")
    fun getAllComplaints(): Flow<List<Complaint>>

    @Query("SELECT * FROM complaints WHERE residentName = :residentName ORDER BY dateSubmitted DESC")
    fun getComplaintsByResident(residentName: String): Flow<List<Complaint>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComplaint(complaint: Complaint): Long

    @Update
    suspend fun updateComplaint(complaint: Complaint)

    @Delete
    suspend fun deleteComplaint(complaint: Complaint)

    // Notices
    @Query("SELECT * FROM notices ORDER BY datePosted DESC")
    fun getAllNotices(): Flow<List<Notice>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotice(notice: Notice): Long

    @Update
    suspend fun updateNotice(notice: Notice)

    @Delete
    suspend fun deleteNotice(notice: Notice)

    // Visitor Entries
    @Query("SELECT * FROM visitor_entries ORDER BY entryTime DESC")
    fun getAllVisitorEntries(): Flow<List<VisitorEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVisitorEntry(entry: VisitorEntry): Long

    @Update
    suspend fun updateVisitorEntry(entry: VisitorEntry)

    @Delete
    suspend fun deleteVisitorEntry(entry: VisitorEntry)

    // Staff Attendance
    @Query("SELECT * FROM staff_attendance ORDER BY timestamp DESC")
    fun getAllStaffAttendance(): Flow<List<StaffAttendance>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStaffAttendance(attendance: StaffAttendance): Long

    @Update
    suspend fun updateStaffAttendance(attendance: StaffAttendance)

    @Delete
    suspend fun deleteStaffAttendance(attendance: StaffAttendance)
}
