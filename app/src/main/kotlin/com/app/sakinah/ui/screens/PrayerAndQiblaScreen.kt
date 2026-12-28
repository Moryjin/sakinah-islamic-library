package com.app.sakinah.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.LocationManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.app.sakinah.SakinahViewModel
import com.app.sakinah.core.data.PrayerAndQiblaEngine
import com.app.sakinah.core.data.SakinahKhatmahAndSolarEngine
import com.app.sakinah.core.model.PrayerCalculationMethod
import com.app.sakinah.core.model.SAKINAH_CITIES
import com.app.sakinah.core.model.formatClockMinutes
import com.app.sakinah.core.ui.components.IslamicGeometricBackdrop
import com.app.sakinah.core.ui.components.LiveSolarArcSkyDome
import com.app.sakinah.core.ui.components.SakinahCard
import com.app.sakinah.core.ui.components.SakinahRollingNumber
import com.app.sakinah.core.ui.components.SakinahSearchField
import com.app.sakinah.core.ui.components.SakinahStatusChip
import com.app.sakinah.core.ui.components.SakinahTopBar
import com.app.sakinah.core.ui.theme.LocalSakinahBottomInset
import com.app.sakinah.core.ui.theme.SakinahTheme
import kotlinx.coroutines.delay
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerAndQiblaScreen(
    vm: SakinahViewModel,
    onBack: () -> Unit,
) {
    val c = SakinahTheme.colors
    val context = LocalContext.current
    val settings by vm.settings.collectAsState()
    var tabIndex by remember { mutableIntStateOf(0) }
    var showCitySheet by remember { mutableStateOf(false) }

    // Resolve active coordinates & timezone
    val presetCity = remember(settings.selectedCityId) {
        SAKINAH_CITIES.firstOrNull { it.id == settings.selectedCityId } ?: SAKINAH_CITIES.first()
    }
    val customLat = settings.customLat
    val customLon = settings.customLon
    val usingCustomGps = customLat != null && customLon != null
    val activeLat = customLat ?: presetCity.latitude
    val activeLon = customLon ?: presetCity.longitude
    val activeLocationTitle = if (usingCustomGps) {
        settings.customLocationLabel.ifBlank { "موقعي الحالي (GPS)" }
    } else {
        "${presetCity.nameAr}، ${presetCity.countryAr}"
    }
    val activeTzHours = if (usingCustomGps) {
        TimeZone.getDefault().getOffset(System.currentTimeMillis()) / 3_600_000.0
    } else {
        presetCity.tzOffsetHours
    }
    val activeMethod = PrayerCalculationMethod.fromId(settings.prayerMethodId)

    // Tick every 30s to keep next-prayer countdown and midnight date rollover fresh
    var nowMinuteOfDay by remember {
        val cal = Calendar.getInstance()
        mutableIntStateOf(cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE))
    }
    var currentDateKey by remember {
        val cal = Calendar.getInstance()
        mutableIntStateOf(cal.get(Calendar.YEAR) * 1000 + cal.get(Calendar.DAY_OF_YEAR))
    }
    LaunchedEffect(Unit) {
        while (true) {
            val cal = Calendar.getInstance()
            nowMinuteOfDay = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
            val newDateKey = cal.get(Calendar.YEAR) * 1000 + cal.get(Calendar.DAY_OF_YEAR)
            if (newDateKey != currentDateKey) currentDateKey = newDateKey
            delay(30_000L)
        }
    }

    val prayerDay = remember(currentDateKey, activeLat, activeLon, activeTzHours, activeMethod, settings.asrHanafi) {
        val calToday = Calendar.getInstance()
        PrayerAndQiblaEngine.computePrayerTimes(
            year = calToday.get(Calendar.YEAR),
            month = calToday.get(Calendar.MONTH) + 1,
            day = calToday.get(Calendar.DAY_OF_MONTH),
            latDeg = activeLat,
            lonDeg = activeLon,
            tzOffsetHours = activeTzHours,
            method = activeMethod,
            asrHanafi = settings.asrHanafi,
        )
    }
    val (nextPrayerName, remainingMin) = remember(prayerDay, nowMinuteOfDay) {
        PrayerAndQiblaEngine.findNextPrayer(prayerDay, nowMinuteOfDay)
    }
    val solarSkyState = remember(prayerDay, nowMinuteOfDay) {
        SakinahKhatmahAndSolarEngine.computeSolarSkyState(
            nowMinutes = nowMinuteOfDay,
            fajrMin = prayerDay.fajrMinutes,
            sunriseMin = prayerDay.sunriseMinutes,
            dhuhrMin = prayerDay.dhuhrMinutes,
            asrMin = prayerDay.asrMinutes,
            maghribMin = prayerDay.maghribMinutes,
            ishaMin = prayerDay.ishaMinutes,
        )
    }
    val hijriDateLabel = remember(currentDateKey) {
        val calToday = Calendar.getInstance()
        SakinahKhatmahAndSolarEngine.approximateHijriDateAr(
            calToday.get(Calendar.YEAR),
            calToday.get(Calendar.MONTH) + 1,
            calToday.get(Calendar.DAY_OF_MONTH),
        )
    }
    val qiblaBearing = remember(activeLat, activeLon) {
        PrayerAndQiblaEngine.computeQiblaBearing(activeLat, activeLon)
    }
    val kaabaDistanceKm = remember(activeLat, activeLon) {
        PrayerAndQiblaEngine.computeDistanceToKaabaKm(activeLat, activeLon)
    }

    @SuppressLint("MissingPermission")
    fun detectLastKnownGps() {
        val hasPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (!hasPerm) return
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        val providers = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER, LocationManager.PASSIVE_PROVIDER)
        val loc = providers.firstNotNullOfOrNull { p -> runCatching { lm?.getLastKnownLocation(p) }.getOrNull() }
        if (loc != null) {
            val label = String.format(Locale.US, "موقعي الحالي (%.2f°, %.2f°)", loc.latitude, loc.longitude)
            vm.setCustomGpsLocation(loc.latitude, loc.longitude, label)
            Toast.makeText(context, "تم تحديث الموقع الجغرافي بنجاح", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "تعذر قراءة الموقع من النظام — يمكنك اختيار مدينتك من القائمة", Toast.LENGTH_SHORT).show()
        }
    }

    val locationPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) detectLastKnownGps()
        else Toast.makeText(context, "يمكنك اختيار مدينتك من القائمة دون الحاجة لصلاحية الموقع", Toast.LENGTH_SHORT).show()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SakinahTopBar(
            title = "مواقيت الصلاة والقبلة",
            subtitle = "$activeLocationTitle · حساب فلكي دون إنترنت",
            onBack = onBack,
            actions = {
                OutlinedButton(
                    onClick = { showCitySheet = true },
                    border = BorderStroke(1.dp, c.primary),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = c.primary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("المدينة", style = MaterialTheme.typography.labelMedium, color = c.primary)
                }
            },
        )

        TabRow(selectedTabIndex = tabIndex, containerColor = c.background, contentColor = c.primary) {
            Tab(
                selected = tabIndex == 0,
                onClick = { tabIndex = 0 },
                text = { Text("مواقيت الصلاة") },
                icon = { Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(18.dp)) },
            )
            Tab(
                selected = tabIndex == 1,
                onClick = { tabIndex = 1 },
                text = { Text("بوصلة القبلة") },
                icon = { Icon(Icons.Rounded.Explore, contentDescription = null, modifier = Modifier.size(18.dp)) },
            )
        }

        if (tabIndex == 0) {
            val bottomInset = LocalSakinahBottomInset.current
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = bottomInset),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Hero Next Prayer Card
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, c.goldDecorative.copy(alpha = 0.42f)),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFF0C4D40), Color(0xFF146856)),
                                    ),
                                ),
                        ) {
                            IslamicGeometricBackdrop(modifier = Modifier.matchParentSize())
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text("$hijriDateLabel · ${solarSkyState.phase.labelAr}", style = MaterialTheme.typography.labelMedium, color = Color(0xFFFFE5A8))
                                    Text(activeLocationTitle, style = MaterialTheme.typography.labelSmall, color = Color(0xFFDDF5EB))
                                }
                                LiveSolarArcSkyDome(
                                    progress = solarSkyState.progress,
                                    isDaytime = solarSkyState.isDaytime,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Bottom,
                                ) {
                                    Column {
                                        Text("الصلاة القادمة", style = MaterialTheme.typography.labelSmall, color = Color(0xFFDDF5EB))
                                        Text(nextPrayerName, style = MaterialTheme.typography.headlineLarge, color = Color.White)
                                    }
                                    val remH = remainingMin / 60
                                    val remM = remainingMin % 60
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = c.goldDecorative.copy(alpha = 0.36f),
                                    ) {
                                        SakinahRollingNumber(
                                            value = "بعد ${remH}س ${remM}د",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color(0xFFFFF0CA),
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        )
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { showCitySheet = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.18f), contentColor = Color.White),
                                        shape = RoundedCornerShape(12.dp),
                                    ) {
                                        Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("تغيير المدينة")
                                    }
                                    Button(
                                        onClick = {
                                            val hasPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                                            if (hasPerm) detectLastKnownGps()
                                            else locationPermLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.18f), contentColor = Color.White),
                                        shape = RoundedCornerShape(12.dp),
                                    ) {
                                        Icon(Icons.Rounded.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("موقعي التلقائي")
                                    }
                                }
                            }
                        }
                    }
                }

                // 6 Prayer Times Rows
                items(prayerDay.asOrderedList(), key = { it.first }) { (name, min) ->
                    val isNext = name == nextPrayerName
                    SakinahCard(
                        containerColor = if (isNext) c.surfaceTint else c.surface,
                        borderColor = if (isNext) c.primary else c.border,
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(name, style = MaterialTheme.typography.titleMedium, color = if (isNext) c.primary else c.foreground)
                                if (isNext) {
                                    SakinahStatusChip(label = "القادمة", containerColor = c.primary, contentColor = c.onPrimary)
                                }
                            }
                            Text(
                                text = formatClockMinutes(min),
                                style = MaterialTheme.typography.titleLarge,
                                color = if (isNext) c.primary else c.foreground,
                            )
                        }
                    }
                }

                // Calculation Method & Asr Madhab Settings
                item {
                    SakinahCard {
                        Text("طريقة الحساب الفلكي المعتمدة", style = MaterialTheme.typography.titleSmall, color = c.primary)
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(PrayerCalculationMethod.entries, key = { it.id }) { m ->
                                val active = m == activeMethod
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (active) c.primary else c.background,
                                    border = BorderStroke(1.dp, if (active) c.primary else c.borderInteractive),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable { vm.setPrayerMethod(m) },
                                ) {
                                    Text(
                                        text = m.arabicName,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (active) c.onPrimary else c.foreground,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("مذهب وقت العصر (المذهب الحنفي)", style = MaterialTheme.typography.titleSmall, color = c.foreground)
                                Text(
                                    text = if (settings.asrHanafi) "الحنفي (ظل المثلين)" else "الجمهور: الشافعي والمالكي والحنبلي (ظل المثل)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = c.muted,
                                )
                            }
                            Switch(
                                checked = settings.asrHanafi,
                                onCheckedChange = { vm.setAsrHanafi(it) },
                                colors = SwitchDefaults.colors(checkedThumbColor = c.onPrimary, checkedTrackColor = c.primary),
                            )
                        }
                    }
                }
            }
        } else {
            QiblaCompassTab(
                locationTitle = activeLocationTitle,
                qiblaBearing = qiblaBearing,
                distanceKm = kaabaDistanceKm,
            )
        }
    }

    // City Picker Sheet (27 Cities)
    if (showCitySheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var cityQuery by remember { mutableStateOf("") }
        val filteredCities = remember(cityQuery) {
            val q = cityQuery.trim()
            if (q.isEmpty()) SAKINAH_CITIES else SAKINAH_CITIES.filter {
                it.nameAr.contains(q, ignoreCase = true) || it.countryAr.contains(q, ignoreCase = true)
            }
        }
        ModalBottomSheet(
            onDismissRequest = { showCitySheet = false },
            sheetState = sheetState,
            containerColor = c.surface,
            contentColor = c.foreground,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("اختر مدينتك (يعمل دون إنترنت)", style = MaterialTheme.typography.titleLarge, color = c.foreground)
                SakinahSearchField(value = cityQuery, onValueChange = { cityQuery = it }, placeholder = "ابحث عن مدينة أو دولة (مكة، الرياض، القاهرة، تونس...)")
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(360.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(filteredCities, key = { it.id }) { city ->
                        val selected = !usingCustomGps && city.id == settings.selectedCityId
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) c.surfaceTint else c.background,
                            border = BorderStroke(1.dp, if (selected) c.primary else c.border),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    vm.selectPrayerCity(city)
                                    showCitySheet = false
                                },
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column {
                                    Text(city.nameAr, style = MaterialTheme.typography.titleSmall, color = c.foreground)
                                    Text(city.countryAr, style = MaterialTheme.typography.labelSmall, color = c.muted)
                                }
                                SakinahStatusChip(label = city.defaultMethod.arabicName.take(18))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QiblaCompassTab(
    locationTitle: String,
    qiblaBearing: Double,
    distanceKm: Double,
) {
    val c = SakinahTheme.colors
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var azimuthDeg by remember { mutableFloatStateOf(0f) }
    var sensorAvailable by remember { mutableStateOf(true) }
    var wasAligned by remember { mutableStateOf(false) }

    DisposableEffect(context) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val rotSensor = sm?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelSensor = sm?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magSensor = sm?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        if (sm == null || (rotSensor == null && (accelSensor == null || magSensor == null))) {
            sensorAvailable = false
            onDispose { }
        } else {
            val gravity = FloatArray(3)
            val geomagnetic = FloatArray(3)
            val rMatrix = FloatArray(9)
            val orientation = FloatArray(3)

            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    val deg: Float? = when (event.sensor.type) {
                        Sensor.TYPE_ROTATION_VECTOR -> {
                            SensorManager.getRotationMatrixFromVector(rMatrix, event.values)
                            SensorManager.getOrientation(rMatrix, orientation)
                            Math.toDegrees(orientation[0].toDouble()).toFloat()
                        }
                        Sensor.TYPE_ACCELEROMETER -> {
                            System.arraycopy(event.values, 0, gravity, 0, 3)
                            if (SensorManager.getRotationMatrix(rMatrix, null, gravity, geomagnetic)) {
                                SensorManager.getOrientation(rMatrix, orientation)
                                Math.toDegrees(orientation[0].toDouble()).toFloat()
                            } else null
                        }
                        Sensor.TYPE_MAGNETIC_FIELD -> {
                            System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                            if (SensorManager.getRotationMatrix(rMatrix, null, gravity, geomagnetic)) {
                                SensorManager.getOrientation(rMatrix, orientation)
                                Math.toDegrees(orientation[0].toDouble()).toFloat()
                            } else null
                        }
                        else -> null
                    }
                    if (deg != null) {
                        val normalized = ((deg % 360f) + 360f) % 360f
                        // Shortest-arc circular low-pass smoothing (zero 359 <-> 0 jump)
                        val diff = SakinahKhatmahAndSolarEngine.shortestCompassDelta(azimuthDeg, normalized)
                        azimuthDeg = ((azimuthDeg + diff * 0.2f) + 360f) % 360f
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }

            if (rotSensor != null) {
                sm.registerListener(listener, rotSensor, SensorManager.SENSOR_DELAY_UI)
            } else {
                sm.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_UI)
                sm.registerListener(listener, magSensor, SensorManager.SENSOR_DELAY_UI)
            }
            onDispose { sm.unregisterListener(listener) }
        }
    }

    val deltaToQibla = SakinahKhatmahAndSolarEngine.shortestCompassDelta(azimuthDeg, qiblaBearing.toFloat())
    val isAligned = sensorAvailable && abs(deltaToQibla) <= 4.5f

    LaunchedEffect(isAligned) {
        if (isAligned && !wasAligned) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        wasAligned = isAligned
    }

    val cardinalAr = remember(qiblaBearing) { PrayerAndQiblaEngine.cardinalDirectionAr(qiblaBearing) }

    val bottomInset = LocalSakinahBottomInset.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = bottomInset),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            SakinahCard(
                containerColor = if (isAligned) c.surfaceTint else c.surface,
                borderColor = if (isAligned) c.success else c.border,
            ) {
                Text(
                    text = if (isAligned) "✓ أنت الآن متجه نحو القبلة الشريفة" else "وجّه أعلى الهاتف نحو سهم الكعبة الذهبي",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isAligned) c.success else c.foreground,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$locationTitle · زاوية القبلة ${String.format(Locale.US, "%.1f°", qiblaBearing)} ($cardinalAr)",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.muted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        // Live 60fps Qibla Compass Canvas
        item {
            Box(
                modifier = Modifier.size(286.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val r = size.minDimension / 2f - 8f

                    // Golden-Emerald Magnetic Lock Halo when aligned
                    if (isAligned) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(c.success.copy(alpha = 0.26f), c.gold.copy(alpha = 0.12f), Color.Transparent),
                                center = Offset(cx, cy),
                                radius = r + 14.dp.toPx(),
                            ),
                            radius = r + 14.dp.toPx(),
                            center = Offset(cx, cy),
                        )
                    }

                    // Outer ring
                    drawCircle(
                        color = if (isAligned) c.success else c.border,
                        radius = r,
                        center = Offset(cx, cy),
                        style = Stroke(width = if (isAligned) 5.dp.toPx() else 2.5.dp.toPx()),
                    )

                    // Fixed top phone-heading marker
                    drawLine(
                        color = if (isAligned) c.success else c.primary,
                        start = Offset(cx, cy - r - 10f),
                        end = Offset(cx, cy - r + 14f),
                        strokeWidth = 4.dp.toPx(),
                        cap = StrokeCap.Round,
                    )

                    // Rotating compass dial (-azimuthDeg)
                    rotate(degrees = -azimuthDeg, pivot = Offset(cx, cy)) {
                        for (deg in 0 until 360 step 15) {
                            val rad = deg * PI / 180.0
                            val major = deg % 90 == 0
                            val innerR = r - if (major) 20f else 10f
                            drawLine(
                                color = if (deg == 0) c.error else c.muted.copy(alpha = 0.55f),
                                start = Offset(cx + (innerR * sin(rad)).toFloat(), cy - (innerR * cos(rad)).toFloat()),
                                end = Offset(cx + (r * sin(rad)).toFloat(), cy - (r * cos(rad)).toFloat()),
                                strokeWidth = if (major) 3f else 1.5f,
                            )
                        }

                        // Golden Kaaba Qibla pointer rotated to qiblaBearing
                        rotate(degrees = qiblaBearing.toFloat(), pivot = Offset(cx, cy)) {
                            val arrowPath = Path().apply {
                                moveTo(cx, cy - r + 24f)
                                lineTo(cx - 18f, cy - 12f)
                                lineTo(cx, cy - 24f)
                                lineTo(cx + 18f, cy - 12f)
                                close()
                            }
                            drawPath(arrowPath, color = if (isAligned) c.success else c.gold)
                            drawLine(
                                color = if (isAligned) c.success else c.gold,
                                start = Offset(cx, cy),
                                end = Offset(cx, cy - r + 32f),
                                strokeWidth = 4.dp.toPx(),
                                cap = StrokeCap.Round,
                            )
                            // Kaaba icon square at arrow tip
                            drawCircle(
                                color = if (isAligned) c.success else Color(0xFF1D2B2A),
                                radius = 14f,
                                center = Offset(cx, cy - r + 34f),
                            )
                            drawCircle(
                                color = Color(0xFFFFE0A3),
                                radius = 14f,
                                center = Offset(cx, cy - r + 34f),
                                style = Stroke(width = 2.5f),
                            )
                        }
                    }

                    // Center hub
                    drawCircle(color = c.primary, radius = 10f, center = Offset(cx, cy))
                }
            }
        }

        // Exact Bearing & Distance Stats
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SakinahCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(14.dp)) {
                    Text("اتجاه القبلة (من الشمال)", style = MaterialTheme.typography.labelSmall, color = c.muted)
                    Text("${String.format(Locale.US, "%.1f°", qiblaBearing)} · $cardinalAr", style = MaterialTheme.typography.titleMedium, color = c.primary)
                }
                SakinahCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(14.dp)) {
                    Text("المسافة للكعبة المشرفة", style = MaterialTheme.typography.labelSmall, color = c.muted)
                    Text("${distanceKm.roundToInt()} كم", style = MaterialTheme.typography.titleMedium, color = c.gold)
                }
            }
        }

        item {
            SakinahCard(containerColor = c.surfaceTint.copy(alpha = 0.5f)) {
                Text(
                    text = if (sensorAvailable) {
                        "نصيحة للدقة: أبقِ الهاتف مسطحاً أفقياً بعيداً عن الأجسام المعدنية والمغناطيس، وحرّكه بشكل رقم (8) لمعايرة المستشعر."
                    } else {
                        "لا يتوفر مستشعر بوصلة مغناطيسية على هذا الجهاز، لكن يمكنك الاعتماد مباشرة على زاوية القبلة الدقيقة أعلاه (${String.format(Locale.US, "%.1f°", qiblaBearing)} — $cardinalAr)."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = c.foreground,
                )
            }
        }
    }
}
