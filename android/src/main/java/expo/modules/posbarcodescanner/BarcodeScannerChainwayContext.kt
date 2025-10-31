package expo.modules.posbarcodescanner

import androidx.appcompat.app.AppCompatActivity
import com.rscja.barcode.BarcodeDecoder
import com.rscja.barcode.BarcodeFactory
import com.rscja.deviceapi.entity.BarcodeEntity

class BarcodeScannerChainwayContext(
    private val activity: AppCompatActivity,
    private val callback: (String) -> Unit
) {
    private var barcodeDecoder: BarcodeDecoder? = null

    @Volatile
    private var scanning = false

    init {
        barcodeDecoder = BarcodeFactory.getInstance().barcodeDecoder
    }

    fun open() {
        barcodeDecoder?.open(activity)
        barcodeDecoder?.setDecodeCallback(object : BarcodeDecoder.DecodeCallback {
            override fun onDecodeComplete(barcodeEntity: BarcodeEntity?) {
                if (barcodeEntity?.resultCode == BarcodeDecoder.DECODE_SUCCESS) {
                    barcodeEntity.barcodeData?.let { barcode ->
                        callback(barcode)
                    }
                }
                synchronized(this@BarcodeScannerChainwayContext) {
                    scanning = false
                }
            }
        })
    }

    fun close() {
        barcodeDecoder?.close()
    }

    fun scan(): Boolean {
        val alreadyScanning = synchronized(this) {
            if (scanning) {
                true
            } else {
                false
            }
        }

        if (alreadyScanning) {
            barcodeDecoder?.stopScan()
            synchronized(this) {
                scanning = false
            }
        } else {
            barcodeDecoder?.startScan()
            synchronized(this) {
                scanning = true
            }
        }
        return true
    }
}
