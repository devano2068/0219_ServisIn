package com.example.a0219_servisin.data.model

import com.google.gson.annotations.SerializedName

data class BookingRequest(
    val id_service: Long,
    val tanggal_servis: String,
    val jam_servis: String,
    val alamat_servis: String,
    val catatan: String?
)

data class BookingData(
    val id_booking: Long,
    val status_booking: String,
    val total_biaya: String?
)

data class BookingResponse(val message: String, val data: BookingData?)

data class UpdateBookingRequest(
    val tanggal_servis: String? = null,
    val jam_servis: String? = null,
    val alamat_servis: String? = null,
    val catatan: String? = null,
    val status_booking: String? = null
)

data class MessageResponse(val message: String?)

data class ServiceBrief(val id_service: Long?, val nama_layanan: String?, val harga: String?)

data class TechnicianBrief(val id_technician: Long?, val nama_teknisi: String?, val no_hp: String?)

data class TransactionBrief(
    val id_transaction: Long?,
    val kode_transaksi: String?,
    val metode_pembayaran: String?,
    val jumlah_bayar: String?,
    val status_pembayaran: String?,
    val bukti_lokal_path: String?
)

data class UserBrief(val id_user: Long?, val nama_lengkap: String?, val no_hp: String?)

data class BookingItem(
    val id_booking: Long,
    val tanggal_servis: String,
    val jam_servis: String,
    val alamat_servis: String,
    val catatan: String?,
    val total_biaya: String,
    val status_booking: String,
    @SerializedName("Service") val service: ServiceBrief?,
    @SerializedName("Technician") val technician: TechnicianBrief?,
    @SerializedName("Transaction") val transaction: TransactionBrief?,
    @SerializedName("User") val user: UserBrief?
)

data class BookingListResponse(val data: List<BookingItem>)

// ---- Admin ----
data class TechnicianItem(
    val id_technician: Long,
    val nama_teknisi: String,
    val spesialisasi: String?,
    val no_hp: String?,
    val status_ketersediaan: String
)

data class TechnicianListResponse(val data: List<TechnicianItem>)

data class VerifyRequest(val status: String)

data class AssignRequest(val id_technician: Long)

data class ScheduleRequest(val tanggal_servis: String?, val jam_servis: String?)

data class ServiceBody(
    val nama_layanan: String,
    val deskripsi: String?,
    val harga: Double,
    val estimasi_menit: Int?,
    val is_active: Boolean
)