package de.meshkidschat.app

import org.junit.Assert.assertEquals
import org.junit.Test

class RoomMessageOrderTest {
    private fun post(text: String, senderSec: Long?, localMs: Long = 0L, fromMe: Boolean = false) = ChatMessage(
        targetId = "room", senderName = "Anna", text = text, isFromMe = fromMe,
        deliveryStatus = DeliveryStatus.DELIVERED, timestamp = localMs, senderTimestampSec = senderSec
    )

    @Test fun beitraegeWerdenNachServerZeitgestempelSortiert() {
        // Der Server liefert später einen älteren Beitrag nach: er gehört trotzdem nach vorn
        val arrived = listOf(post("neu", 1_700_000_300), post("alt", 1_700_000_100), post("mitte", 1_700_000_200))
        assertEquals(listOf("alt", "mitte", "neu"), orderRoomMessages(arrived).map { it.text })
    }

    @Test fun eigeneNachrichtenNutzenDieLokaleZeit() {
        val mine = post("meine", null, localMs = 1_700_000_150_000L, fromMe = true)
        val list = listOf(post("a", 1_700_000_100), post("b", 1_700_000_200), mine)
        assertEquals(listOf("a", "meine", "b"), orderRoomMessages(list).map { it.text })
    }

    @Test fun gleicherZeitstempelBleibtInEingangsreihenfolge() {
        val list = listOf(post("1", 1_700_000_100), post("2", 1_700_000_100), post("3", 1_700_000_100))
        assertEquals(listOf("1", "2", "3"), orderRoomMessages(list).map { it.text })
    }

    @Test fun aeltereLokaleEintraegeOhneServerZeitWerdenEingeordnet() {
        val old = post("lokal", null, localMs = 1_700_000_050_000L)
        val list = listOf(post("vomServer", 1_700_000_100), old)
        assertEquals(listOf("lokal", "vomServer"), orderRoomMessages(list).map { it.text })
    }

    @Test fun leereListeBleibtLeer() {
        assertEquals(emptyList<ChatMessage>(), orderRoomMessages(emptyList()))
    }
}
