package com.pulse.shared.backup

import com.pulse.shared.constants.ArtistNameAliasesJsonKey
import com.pulse.shared.settings.ArtistNameAliases
import com.pulse.shared.settings.PortableSetting
import com.pulse.shared.settings.PortableSettings
import com.pulse.shared.settings.SettingType
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

fun PortableSettings?.withLegacyArtistNameAliases(serialized: String): PortableSettings {
    val aliases = ArtistNameAliases.deserialize(serialized)
    val settings = this ?: PortableSettings(entries = emptyList())
    return settings.copy(
        entries =
            settings.entries.filterNot { it.key == ArtistNameAliasesJsonKey } +
                PortableSetting(ArtistNameAliasesJsonKey, SettingType.STRING, Json.encodeToString(aliases)),
    )
}
