package com.gas.pam_ucp2.uicontroller.route

import com.gas.pam_ucp2.R
import com.gas.pam_ucp2.viewmodel.HEWAN_ID_ARG


object DestinasiDetail : DestinasiNavigasi {
    override val route = "detail_hewan"
    override val titleRes = R.string.title_detail
    const val hewanIdArg = HEWAN_ID_ARG
    val routeWithArgs = "$route/{$hewanIdArg}"
}