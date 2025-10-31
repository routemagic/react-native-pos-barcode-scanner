package expo.modules.posbarcodescanner

import android.app.Activity
import android.content.Intent
import android.os.Build
import android.os.Bundle

object BarcodeScannerSupport {
    // Unitech Scanner Service constants
    private const val UNI_INIT_ACTION = "unitech.scanservice.init"
    private const val UNI_INIT_EXTRA = "enable"
    private const val UNI_SCAN2KEY_SETTING_ACTION = "unitech.scanservice.scan2key_setting"
    private const val UNI_SCAN2KEY_SETTING_EXTRA = "scan2key"
    private const val UNI_PREAMBLE_SETTING_ACTION = "unitech.scanservice.preamble"
    private const val UNI_PREAMBLE_SETTING_EXTRA = "preamble"
    private const val UNI_POSTAMBLE_SETTING_ACTION = "unitech.scanservice.postamble"
    private const val UNI_POSTAMBLE_SETTING_EXTRA = "postamble"
    private const val UNI_TERMINATOR_SETTING_ACTION = "unitech.scanservice.terminator"
    private const val UNI_TERMINATOR_SETTING_EXTRA = "terminator"
    private const val UNI_KEEPSCAN_SETTING_ACTION = "unitech.scanservice.keepscan"
    private const val UNI_KEEPSCAN_SETTING_EXTRA = "keepscan"
    private const val UNI_RECEIVE_DATA_ACTION = "unitech.scanservice.data"
    private const val UNI_RECEIVE_DATA_EXTRA = "text"
    private const val UNI_SOFTWARE_SCANKEY_ACTION = "unitech.scanservice.software_scankey"
    private const val UNI_SOFTWARE_SCANKEY_EXTRA = "scan"

    // DataWedge constants (Zebra)
    private const val DW_PACKAGE = "com.symbol.datawedge"
    private const val DW_SET_CONFIG_ACTION = "com.symbol.datawedge.api.ACTION"
    private const val DW_SET_CONFIG_EXTRA = "com.symbol.datawedge.api.SET_CONFIG"
    private const val DW_SET_PROFILE_NAME_EXTRA = "PROFILE_NAME"
    private const val DW_SET_PROFILE_ENABLED_EXTRA = "PROFILE_ENABLED"
    private const val DW_SET_CONFIG_MODE_EXTRA = "CONFIG_MODE"
    private const val DW_SET_PACKAGE_NAME_EXTRA = "PACKAGE_NAME"
    private const val DW_SET_ACTIVITY_LIST_EXTRA = "ACTIVITY_LIST"
    private const val DW_SET_APP_LIST_EXTRA = "APP_LIST"
    private const val DW_SET_PLUGIN_NAME_EXTRA = "PLUGIN_NAME"
    private const val DW_SET_RESET_CONFIG_EXTRA = "RESET_CONFIG"
    private const val DW_SET_PARAM_LIST_EXTRA = "PARAM_LIST"
    private const val DW_SET_PLUGIN_CONFIG_EXTRA = "PLUGIN_CONFIG"
    private const val DW_SET_INTENT_ENABLED_EXTRA = "intent_output_enabled"
    private const val DW_SET_INTENT_ACTION_EXTRA = "intent_action"
    private const val DW_SET_INTENT_CATEGORY_EXTRA = "intent_category"
    private const val DW_SET_INTENT_DELIVERY_EXTRA = "intent_delivery"
    private const val DW_SET_KEYSTROKE_ENABLED_EXTRA = "keystroke_output_enabled"
    private const val DW_SOFT_SCAN_TRIGGER_EXTRA = "com.symbol.datawedge.api.SOFT_SCAN_TRIGGER"
    private const val DW_PROFILE_NAME = "ReactNativePosBarcodeScanner"
    private const val DW_CREATE_IF_NOT_EXIST = "CREATE_IF_NOT_EXIST"
    private const val DW_INTENT = "INTENT"
    private const val DW_KEYSTROKE = "KEYSTROKE"
    private const val DW_VIA_BROADCAST_INTENT = "2"
    private const val DW_TOGGLE_SCANNING = "TOGGLE_SCANNING"
    private const val DW_RECEIVE_DATA_ACTION = "com.mposmobileapp.scan.data.ACTION"
    private const val DW_RECEIVE_DATA_EXTRA = "com.symbol.datawedge.data_string"

    fun deviceSupportsScanManager(): Boolean {
        val manufacturer = Build.MANUFACTURER ?: return false
        val model = Build.MODEL ?: return false

        return manufacturer.equals("Unitech", ignoreCase = true) &&
                model.length >= 2 &&
                model.substring(0, 2).equals("EA", ignoreCase = true) &&
                !(model.length >= 5 && (
                        model.substring(0, 5).equals("EA520", ignoreCase = true) ||
                        model.substring(0, 5).equals("EA630", ignoreCase = true) ||
                        model.substring(0, 5).equals("EA660", ignoreCase = true)
                        ))
    }

