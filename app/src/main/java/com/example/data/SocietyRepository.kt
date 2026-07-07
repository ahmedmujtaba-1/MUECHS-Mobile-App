package com.example.data

import kotlinx.coroutines.flow.Flow

class SocietyRepository(private val societyDao: SocietyDao) {

    // Users
    val allUsers: Flow<List<User>> = societyDao.getAllUsers()
    
    suspend fun getUserByUsername(username: String): User? {
        return societyDao.getUserByUsername(username)
    }

    suspend fun insertUser(user: User): Long {
        return societyDao.insertUser(user)
    }

    suspend fun updateUser(user: User) {
        societyDao.updateUser(user)
    }

    suspend fun deleteUser(user: User) {
        societyDao.deleteUser(user)
    }

    // Flats
    val allFlats: Flow<List<Flat>> = societyDao.getAllFlats()

    suspend fun insertFlat(flat: Flat): Long {
        return societyDao.insertFlat(flat)
    }

    suspend fun updateFlat(flat: Flat) {
        societyDao.updateFlat(flat)
    }

    suspend fun deleteFlat(flat: Flat) {
        societyDao.deleteFlat(flat)
    }

    // Staff
    val allStaff: Flow<List<Staff>> = societyDao.getAllStaff()

    suspend fun insertStaff(staff: Staff): Long {
        return societyDao.insertStaff(staff)
    }

    suspend fun updateStaff(staff: Staff) {
        societyDao.updateStaff(staff)
    }

    suspend fun deleteStaff(staff: Staff) {
        societyDao.deleteStaff(staff)
    }

    // Parking Slots
    val allParkingSlots: Flow<List<ParkingSlot>> = societyDao.getAllParkingSlots()

    suspend fun insertParkingSlot(slot: ParkingSlot): Long {
        return societyDao.insertParkingSlot(slot)
    }

    suspend fun updateParkingSlot(slot: ParkingSlot) {
        societyDao.updateParkingSlot(slot)
    }

    suspend fun deleteParkingSlot(slot: ParkingSlot) {
        societyDao.deleteParkingSlot(slot)
    }

    // Payments
    val allPayments: Flow<List<Payment>> = societyDao.getAllPayments()

    fun getPaymentsByFlat(flatNumber: String): Flow<List<Payment>> {
        return societyDao.getPaymentsByFlat(flatNumber)
    }

    suspend fun insertPayment(payment: Payment): Long {
        return societyDao.insertPayment(payment)
    }

    suspend fun updatePayment(payment: Payment) {
        societyDao.updatePayment(payment)
    }

    suspend fun deletePayment(payment: Payment) {
        societyDao.deletePayment(payment)
    }

    // Complaints
    val allComplaints: Flow<List<Complaint>> = societyDao.getAllComplaints()

    fun getComplaintsByResident(residentName: String): Flow<List<Complaint>> {
        return societyDao.getComplaintsByResident(residentName)
    }

    suspend fun insertComplaint(complaint: Complaint): Long {
        return societyDao.insertComplaint(complaint)
    }

    suspend fun updateComplaint(complaint: Complaint) {
        societyDao.updateComplaint(complaint)
    }

    suspend fun deleteComplaint(complaint: Complaint) {
        societyDao.deleteComplaint(complaint)
    }

    // Notices
    val allNotices: Flow<List<Notice>> = societyDao.getAllNotices()

    suspend fun insertNotice(notice: Notice): Long {
        return societyDao.insertNotice(notice)
    }

    suspend fun updateNotice(notice: Notice) {
        societyDao.updateNotice(notice)
    }

    suspend fun deleteNotice(notice: Notice) {
        societyDao.deleteNotice(notice)
    }

    // Visitor Entries
    val allVisitorEntries: Flow<List<VisitorEntry>> = societyDao.getAllVisitorEntries()

    suspend fun insertVisitorEntry(entry: VisitorEntry): Long {
        return societyDao.insertVisitorEntry(entry)
    }

    suspend fun updateVisitorEntry(entry: VisitorEntry) {
        societyDao.updateVisitorEntry(entry)
    }

    suspend fun deleteVisitorEntry(entry: VisitorEntry) {
        societyDao.deleteVisitorEntry(entry)
    }

    // Staff Attendance
    val allStaffAttendance: Flow<List<StaffAttendance>> = societyDao.getAllStaffAttendance()

