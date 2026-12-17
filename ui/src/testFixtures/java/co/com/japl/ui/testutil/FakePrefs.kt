package co.com.japl.ui.testutil

import android.content.ContextWrapper
import android.content.SharedPreferences
import co.com.japl.ui.Prefs

/**
 * In-memory [Prefs] implementation for JVM and instrumented tests.
 * Avoids touching real SharedPreferences or Android Context.
 */
class FakePrefs(
    prefsName: String = "test_prefs"
) : Prefs(
    object : ContextWrapper(null) {
        private val sharedPreferences = InMemorySharedPreferences()
        override fun getSharedPreferences(name: String?, mode: Int): SharedPreferences = sharedPreferences
    }
)

private class InMemorySharedPreferences : SharedPreferences {

    private val values = mutableMapOf<String, Any?>()

    override fun getAll(): MutableMap<String, *> = HashMap(values)

    override fun getString(key: String?, defValue: String?): String? =
        values[key] as? String ?: defValue

    @Suppress("UNCHECKED_CAST")
    override fun getStringSet(key: String?, defValues: MutableSet<String>?): MutableSet<String>? =
        (values[key] as? Set<String>)?.toMutableSet() ?: defValues

    override fun getInt(key: String?, defValue: Int): Int = values[key] as? Int ?: defValue

    override fun getLong(key: String?, defValue: Long): Long = values[key] as? Long ?: defValue

    override fun getFloat(key: String?, defValue: Float): Float = values[key] as? Float ?: defValue

    override fun getBoolean(key: String?, defValue: Boolean): Boolean =
        values[key] as? Boolean ?: defValue

    override fun contains(key: String?): Boolean = values.containsKey(key)

    override fun edit(): SharedPreferences.Editor = InMemoryEditor(values)

    override fun registerOnSharedPreferenceChangeListener(
        listener: SharedPreferences.OnSharedPreferenceChangeListener?
    ) = Unit

    override fun unregisterOnSharedPreferenceChangeListener(
        listener: SharedPreferences.OnSharedPreferenceChangeListener?
    ) = Unit
}

private class InMemoryEditor(private val values: MutableMap<String, Any?>) : SharedPreferences.Editor {

    private val pending = mutableMapOf<String, Any?>()
    private val removals = mutableSetOf<String>()
    private var clearRequested = false

    override fun putString(key: String?, value: String?): SharedPreferences.Editor {
        pending[key ?: ""] = value
        return this
    }

    override fun putStringSet(key: String?, values: MutableSet<String>?): SharedPreferences.Editor {
        pending[key ?: ""] = values?.toSet()
        return this
    }

    override fun putInt(key: String?, value: Int): SharedPreferences.Editor {
        pending[key ?: ""] = value
        return this
    }

    override fun putLong(key: String?, value: Long): SharedPreferences.Editor {
        pending[key ?: ""] = value
        return this
    }

    override fun putFloat(key: String?, value: Float): SharedPreferences.Editor {
        pending[key ?: ""] = value
        return this
    }

    override fun putBoolean(key: String?, value: Boolean): SharedPreferences.Editor {
        pending[key ?: ""] = value
        return this
    }

    override fun remove(key: String?): SharedPreferences.Editor {
        removals.add(key ?: "")
        return this
    }

    override fun clear(): SharedPreferences.Editor {
        clearRequested = true
        return this
    }

    override fun commit(): Boolean {
        apply()
        return true
    }

    override fun apply() {
        if (clearRequested) values.clear()
        removals.forEach { values.remove(it) }
        pending.forEach { (key, value) -> values[key] = value }
    }
}
