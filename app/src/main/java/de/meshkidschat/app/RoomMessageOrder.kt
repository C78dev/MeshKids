package de.meshkidschat.app

/**
 * Sortierschlüssel (Sekunden) eines Chat-Eintrags im Roomserver-Chat: der Zeitstempel des Beitrags
 * laut Roomserver (`senderTimestampSec`); eigene Nachrichten und ältere Einträge ohne diesen Wert
 * verwenden die lokale Sende- bzw. Empfangszeit.
 */
fun roomSortKeySec(message: ChatMessage): Long =
    message.senderTimestampSec ?: (message.timestamp / 1000L)

/**
 * Bringt die Nachrichten eines Roomserver-Chats in die Reihenfolge, in der sie auf dem Roomserver liegen.
 * Bereits früher abgerufene Beiträge (lokal gespeichert) und neu abgerufene werden so zusammengeführt.
 * Bei gleichem Zeitstempel bleibt die Eingangsreihenfolge erhalten (stabile Sortierung).
 */
fun orderRoomMessages(messages: List<ChatMessage>): List<ChatMessage> =
    messages.sortedBy { roomSortKeySec(it) }
