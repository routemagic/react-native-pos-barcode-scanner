package expo.modules.posbarcodescanner

import android.content.Intent
import android.os.Bundle

// Base setting class
open class BarcodeScannerSetting(
    val action: String?,
    val extra: String
) {
    open fun toIntent(): Intent {
        return Intent().apply {
            action?.let { setAction(it) }
        }
    }
}

// Boolean setting
class BarcodeScannerBooleanSetting(
    action: String?,
    extra: String,
    val value: Boolean
) : BarcodeScannerSetting(action, extra) {
    override fun toIntent(): Intent = super.toIntent().apply {
        putExtra(extra, value)
    }
}

// String setting
class BarcodeScannerStringSetting(
    action: String?,
    extra: String,
    val value: String
) : BarcodeScannerSetting(action, extra) {
    override fun toIntent(): Intent = super.toIntent().apply {
        putExtra(extra, value)
    }
}

// Integer setting
class BarcodeScannerIntegerSetting(
    action: String?,
    extra: String,
    val value: Int
) : BarcodeScannerSetting(action, extra) {
    override fun toIntent(): Intent = super.toIntent().apply {
        putExtra(extra, value)
    }
}

// String array setting
class BarcodeScannerStringArraySetting(
    action: String?,
    extra: String,
    val value: Array<String>
) : BarcodeScannerSetting(action, extra) {
    override fun toIntent(): Intent = super.toIntent().apply {
        putExtra(extra, value)
    }
}

// Container setting (nested)
class BarcodeScannerSettingContainer(
    action: String?,
    extra: String,
    val extras: Array<BarcodeScannerSetting>
) : BarcodeScannerSetting(action, extra) {
    val extrasCopy = extras;
    override fun toIntent(): Intent = super.toIntent().apply {
        val bundle = bundleFromSettings(extrasCopy)
        putExtra(extra, bundle)
    }

    private fun bundleFromSettings(settings: Array<BarcodeScannerSetting>): Bundle {
        val bundle = Bundle()
        settings.forEach { setting ->
            when (setting) {
                is BarcodeScannerBooleanSetting -> bundle.putBoolean(setting.extra, setting.value)
                is BarcodeScannerStringSetting -> bundle.putString(setting.extra, setting.value)
                is BarcodeScannerIntegerSetting -> bundle.putInt(setting.extra, setting.value)
                is BarcodeScannerStringArraySetting -> bundle.putStringArray(setting.extra, setting.value)
                is BarcodeScannerSettingContainer -> bundle.putBundle(setting.extra, bundleFromSettings(setting.extras))
                is BarcodeScannerSettingContainerArray -> {
                    val bundles = setting.containers.map { bundleFromSettings(it.extras) }.toTypedArray()
                    bundle.putParcelableArray(setting.extra, bundles)
                }
                is BarcodeScannerSettingContainerList -> {
                    val bundles = ArrayList(setting.containerList.map { bundleFromSettings(it.extras) })
                    bundle.putParcelableArrayList(setting.extra, bundles)
                }
            }
        }
        return bundle
    }
}

// Container array setting
class BarcodeScannerSettingContainerArray(
    action: String?,
    extra: String,
    val containers: Array<BarcodeScannerSettingContainer>
) : BarcodeScannerSetting(action, extra)

// Container list setting
class BarcodeScannerSettingContainerList(
    action: String?,
    extra: String,
    val containerList: List<BarcodeScannerSettingContainer>
) : BarcodeScannerSetting(action, extra)
