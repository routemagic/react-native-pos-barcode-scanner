package expo.modules.posbarcodescanner

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.device.ScanManager
import android.device.scanner.configuration.PropertyID
import android.util.Log
import androidx.core.content.ContextCompat

class BarcodeReceiverManager(
    private val context: Context,
    private val onBarcodeReceived: (String) -> Unit
) {
    private var scanReceiver: BroadcastReceiver? = null
    private var intentReceiver: BroadcastReceiver? = null

    @Volatile
    private var scanning = false

    fun registerScanManagerReceiver(scanManager: ScanManager?) {
        val filter = IntentFilter()
        val propertyIds = intArrayOf(
            PropertyID.WEDGE_INTENT_ACTION_NAME,
            PropertyID.WEDGE_INTENT_DATA_STRING_TAG
        )

        scanManager?.getParameterString(propertyIds)?.let { values ->
            if (!values[0].isNullOrEmpty()) {
                filter.addAction(values[0])
            } else {
                filter.addAction(ScanManager.ACTION_DECODE)
            }
        } ?: filter.addAction(ScanManager.ACTION_DECODE)

        scanReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                val barcodeLen = intent.getIntExtra(ScanManager.BARCODE_LENGTH_TAG, 0)
                if (barcodeLen > 0) {
                    var shouldProcess = false
                    synchronized(this@BarcodeReceiverManager) {
                        if (!scanning) {
                            scanning = true
                            shouldProcess = true
                        }
                    }

                    if (shouldProcess) {
                        val barcode = intent.getStringExtra(ScanManager.BARCODE_STRING_TAG)
                            ?: intent.getByteArrayExtra(ScanManager.DECODE_DATA_TAG)?.let {
                                String(it, 0, barcodeLen)
                            }

                        barcode?.let { onBarcodeReceived(it) }

                        synchronized(this@BarcodeReceiverManager) {
                            scanning = false
                        }
                    }
                }
            }
        }

        try {
            ContextCompat.registerReceiver(context, scanReceiver, filter, ContextCompat.RECEIVER_EXPORTED)
            Log.d(TAG, "ScanManager receiver registered")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to register ScanManager receiver", e)
        }
    }

    fun registerIntentReceiver(activity: Activity) {
        val actions = BarcodeScannerSupport.getScanIntentActions()
        val dataAction = BarcodeScannerSupport.getScanDataAction()
        val dataExtra = BarcodeScannerSupport.getScanDataExtra()
        val category = BarcodeScannerSupport.getScanIntentCategory()

        if (actions.isEmpty() || dataAction.isEmpty() || dataExtra.isEmpty()) {
            Log.w(TAG, "Intent scanner configuration incomplete")
            return
        }

        val filter = IntentFilter().apply {
            category?.let { addCategory(it) }
            actions.forEach { addAction(it) }
        }

        intentReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                if (intent.action == dataAction) {
                    var shouldProcess = false
                    synchronized(this@BarcodeReceiverManager) {
                        if (!scanning) {
                            scanning = true
                            shouldProcess = true
                        }
                    }

                    if (shouldProcess) {
                        intent.getStringExtra(dataExtra)?.let { barcode ->
                            onBarcodeReceived(barcode)
                        }

                        synchronized(this@BarcodeReceiverManager) {
                            scanning = false
                        }
                    }
                }
            }
        }

        try {
            context.registerReceiver(intentReceiver, filter)
            Log.d(TAG, "Intent receiver registered")

            // Configure scanner settings
            BarcodeScannerSupport.getScanIntentSettings(activity).forEach { setting ->
                val intent = setting.toIntent()
                context.sendBroadcast(intent)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to register intent receiver", e)
        }
    }

    fun unregisterReceivers() {
        try {
            scanReceiver?.let {
                context.unregisterReceiver(it)
                Log.d(TAG, "ScanManager receiver unregistered")
            }
            intentReceiver?.let {
                context.unregisterReceiver(it)
                Log.d(TAG, "Intent receiver unregistered")
            }
        } catch (e: IllegalArgumentException) {
            // Receiver not registered, ignore
            Log.d(TAG, "Receiver was not registered: ${e.message}")
        } catch (e: Exception) {
            Log.w(TAG, "Error unregistering receivers", e)
        }
    }

    companion object {
        private const val TAG = "BarcodeReceiverManager"
    }
}
