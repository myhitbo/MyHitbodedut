package com.myhitbodedut

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class FondPhotoTest {

    @Test
    fun `le ciel dessine par defaut, et pour une cle inconnue`() {
        assertEquals(FondPhoto.Photo.CIEL, FondPhoto.Photo.parse(null))
        assertEquals(FondPhoto.Photo.CIEL, FondPhoto.Photo.parse("photo_retiree"))
        FondPhoto.Photo.values().forEach { assertEquals(it, FondPhoto.Photo.parse(it.cle)) }
    }

    @Test
    fun `chaque photo a son image, legere`() {
        FondPhoto.Photo.values().filter { it != FondPhoto.Photo.CIEL }.forEach { photo ->
            val image = File("src/main/res/drawable-nodpi/fond_${photo.cle}.webp")
            assertTrue("$image manque", image.exists())
            assertTrue("$image dépasse 200 Ko", image.length() < 200_000)
        }
    }
}
