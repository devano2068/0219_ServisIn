package com.example.a0219_servisin.data.model
data class ServiceItem(
    val id_service: Long,
    val nama_layanan: String,
    val deskripsi: String?,
    val harga: String,
    val estimasi_menit: Int?,
    val is_active: Boolean?
)

data class ServiceListResponse(val data: List<ServiceItem>)