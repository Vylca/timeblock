package app.timeblock

import app.timeblock.ui.IconCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class IconCatalogTest {
    private fun key(title: String) = IconCatalog.suggest(title)?.key

    @Test fun english() {
        assertEquals("gym", key("Gym"))
        assertEquals("gym", key("Leg day workout"))
        assertEquals("run", key("Morning running"))
        assertEquals("read", key("Read 20 pages"))
        assertEquals("meeting", key("Team meeting"))
        assertEquals("clean", key("Do the dishes"))
        assertEquals("sleep", key("Bedtime"))
        assertEquals("wake", key("Morning"))
        assertEquals("work", key("Deep work"))
        assertEquals("gym", key("Gym session"))
    }

    @Test fun french() {
        assertEquals("gym", key("Séance de musculation"))
        assertEquals("shopping", key("Courses Migros"))
        assertEquals("clean", key("Ménage"))
        assertEquals("doctor", key("RDV dentiste"))
    }

    @Test fun noMatch() {
        assertNull(key(""))
        assertNull(key("Xyzzy"))
    }

    @Test fun keysUnique() {
        assertEquals(IconCatalog.entries.size, IconCatalog.entries.map { it.key }.toSet().size)
    }
}
