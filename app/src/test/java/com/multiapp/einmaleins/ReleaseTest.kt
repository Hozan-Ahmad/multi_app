package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReleaseTest {
    @Test
    fun parsesTagAndApkAsset() {
        val json = """
            {"tag_name":"v12","assets":[
              {"name":"notes.txt","browser_download_url":"https://x/notes.txt"},
              {"name":"einmaleins-held.apk","browser_download_url":"https://x/einmaleins-held.apk"}]}
        """.trimIndent()
        assertEquals(Release(12, "https://x/einmaleins-held.apk"), Release.parse(json))
    }

    @Test
    fun ignoresReleaseWithoutApk() {
        assertNull(Release.parse("""{"tag_name":"v3","assets":[]}"""))
    }
}