    suspend fun insertStaffAttendance(attendance: StaffAttendance): Long {
        return societyDao.insertStaffAttendance(attendance)
    }

    suspend fun updateStaffAttendance(attendance: StaffAttendance) {
        societyDao.updateStaffAttendance(attendance)
    }

    suspend fun deleteStaffAttendance(attendance: StaffAttendance) {
        societyDao.deleteStaffAttendance(attendance)
    }

    // Seed Initial Data
    suspend fun prepopulateIfNeeded() {
        val existing = societyDao.getUserByUsername("manager")
        if (existing == null) {
            // Create initial users
            societyDao.insertUser(User(username = "manager", password = "admin", fullName = "Society Manager", role = "Manager", phone = "555-1234"))
            societyDao.insertUser(User(username = "resident", password = "resident", fullName = "John Doe", role = "Resident", flatNumber = "A-101", phone = "555-5678"))
            societyDao.insertUser(User(username = "guard", password = "guard", fullName = "Officer Alex", role = "Guard", phone = "555-9876"))

            // Create sample flats
            societyDao.insertFlat(Flat(flatNumber = "A-101", block = "Block A", status = "Occupied", ownerName = "John Doe"))
            societyDao.insertFlat(Flat(flatNumber = "A-102", block = "Block A", status = "Vacant", ownerName = "N/A"))
            societyDao.insertFlat(Flat(flatNumber = "B-201", block = "Block B", status = "Occupied", ownerName = "Jane Smith"))

            // Create sample parking slots
            societyDao.insertParkingSlot(ParkingSlot(slotNumber = "P-101", assignedToFlat = "A-101", status = "Occupied"))
            societyDao.insertParkingSlot(ParkingSlot(slotNumber = "P-102", assignedToFlat = null, status = "Available"))

            // Create sample staff
            societyDao.insertStaff(Staff(name = "David Cleaner", role = "Housekeeping", phone = "555-2233", salary = 1200.0, workingHours = "08:00 - 16:00"))
            societyDao.insertStaff(Staff(name = "Mark Spark", role = "Electrician", phone = "555-4455", salary = 1500.0, workingHours = "09:00 - 17:00"))

            // Create sample notices
            societyDao.insertNotice(Notice(title = "Annual General Meeting", content = "The Annual General Meeting of the society will be held this Sunday at 10:00 AM in the clubhouse. Attendance is mandatory.", datePosted = "2026-07-01", postedBy = "Society Manager"))
            societyDao.insertNotice(Notice(title = "Water Tank Maintenance", content = "Scheduled cleaning of the Block A water tanks will happen tomorrow from 1:00 PM to 4:00 PM. Please store water in advance.", datePosted = "2026-07-05", postedBy = "Society Manager"))

            // Create sample payments
            societyDao.insertPayment(Payment(tenantName = "John Doe", flatNumber = "A-101", amount = 150.0, paymentDate = "2026-07-01", type = "Monthly Dues", status = "Paid", invoiceNumber = "INV-001"))
            societyDao.insertPayment(Payment(tenantName = "John Doe", flatNumber = "A-101", amount = 45.0, paymentDate = "2026-07-02", type = "Security Charges", status = "Pending", invoiceNumber = "INV-002"))

            // Create sample complaints
            societyDao.insertComplaint(Complaint(residentName = "John Doe", title = "Leaking Pipe in Kitchen", description = "The pipe under my kitchen sink has started dripping water continuously.", dateSubmitted = "2026-07-04", status = "Pending"))

            // Create sample visitor entry
            societyDao.insertVisitorEntry(VisitorEntry(visitorName = "Bob Delivery", phone = "555-8899", flatNumber = "A-101", vehicleNumber = "NY-1234", entryTime = "2026-07-06 14:30", exitTime = "2026-07-06 14:45", purpose = "Amazon Delivery"))
            
            // Create sample staff attendance
            societyDao.insertStaffAttendance(StaffAttendance(staffName = "David Cleaner", role = "Housekeeping", action = "In", timestamp = "2026-07-06 08:05"))
            societyDao.insertStaffAttendance(StaffAttendance(staffName = "David Cleaner", role = "Housekeeping", action = "Out", timestamp = "2026-07-06 16:10"))
        }
    }
}
