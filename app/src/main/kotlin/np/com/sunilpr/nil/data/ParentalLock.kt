package np.com.sunilpr.nil.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.lockStore by preferencesDataStore("parental_lock")
private val saltKey = stringPreferencesKey("pin_salt")
private val hashKey = stringPreferencesKey("pin_hash")
private val lockedKey = stringSetPreferencesKey("locked_groups")
private val hiddenKey = stringSetPreferencesKey("hidden_groups")
private val failuresKey = intPreferencesKey("pin_failures")
private val blockedUntilKey = longPreferencesKey("pin_blocked_until")

data class LockState(
  val pinSet: Boolean = false,
  val locked: Set<String> = emptySet(),
  val hidden: Set<String> = emptySet(),
)

object ParentalLock {
  private val open = MutableStateFlow(false)
  val unlocked: StateFlow<Boolean> = open.asStateFlow()

  internal const val MAX_FAILURES = 5
  internal const val LOCK_MS = 30_000L

  fun unlock() { open.value = true }
  fun lockNow() { open.value = false }

  @Volatile private var keepThroughStop = false

  fun keepThroughNextStop() { keepThroughStop = true }

  fun onActivityStarted() { keepThroughStop = false }

  fun onActivityStopped(changingConfigurations: Boolean) {
    if (!changingConfigurations && !keepThroughStop) lockNow()
  }

  fun key(providerId: Long, group: String) = "$providerId\u0001$group"

  internal fun secondsLeft(blockedUntil: Long, now: Long): Long {
    val left = (blockedUntil - now).coerceAtMost(LOCK_MS)
    return if (left > 0) (left + 999) / 1000 else 0
  }
}

internal object PinHash {
  const val ITERATIONS = 120_000
  private const val PREFIX = "pbkdf2$"

  fun newSalt(): String = ByteArray(16).also { SecureRandom().nextBytes(it) }.toHex()

  fun isLegacy(stored: String) = !stored.startsWith(PREFIX)

  fun create(salt: String, pin: String): String = PREFIX + ITERATIONS + "$" + derive(salt, pin, ITERATIONS)

  fun matches(salt: String, pin: String, stored: String): Boolean {
    val expected = if (isLegacy(stored)) {
      legacy(salt, pin)
    } else {
      val iterations = stored.removePrefix(PREFIX).substringBefore('$').toIntOrNull() ?: return false
      PREFIX + iterations + "$" + derive(salt, pin, iterations)
    }
    return MessageDigest.isEqual(expected.toByteArray(), stored.toByteArray())
  }

  fun legacy(salt: String, pin: String): String =
    MessageDigest.getInstance("SHA-256").digest((salt + pin).toByteArray()).toHex()

  private fun derive(salt: String, pin: String, iterations: Int): String {
    if (android.os.Build.VERSION.SDK_INT < 26) return pbkdf2Sha256(pin.toByteArray(), salt.toByteArray(), iterations).toHex()
    val spec = PBEKeySpec(pin.toCharArray(), salt.toByteArray(), iterations, 256)
    try {
      return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded.toHex()
    } finally {
      spec.clearPassword()
    }
  }

  // PBKDF2-HMAC-SHA256, one 32-byte block. Same output as the platform implementation, for Android 6 and 7.
  internal fun pbkdf2Sha256(password: ByteArray, salt: ByteArray, iterations: Int): ByteArray {
    val mac = javax.crypto.Mac.getInstance("HmacSHA256")
    mac.init(javax.crypto.spec.SecretKeySpec((if (password.isEmpty()) ByteArray(1) else password), "HmacSHA256"))
    mac.update(salt)
    mac.update(byteArrayOf(0, 0, 0, 1))
    var u = mac.doFinal()
    val result = u.copyOf()
    for (i in 1 until iterations) {
      u = mac.doFinal(u)
      for (j in result.indices) result[j] = (result[j].toInt() xor u[j].toInt()).toByte()
    }
    return result
  }

  private fun ByteArray.toHex() = joinToString("") { "%02x".format(it) }
}

fun Context.lockState(): Flow<LockState> = lockStore.data.map {
  LockState(it[hashKey] != null, it[lockedKey] ?: emptySet(), it[hiddenKey] ?: emptySet())
}

fun Context.restrictedGroups(): Flow<Set<String>> =
  combine(lockState(), ParentalLock.unlocked) { state, open ->
    if (!state.pinSet || open) emptySet() else state.locked + state.hidden
  }

fun Context.hiddenGroups(): Flow<Set<String>> =
  combine(lockState(), ParentalLock.unlocked) { state, open ->
    if (!state.pinSet || open) emptySet() else state.hidden
  }

suspend fun Context.setPin(pin: String) {
  val salt = PinHash.newSalt()
  val hashed = withContext(Dispatchers.Default) { PinHash.create(salt, pin) }
  lockStore.edit {
    it[saltKey] = salt
    it[hashKey] = hashed
    it.remove(failuresKey)
    it.remove(blockedUntilKey)
  }
}

suspend fun Context.verifyPin(pin: String): String? {
  val prefs = lockStore.data.first()
  val salt = prefs[saltKey]
  val stored = prefs[hashKey]
  if (salt == null || stored == null) return null

  val waitSeconds = ParentalLock.secondsLeft(prefs[blockedUntilKey] ?: 0L, System.currentTimeMillis())
  if (waitSeconds > 0) return "Too many tries. Wait $waitSeconds s."

  val same = withContext(Dispatchers.Default) { PinHash.matches(salt, pin, stored) }
  if (same) {
    val upgraded = if (PinHash.isLegacy(stored)) withContext(Dispatchers.Default) { PinHash.create(salt, pin) } else null
    lockStore.edit {
      if (upgraded != null) it[hashKey] = upgraded
      it.remove(failuresKey)
      it.remove(blockedUntilKey)
    }
    return null
  }

  var message = "Wrong PIN"
  lockStore.edit {
    val failures = (it[failuresKey] ?: 0) + 1
    if (failures >= ParentalLock.MAX_FAILURES) {
      it[failuresKey] = 0
      it[blockedUntilKey] = System.currentTimeMillis() + ParentalLock.LOCK_MS
      message = "Too many tries. Wait ${ParentalLock.LOCK_MS / 1000} s."
    } else {
      it[failuresKey] = failures
    }
  }
  return message
}

suspend fun Context.unlockWithPin(pin: String): String? =
  verifyPin(pin).also { if (it == null) ParentalLock.unlock() }

suspend fun Context.removePin() {
  lockStore.edit {
    it.remove(saltKey)
    it.remove(hashKey)
    it.remove(lockedKey)
    it.remove(hiddenKey)
    it.remove(failuresKey)
    it.remove(blockedUntilKey)
  }
  ParentalLock.lockNow()
}

suspend fun Context.setGroupLocked(providerId: Long, group: String, on: Boolean) {
  val entry = ParentalLock.key(providerId, group)
  lockStore.edit { it[lockedKey] = (it[lockedKey] ?: emptySet()).let { set -> if (on) set + entry else set - entry } }
}

suspend fun Context.setGroupHidden(providerId: Long, group: String, on: Boolean) {
  val entry = ParentalLock.key(providerId, group)
  lockStore.edit { it[hiddenKey] = (it[hiddenKey] ?: emptySet()).let { set -> if (on) set + entry else set - entry } }
}
