package com.icestream.iptv.data

object M3UParser {

    fun parse(text: String): List<Channel> {
        val channels = mutableListOf<Channel>()
        var name = ""
        var logo: String? = null
        var group: String? = null

        for (rawLine in text.lineSequence()) {
            val line = rawLine.trim()
            if (line.isEmpty()) continue

            if (line.startsWith("#EXTINF")) {
                name = line.substringAfter(',').trim()
                logo = extractAttr(line, "tvg-logo")
                group = extractAttr(line, "group-title")
            } else if (!line.startsWith("#")) {
                val url = line
                if (url.startsWith("http")) {
                    channels.add(
                        Channel(
                            name = name.ifEmpty { url.substringAfterLast('/') },
                            url = url,
                            logoUrl = logo?.takeIf { it.isNotBlank() },
                            group = group?.takeIf { it.isNotBlank() }
                        )
                    )
                }
                name = ""
                logo = null
                group = null
            }
        }
        return channels
    }

    private fun extractAttr(line: String, attr: String): String? {
        val key = "$attr=\""
        val start = line.indexOf(key)
        if (start == -1) return null
        val valueStart = start + key.length
        val end = line.indexOf('"', valueStart)
        if (end == -1) return null
        return line.substring(valueStart, end)
    }
}
