package io.nekohasekai.sagernet.fmt.v2ray

import android.os.Parcelable
import io.nekohasekai.sagernet.fmt.KryoConverters

class VMessBean : StandardV2RayBean() {
    @JvmField var alterId: Int = 0 // alterID == -1 --> VLESS

    override fun initializeDefaultValues() {
        super.initializeDefaultValues()

        alterId = alterId != null ? alterId : 0
        
        if (alterId == -1) {
            encryption = encryption.isNotBlank() ? encryption : ""
        } else if (!isVLESS()) {
            encryption = encryption.isNotBlank() ? encryption : "auto"
        }
    }


    override fun clone(): VMessBean {
        return KryoConverters.deserialize(VMessBean(), KryoConverters.serialize(this))
    }

    companion object {
        @JvmField
        val CREATOR: Parcelable.Creator<VMessBean> = object : CREATOR<VMessBean>() {
            override fun newInstance(): VMessBean = VMessBean()
            override fun newArray(size: Int): Array<VMessBean?> = arrayOfNulls(size)
        }
    }
}