    fun deviceSupportsScanIntent(): Boolean {
        val manufacturer = Build.MANUFACTURER ?: return false
        val model = Build.MODEL ?: return false

        return (
                // k-touch TB series
                (manufacturer.equals("k-touch", ignoreCase = true) &&
                        model.length >= 2 &&
                        model.substring(0, 2).equals("TB", ignoreCase = true)) ||

                        // Zebra TC5/TC7 series
                        (manufacturer.length >= 5 &&
                                manufacturer.substring(0, 5).equals("Zebra", ignoreCase = true) &&
                                model.length >= 3 &&
                                (model.substring(0, 3).equals("TC5", ignoreCase = true) ||
                                        model.substring(0, 3).equals("TC7", ignoreCase = true))) ||

                        // Unitech PA/HT/EA520/EA630/EA660 series
                        (manufacturer.length >= 7 &&
                                manufacturer.substring(0, 7).equals("Unitech", ignoreCase = true) &&
                                model.length >= 2 &&
                                (model.substring(0, 2).equals("PA", ignoreCase = true) ||
                                        model.substring(0, 2).equals("HT", ignoreCase = true) ||
                                        (model.length >= 5 &&
                                                (model.substring(0, 5).equals("EA520", ignoreCase = true) ||
                                                        model.substring(0, 5).equals("EA630", ignoreCase = true) ||
                                                        model.substring(0, 5).equals("EA660", ignoreCase = true)))))
                )
    }

    fun deviceIsChainway(): Boolean {
        val manufacturer = Build.MANUFACTURER ?: return false
        val model = Build.MODEL ?: return false

        return manufacturer.equals("CHAINWAY", ignoreCase = true) &&
                model.equals("C66", ignoreCase = true)
    }

    fun getScanIntentSettings(activity: Activity): Array<BarcodeScannerSetting> {
        val manufacturer = Build.MANUFACTURER ?: return emptyArray()

        return if (manufacturer.length >= 5 && manufacturer.substring(0, 5).equals("Zebra", ignoreCase = true)) {
            createZebraDataWedgeSettings(activity)
        } else {
            createUnitechSettings()
        }
    }

    private fun createZebraDataWedgeSettings(activity: Activity): Array<BarcodeScannerSetting> {
        // Associate the new profile with this app
        val appListSettings = arrayOf<BarcodeScannerSetting>(
            BarcodeScannerStringSetting(null, DW_SET_PACKAGE_NAME_EXTRA, activity.packageName),
            BarcodeScannerStringArraySetting(null, DW_SET_ACTIVITY_LIST_EXTRA, arrayOf(activity.componentName.className))
        )
        val setAppList = BarcodeScannerSettingContainer(null, DW_SET_APP_LIST_EXTRA, appListSettings)
        val setAppListArray = BarcodeScannerSettingContainerArray(null, DW_SET_APP_LIST_EXTRA, arrayOf(setAppList))

        // Intent Plugin: enable intent output
        val intentParamsSettings = arrayOf<BarcodeScannerSetting>(
            BarcodeScannerStringSetting(null, DW_SET_INTENT_ENABLED_EXTRA, "true"),
            BarcodeScannerStringSetting(null, DW_SET_INTENT_ACTION_EXTRA, DW_RECEIVE_DATA_ACTION),
            BarcodeScannerStringSetting(null, DW_SET_INTENT_CATEGORY_EXTRA, Intent.CATEGORY_DEFAULT),
            BarcodeScannerStringSetting(null, DW_SET_INTENT_DELIVERY_EXTRA, DW_VIA_BROADCAST_INTENT)
        )
        val setIntentParams = BarcodeScannerSettingContainer(null, DW_SET_PARAM_LIST_EXTRA, intentParamsSettings)
        val intentPluginSettings = arrayOf<BarcodeScannerSetting>(
            BarcodeScannerStringSetting(null, DW_SET_PLUGIN_NAME_EXTRA, DW_INTENT),
            BarcodeScannerStringSetting(null, DW_SET_RESET_CONFIG_EXTRA, "true"),
            setIntentParams
        )
        val setIntentPlugin = BarcodeScannerSettingContainer(null, DW_SET_PLUGIN_CONFIG_EXTRA, intentPluginSettings)

        // Keystroke plugin: disable keystroke output
        val keystrokeParamsSettings = arrayOf<BarcodeScannerSetting>(
            BarcodeScannerStringSetting(null, DW_SET_KEYSTROKE_ENABLED_EXTRA, "false")
        )
        val setKeystrokeParams = BarcodeScannerSettingContainer(null, DW_SET_PARAM_LIST_EXTRA, keystrokeParamsSettings)
        val keystrokePluginSettings = arrayOf<BarcodeScannerSetting>(
            BarcodeScannerStringSetting(null, DW_SET_PLUGIN_NAME_EXTRA, DW_KEYSTROKE),
            BarcodeScannerStringSetting(null, DW_SET_RESET_CONFIG_EXTRA, "false"),
            setKeystrokeParams
        )
        val setKeystrokePlugin = BarcodeScannerSettingContainer(null, DW_SET_PLUGIN_CONFIG_EXTRA, keystrokePluginSettings)

        // Combine all Plugin settings
        val pluginSettingsList = BarcodeScannerSettingContainerList(
            null,
            DW_SET_PLUGIN_CONFIG_EXTRA,
            listOf(setIntentPlugin, setKeystrokePlugin)
        )

        // Create and configure the RouteMagic profile
        val profileSettings = arrayOf<BarcodeScannerSetting>(
            BarcodeScannerStringSetting(null, DW_SET_PROFILE_NAME_EXTRA, DW_PROFILE_NAME),
            BarcodeScannerStringSetting(null, DW_SET_PROFILE_ENABLED_EXTRA, "true"),
            BarcodeScannerStringSetting(null, DW_SET_CONFIG_MODE_EXTRA, DW_CREATE_IF_NOT_EXIST),
            setAppListArray,
            pluginSettingsList
        )
        val setProfileSettings = BarcodeScannerSettingContainer(DW_SET_CONFIG_ACTION, DW_SET_CONFIG_EXTRA, profileSettings)

        return arrayOf(setProfileSettings)
    }

