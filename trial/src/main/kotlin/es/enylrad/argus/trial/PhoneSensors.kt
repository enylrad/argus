package es.enylrad.argus.trial

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.net.TrafficStats
import android.os.BatteryManager
import android.os.PowerManager
import android.os.Process
import android.os.SystemClock

/** What the phone says about its battery, its temperature and the light around it. */
class PhoneSensors(private val context: Context) : AutoCloseable {
    private val battery = context.getSystemService(BatteryManager::class.java)
    private val power = context.getSystemService(PowerManager::class.java)
    private val sensors = context.getSystemService(SensorManager::class.java)

    @Volatile
    private var lux: Float? = null

    private val light = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
            lux = event.values.first()
        }

        override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) = Unit
    }

    init {
        sensors.getDefaultSensor(Sensor.TYPE_LIGHT)?.let {
            sensors.registerListener(light, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    val isOnCable: Boolean
        get() = batteryState().getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) == BatteryManager.BATTERY_PLUGGED_USB

    /** The temperature of the battery, in tenths of a degree. */
    val batteryTenths: Int get() = batteryState().getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0)

    /** The cells of one row of [Records.phone], from its time on. */
    fun read(): Array<Any?> {
        val state = batteryState()
        return arrayOf(
            SystemClock.elapsedRealtimeNanos(),
            battery.getLongProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW),
            battery.getLongProperty(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER),
            state.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0),
            batteryTenths,
            state.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0),
            power.currentThermalStatus,
            power.getThermalHeadroom(0),
            lux,
            Process.getElapsedCpuTime(),
            TrafficStats.getUidTxBytes(Process.myUid()),
        )
    }

    override fun close() = sensors.unregisterListener(light)

    private fun batteryState(): Intent =
        checkNotNull(context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED)))
}
