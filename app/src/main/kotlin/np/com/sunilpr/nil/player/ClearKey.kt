package np.com.sunilpr.nil.player


object ClearKey {
  private const val URL_ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_"

  private val hexPattern = Regex("[0-9a-fA-F]+")
  private val separators = Regex("[,;\\s]+")
  private val keysMarker = Regex(""""keys"\s*:""")
  private val objectBlock = Regex("""\{[^{}]*\}""")
  private val member = Regex(""""([^"\\]+)"\s*:\s*"((?:[^"\\]|\\.)*)"""")
  private val notKeys = setOf("kty", "type", "alg", "use", "ext", "key_ops")

  fun isUrl(license: String) =
    license.startsWith("http://", ignoreCase = true) || license.startsWith("https://", ignoreCase = true)

  fun licenseJson(license: String): ByteArray? {
    val text = license.trim()
    if (text.startsWith("{") || text.startsWith("[")) return fromJson(text)
    val keys = text.split(separators).filter { it.isNotEmpty() }.map { pair ->
      val kid = hex(pair.substringBefore(':')) ?: return null
      val key = hex(pair.substringAfter(':', "")) ?: return null
      kid to key
    }
    return build(keys)
  }

  private fun build(keys: List<Pair<ByteArray, ByteArray>>): ByteArray? {
    if (keys.isEmpty()) return null
        val entries = keys.joinToString(",") { (kid, key) ->
      """{"kty":"oct","k":"${encodeUrl(key)}","kid":"${encodeUrl(kid)}"}"""
    }
    return """{"keys":[$entries],"type":"temporary"}""".toByteArray()
  }

  private fun fromJson(text: String): ByteArray? {
    val marker = keysMarker.find(text)
    val scope = if (marker != null) text.substring(marker.range.last + 1) else text
    val blocks = objectBlock.findAll(scope).map { it.value }.toList()

    if (blocks.isEmpty()) return if (marker != null) text.toByteArray() else null
    val keys = mutableListOf<Pair<ByteArray, ByteArray>>()
    for (block in blocks) {
      val members = member.findAll(block).associate { it.groupValues[1] to unescape(it.groupValues[2]) }
      val kid = members["kid"]
      val key = members["k"]
      if (kid != null && key != null) {
        keys += (decodeId(kid) ?: return null) to (decodeId(key) ?: return null)
      } else {
        for ((name, value) in members) {
          if (name.lowercase() in notKeys) continue
          keys += (decodeId(name) ?: return null) to (decodeId(value) ?: return null)
        }
      }
    }
    return build(keys)
  }

  // URL-safe Base64 without padding. java.util.Base64 needs Android 8, so this is done by hand.
  private fun encodeUrl(data: ByteArray): String {
    val out = StringBuilder((data.size * 4 + 2) / 3)
    var i = 0
    while (i < data.size) {
      val b0 = data[i].toInt() and 0xFF
      val b1 = if (i + 1 < data.size) data[i + 1].toInt() and 0xFF else 0
      val b2 = if (i + 2 < data.size) data[i + 2].toInt() and 0xFF else 0
      out.append(URL_ALPHABET[b0 shr 2])
      out.append(URL_ALPHABET[((b0 and 3) shl 4) or (b1 shr 4)])
      if (i + 1 < data.size) out.append(URL_ALPHABET[((b1 and 15) shl 2) or (b2 shr 6)])
      if (i + 2 < data.size) out.append(URL_ALPHABET[b2 and 63])
      i += 3
    }
    return out.toString()
  }

  private fun decodeUrl(text: String): ByteArray {
    require(text.length % 4 != 1) { "Invalid Base64 length" }
    val out = java.io.ByteArrayOutputStream()
    var buffer = 0
    var bits = 0
    for (ch in text) {
      val value = URL_ALPHABET.indexOf(ch)
      require(value >= 0) { "Invalid Base64 character" }
      buffer = ((buffer shl 6) or value) and 0xFFFF
      bits += 6
      if (bits >= 8) {
        bits -= 8
        out.write((buffer shr bits) and 0xFF)
      }
    }
    return out.toByteArray()
  }

  private fun unescape(value: String) = value.replace("\\/", "/")

  private fun decodeId(value: String): ByteArray? {
    val text = value.trim()
    if (text.length == 32) hex(text)?.let { return it }
    if (text.isEmpty()) return null
    return try {
      decodeUrl(text.replace('+', '-').replace('/', '_').trimEnd('='))
    } catch (_: IllegalArgumentException) {
      null
    }
  }

  internal fun hex(text: String): ByteArray? {
    if (text.isEmpty() || text.length % 2 != 0 || !hexPattern.matches(text)) return null
    return ByteArray(text.length / 2) { text.substring(it * 2, it * 2 + 2).toInt(16).toByte() }
  }
}
