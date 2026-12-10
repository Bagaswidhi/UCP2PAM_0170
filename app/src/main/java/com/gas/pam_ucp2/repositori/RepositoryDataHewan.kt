package com.gas.pam_ucp2.repositori

import com.gas.pam_ucp2.apiservice.ServiceApiTernak
import com.gas.pam_ucp2.modeldata.DataHewan
import com.gas.pam_ucp2.modeldata.RequestHewan
import org.json.JSONObject

interface RepositoryDataHewan {
    suspend fun getSemuaHewan(search: String? = null): List<DataHewan>
    suspend fun getSatuHewan(id: Int): DataHewan
    suspend fun tambahHewan(request: RequestHewan)
    suspend fun updateHewan(id: Int, request: RequestHewan)
    suspend fun hapusHewan(id: Int)
}
