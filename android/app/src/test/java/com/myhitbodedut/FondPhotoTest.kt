package com.myhitbodedut

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class FondPhotoTest {

    @Test
    fun `au hasard par defaut, et pour une cle inconnue`() {
        assertEquals(FondPhoto.Photo.HASARD, FondPhoto.Photo.parse(null))
        assertEquals(FondPhoto.Photo.HASARD, FondPhoto.Photo.parse("photo_retiree"))
        FondPhoto.Photo.values().forEach { assertEquals(it, FondPhoto.Photo.parse(it.cle)) }
    }

    @Test
    fun `chaque photo a son image, legere`() {
        FondPhoto.Photo.PHOTOS.forEach { photo ->
            val image = File("src/main/res/drawable-nodpi/fond_${photo.cle}.webp")
            assertTrue("$image manque", image.exists())
            assertTrue("$image dépasse 200 Ko", image.length() < 200_000)
        }
    }

    @Test
    fun `le hasard ne tire que de vraies photos, et toutes les autres ont une image`() {
        assertTrue(FondPhoto.Photo.PHOTOS.size >= 20)
        assertEquals(setOf(FondPhoto.Photo.HASARD, FondPhoto.Photo.CIEL), FondPhoto.Photo.values().toSet() - FondPhoto.Photo.PHOTOS.toSet())
    }

    @Test
    fun `toutes les photos ensemble restent sous 3 Mo`() {
        val total = FondPhoto.Photo.PHOTOS.sumOf { File("src/main/res/drawable-nodpi/fond_${it.cle}.webp").length() }
        assertTrue("$total octets", total < 3_000_000)
    }
}
