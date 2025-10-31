package expo.modules.posbarcodescanner

import android.app.Activity
import android.content.Context
import android.device.ScanManager
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import expo.modules.kotlin.modules.Module
import expo.modules.kotlin.modules.ModuleDefinition

class ReactNativePosBarcodeScannerModule : Module() {
   private var receiverManager: BarcodeReceiverManager? = null
    private var scanManager: ScanManager? = null
    private var chainwayContext: BarcodeScannerChainwayContext? = null

    override fun definition() = ModuleDefinition {
        Name("DiBarcodeScanner")

        // Event sent to React Native when barcode is scanned
        Events("onBarcodeScanned")

        // Async function to start scan
        AsyncFunction("startScan") {
            performScan()
        }

        // Lifecycle: Initialize when module is created
        OnCreate {
            initializeScanner()
        }

        // Lifecycle: Cleanup when module is destroyed
        OnDestroy {
            cleanup()
        }

        // Activity lifecycle hooks
        OnActivityEntersForeground {
            onResume()
        }

        OnActivityEntersBackground {
            onPause()
        }
    }

    private fun initializeScanner() {
        val context = appContext.reactContext ?: run {
            Log.w(TAG, "ReactContext is null, cannot initialize scanner")
            return
        }

        when {
            BarcodeScannerSupport.deviceSupportsScanManager() -> {
                initializeScanManager(context)
            }
            BarcodeScannerSupport.deviceSupportsScanIntent() -> {
                initializeScanIntent(context)
            }
            BarcodeScannerSupport.deviceIsChainway() -> {
                initializeChainway()
            }
        }
    }

    private fun initializeScanManager(context: Context) {
        try {
            scanManager = ScanManager()
            scanManager?.openScanner()
            scanManager?.switchOutputMode(0)

            receiverManager = BarcodeReceiverManager(
                context = context,
                onBarcodeReceived = { barcode ->
                    sendEvent("onBarcodeScanned", mapOf("barCode" to barcode))
                }
            )
            receiverManager?.registerScanManagerReceiver(scanManager)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize ScanManager", e)
            scanManager = null
        }
    }

    private fun initializeScanIntent(context: Context) {
        val activity = appContext.currentActivity ?: run {
            Log.w(TAG, "Current activity is null, cannot initialize intent scanner")
            return
        }

        receiverManager = BarcodeReceiverManager(
            context = context,
            onBarcodeReceived = { barcode ->
                sendEvent("onBarcodeScanned", mapOf("barCode" to barcode))
            }
        )
        receiverManager?.registerIntentReceiver(activity)
    }

    private fun initializeChainway() {
        val activity = appContext.currentActivity as? AppCompatActivity ?: run {
            Log.w(TAG, "Current activity is not AppCompatActivity, cannot initialize Chainway")
            return
        }

        chainwayContext = BarcodeScannerChainwayContext(activity) { barcode ->
            sendEvent("onBarcodeScanned", mapOf("barCode" to barcode))
        }
        chainwayContext?.open()
    }

    private fun performScan(): Boolean {
        return when {
            BarcodeScannerSupport.deviceSupportsScanManager() -> {
                scanManager?.startDecode() ?: false
            }
            BarcodeScannerSupport.deviceSupportsScanIntent() -> {
                appContext.currentActivity?.let { activity ->
                    BarcodeScannerSupport.startScan(activity)
                } ?: false
            }
            BarcodeScannerSupport.deviceIsChainway() -> {
                chainwayContext?.scan() ?: false
            }
            else -> false
        }
    }

    private fun onResume() {
        // Receivers are already registered in OnCreate
        // Just ensure scanManager is ready if needed
    }

    private fun onPause() {
        // Stop any active scan
        scanManager?.stopDecode()
    }

    private fun cleanup() {
        Log.d(TAG, "Cleaning up barcode scanner resources")

        receiverManager?.unregisterReceivers()
        scanManager?.closeScanner()
        chainwayContext?.close()

        receiverManager = null
        scanManager = null
        chainwayContext = null
    }

    companion object {
        private const val TAG = "DiBarcodeScannerModule"
    }
}
