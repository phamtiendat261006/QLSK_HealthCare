package com.example.qlsk

import android.app.Application
import com.example.qlsk.data.database.AppDatabase
import com.example.qlsk.data.model.Admin
import com.example.qlsk.data.model.Appointment
import com.example.qlsk.data.model.AppointmentStatus
import com.example.qlsk.data.model.Doctor
import com.example.qlsk.data.model.MedicalRecord
import com.example.qlsk.data.model.Patient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class QLSKApplication : Application() {

    val database: AppDatabase by lazy {
        AppDatabase.getInstance(this)
    }

    override fun onCreate() {
        super.onCreate()
        CoroutineScope(Dispatchers.IO).launch {
            val dao = database.adminDao()

            if (dao.getByUsername("admin") == null) {
                dao.insert(
                    Admin(
                        username = "admin",
                        password = "admin123",
                        fullName = "Phạm Tiến Đạt",
                        email = "52400108@student.tdtu.edu.vn",
                        avatarPath = "drawable://avatar_admin"
                    )
                )
            } else {
                // Cập nhật tên và avatar nếu vẫn còn dữ liệu cũ
                val existing = dao.getByUsername("admin")
                if (existing != null) {
                    val needUpdate = existing.fullName != "Phạm Tiến Đạt" ||
                                     existing.avatarPath != "drawable://avatar_admin"
                    if (needUpdate) {
                        dao.update(existing.copy(
                            fullName   = "Phạm Tiến Đạt",
                            avatarPath = "drawable://avatar_admin"
                        ))
                    }
                }
            }

            if (dao.getByUsername("demo") == null) {
                dao.insert(
                    Admin(
                        username = "demo",
                        password = "demo123",
                        fullName = "TDT PHKH",
                        email = "demo@tdtu.edu.vn",
                        avatarPath = "drawable://avatar_demo"
                    )
                )
            }

            // Seed bác sĩ mẫu
            val doctorDao = database.doctorDao()
            if (doctorDao.count() == 0) {
                listOf(
                    Doctor(
                        fullName = "BS. Nguyễn Thị Mai",
                        specialty = "Tim mạch",
                        gender = "Nữ",
                        dateOfBirth = "15/03/1980",
                        startDate = "01/08/2008",
                        phone = "0901234567",
                        email = "mai.nguyen@benhvien.vn",
                        experience = 16,
                        avatarPath = "drawable://doctor1"
                    ),
                    Doctor(
                        fullName = "BS. Trần Văn Khoa",
                        specialty = "Nội tổng quát",
                        gender = "Nam",
                        dateOfBirth = "22/07/1975",
                        startDate = "15/06/2003",
                        phone = "0912345678",
                        email = "khoa.tran@benhvien.vn",
                        experience = 21,
                        avatarPath = "drawable://doctor2"
                    ),
                    Doctor(
                        fullName = "BS. Lê Thị Hương",
                        specialty = "Nhi khoa",
                        gender = "Nữ",
                        dateOfBirth = "08/11/1985",
                        startDate = "20/09/2012",
                        phone = "0987654321",
                        email = "huong.le@benhvien.vn",
                        experience = 12,
                        avatarPath = "drawable://doctor3"
                    )
                ).forEach { doctorDao.insert(it) }
            }

            // Fix avatar: đảm bảo Tuấn (Nam) dùng ảnh nam, Lan Anh (Nữ) dùng ảnh nữ
            val patientDao = database.patientDao()
            patientDao.getAllOnce().forEach { p ->
                when {
                    p.fullName.contains("Tuấn") ->
                        patientDao.update(p.copy(avatarPath = "drawable://patient2"))
                    p.fullName.contains("Lan Anh") ->
                        patientDao.update(p.copy(avatarPath = "drawable://patient1"))
                }
            }

            // Seed bệnh nhân mẫu
            if (patientDao.count() == 0) {
                val idTuan = patientDao.insert(
                    Patient(
                        fullName = "Phạm Minh Tuấn",
                        dateOfBirth = "10/05/1990",
                        gender = "Nam",
                        phone = "0933111222",
                        address = "123 Nguyễn Trãi, Q.5, TP.HCM",
                        email = "tuan.pham@gmail.com",
                        avatarPath = "drawable://patient2"
                    )
                )
                val idLanAnh = patientDao.insert(
                    Patient(
                        fullName = "Võ Thị Lan Anh",
                        dateOfBirth = "27/09/1995",
                        gender = "Nữ",
                        phone = "0944222333",
                        address = "45 Lê Lợi, Q.1, TP.HCM",
                        email = "lananh.vo@gmail.com",
                        avatarPath = "drawable://patient1"
                    )
                )

                // Lấy ID bác sĩ vừa seed để gắn vào hồ sơ
                val doctors = database.doctorDao().getAllDoctorsDirect()
                val drMai   = doctors.firstOrNull { it.fullName.contains("Mai") }
                val drKhoa  = doctors.firstOrNull { it.fullName.contains("Khoa") }
                val drHuong = doctors.firstOrNull { it.fullName.contains("Hương") }

                val medicalRecordDao = database.medicalRecordDao()

                // Hồ sơ của Phạm Minh Tuấn
                medicalRecordDao.insert(
                    MedicalRecord(
                        patientId   = idTuan,
                        doctorId    = drKhoa?.id,
                        visitDate   = "05/06/2025",
                        symptoms    = "Đau ngực, khó thở nhẹ, mệt mỏi",
                        diagnosis   = "Viêm phế quản cấp",
                        prescription = "Amoxicillin 500mg x 2 lần/ngày, Bromhexine 8mg x 3 lần/ngày",
                        note        = "Nghỉ ngơi, uống nhiều nước, tái khám sau 7 ngày"
                    )
                )
                medicalRecordDao.insert(
                    MedicalRecord(
                        patientId   = idTuan,
                        doctorId    = drMai?.id,
                        visitDate   = "20/03/2025",
                        symptoms    = "Hồi hộp, tim đập nhanh",
                        diagnosis   = "Rối loạn nhịp tim nhẹ",
                        prescription = "Metoprolol 25mg x 1 lần/ngày",
                        note        = "Hạn chế cà phê, thuốc lá. Đo điện tâm đồ định kỳ"
                    )
                )

                // Hồ sơ của Võ Thị Lan Anh
                medicalRecordDao.insert(
                    MedicalRecord(
                        patientId   = idLanAnh,
                        doctorId    = drHuong?.id,
                        visitDate   = "10/06/2025",
                        symptoms    = "Sốt 38.5°C, ho khan, đau họng",
                        diagnosis   = "Viêm họng do virus",
                        prescription = "Paracetamol 500mg khi sốt, Strepsils ngậm 4 viên/ngày",
                        note        = "Súc miệng nước muối, nghỉ ngơi đầy đủ"
                    )
                )
                medicalRecordDao.insert(
                    MedicalRecord(
                        patientId   = idLanAnh,
                        doctorId    = drKhoa?.id,
                        visitDate   = "14/01/2025",
                        symptoms    = "Đau bụng vùng thượng vị, buồn nôn sau ăn",
                        diagnosis   = "Viêm dạ dày cấp",
                        prescription = "Omeprazole 20mg x 2 lần/ngày, Domperidone 10mg trước ăn",
                        note        = "Ăn đúng giờ, tránh đồ cay nóng và rượu bia"
                    )
                )

                // Seed lịch hẹn mẫu
                val appointmentDao = database.appointmentDao()
                listOf(
                    Appointment(
                        patientId       = idTuan,
                        doctorId        = drKhoa!!.id,
                        appointmentDate = "18/06/2025",
                        appointmentTime = "08:30",
                        room            = "Phòng 101",
                        note            = "Tái khám viêm phế quản",
                        status          = AppointmentStatus.WAITING
                    ),
                    Appointment(
                        patientId       = idTuan,
                        doctorId        = drMai!!.id,
                        appointmentDate = "25/06/2025",
                        appointmentTime = "10:00",
                        room            = "Phòng 203",
                        note            = "Kiểm tra tim định kỳ",
                        status          = AppointmentStatus.WAITING
                    ),
                    Appointment(
                        patientId       = idLanAnh,
                        doctorId        = drHuong!!.id,
                        appointmentDate = "19/06/2025",
                        appointmentTime = "09:00",
                        room            = "Phòng 305",
                        note            = "Tái khám viêm họng",
                        status          = AppointmentStatus.WAITING
                    ),
                    Appointment(
                        patientId       = idLanAnh,
                        doctorId        = drKhoa.id,
                        appointmentDate = "20/06/2025",
                        appointmentTime = "14:00",
                        room            = "Phòng 101",
                        note            = "Kiểm tra dạ dày sau điều trị",
                        status          = AppointmentStatus.DONE
                    )
                ).forEach { appointmentDao.insert(it) }
            }
        }
    }
}
