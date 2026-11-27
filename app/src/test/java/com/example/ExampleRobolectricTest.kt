package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.i18n.AppLanguage
import com.example.i18n.stringsFor
import com.example.model.EcosystemCatalog
import com.example.model.ModuleProgressStatus
import com.example.model.ModuleStatusOverride
import com.example.model.UniorgexDivision
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name matches UNIORGEX`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("UNIORGEX", appName)
    }

    @Test
    fun `ecosystem registry contains 84 modules across 4 divisions`() {
        val modules = EcosystemCatalog.allModules
        assertEquals(84, modules.size)
        assertEquals(10, modules.count { it.division == UniorgexDivision.CORE })
        assertEquals(24, modules.count { it.division == UniorgexDivision.BUSINESS })
        assertEquals(24, EcosystemCatalog.businessModuleCodes.size)
        assertEquals(26, modules.count { it.division == UniorgexDivision.COMMERCE })
        assertEquals(24, modules.count { it.division == UniorgexDivision.CONTROL_CENTER })
    }

    @Test
    fun `module status overrides resolve dynamically`() {
        val resolved = EcosystemCatalog.resolveModules(
            mapOf(
                "BIZ-01" to ModuleStatusOverride(
                    id = "BIZ-01",
                    moduleId = "BIZ-01",
                    status = "IN_DEVELOPMENT",
                    builtScreens = 5L
                )
            )
        )
        val biz01 = resolved.first { it.id == "BIZ-01" }
        assertEquals(ModuleProgressStatus.IN_DEVELOPMENT, biz01.status)
        assertEquals(5, biz01.builtScreens)
    }

    @Test
    fun `bilingual strings resolve properly for FR and EN`() {
        val fr = stringsFor(AppLanguage.FR)
        val en = stringsFor(AppLanguage.EN)
        assertEquals("UNIORGEX", fr.brandName)
        assertEquals("INTELLIGENCE. CONTROL. EVOLUTION.", fr.slogan)
        assertTrue(fr.navCatalogs != en.navCatalogs)
    }
}