    private fun createUnitechSettings(): Array<BarcodeScannerSetting> {
        return arrayOf(
            BarcodeScannerBooleanSetting(UNI_INIT_ACTION, UNI_INIT_EXTRA, true),
            BarcodeScannerBooleanSetting(UNI_SCAN2KEY_SETTING_ACTION, UNI_SCAN2KEY_SETTING_EXTRA, false),
            BarcodeScannerStringSetting(UNI_PREAMBLE_SETTING_ACTION, UNI_PREAMBLE_SETTING_EXTRA, ""),
            BarcodeScannerStringSetting(UNI_POSTAMBLE_SETTING_ACTION, UNI_POSTAMBLE_SETTING_EXTRA, ""),
            BarcodeScannerStringSetting(UNI_TERMINATOR_SETTING_ACTION, UNI_TERMINATOR_SETTING_EXTRA, ""),
            BarcodeScannerIntegerSetting(UNI_KEEPSCAN_SETTING_ACTION, UNI_KEEPSCAN_SETTING_EXTRA, 1)
        )
    }

    fun getScanIntentActions(): Array<String> {
        val manufacturer = Build.MANUFACTURER ?: return emptyArray()

        return if (manufacturer.length >= 5 && manufacturer.substring(0, 5).equals("Zebra", ignoreCase = true)) {
            arrayOf(DW_RECEIVE_DATA_ACTION)
        } else {
            arrayOf(UNI_RECEIVE_DATA_ACTION)
        }
    }

    fun getScanIntentCategory(): String? {
        val manufacturer = Build.MANUFACTURER ?: return null

        return if (manufacturer.length >= 5 && manufacturer.substring(0, 5).equals("Zebra", ignoreCase = true)) {
            Intent.CATEGORY_DEFAULT
        } else {
            null
        }
    }

    fun getScanDataAction(): String {
        val manufacturer = Build.MANUFACTURER ?: return UNI_RECEIVE_DATA_ACTION

        return if (manufacturer.length >= 5 && manufacturer.substring(0, 5).equals("Zebra", ignoreCase = true)) {
            DW_RECEIVE_DATA_ACTION
        } else {
            UNI_RECEIVE_DATA_ACTION
        }
    }

    fun getScanDataExtra(): String {
        val manufacturer = Build.MANUFACTURER ?: return UNI_RECEIVE_DATA_EXTRA

        return if (manufacturer.length >= 5 && manufacturer.substring(0, 5).equals("Zebra", ignoreCase = true)) {
            DW_RECEIVE_DATA_EXTRA
        } else {
            UNI_RECEIVE_DATA_EXTRA
        }
    }

    fun startScan(activity: Activity): Boolean {
        val manufacturer = Build.MANUFACTURER ?: return false

        return if (manufacturer.length >= 5 && manufacturer.substring(0, 5).equals("Zebra", ignoreCase = true)) {
            val intent = Intent().apply {
                setPackage(DW_PACKAGE)
                action = DW_SET_CONFIG_ACTION
                putExtra(DW_SOFT_SCAN_TRIGGER_EXTRA, DW_TOGGLE_SCANNING)
            }
            activity.sendBroadcast(intent)
            true
        } else {
            val intent = Intent().apply {
                action = UNI_SOFTWARE_SCANKEY_ACTION
                putExtras(Bundle().apply {
                    putBoolean(UNI_SOFTWARE_SCANKEY_EXTRA, true)
                })
            }
            activity.sendBroadcast(intent)
            true
        }
    }
}
