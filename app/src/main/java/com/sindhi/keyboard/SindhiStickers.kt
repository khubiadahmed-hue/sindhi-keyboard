package com.sindhi.keyboard

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import java.io.File
import java.io.FileOutputStream

data class SindhiSticker(
    val id: String,
    val title: String,
    val emoji: String,
    val bgColorHex: String,
    val fallbackText: String
)

data class EmojiCategory(
    val icon: String,
    val name: String,
    val emojis: List<String>
)

object SindhiStickers {

    val STICKERS: List<SindhiSticker> = listOf(
        SindhiSticker("assalam", "اسلام عليڪم", "🤲", "#006D5B", "🤲 اسلام عليڪم"),
        SindhiSticker("walaikum", "وعليڪم اسلام", "💚", "#047857", "💚 وعليڪم اسلام"),
        SindhiSticker("jiye_sindh", "جيءَ سنڌ", "❤️", "#B91C1C", "❤️ جيءَ سنڌ ❤️"),
        SindhiSticker("meharbani", "مهرباني", "🙏", "#1D4ED8", "🙏 مهرباني"),
        SindhiSticker("theek_aahe", "ٺيڪ آهي", "👍", "#0F766E", "👍 ٺيڪ آهي"),
        SindhiSticker("mubarak", "مبارڪون", "🎉", "#B45309", "🎉 مبارڪون 🎊"),
        SindhiSticker("subah", "صبح بخير", "☀️", "#D97706", "☀️ صبح بخير"),
        SindhiSticker("shab", "شب بخير", "🌙", "#312E81", "🌙 شب بخير ⭐"),
        SindhiSticker("khush", "خوش آمديد", "💐", "#7C3AED", "💐 خوش آمديد"),
        SindhiSticker("allah_hafiz", "الله حافظ", "👋", "#0369A1", "👋 الله حافظ"),
        SindhiSticker("cha_haal", "ڇا حال آهي؟", "😊", "#BE185D", "😊 ڇا حال آهي؟"),
        SindhiSticker("shukriyo", "توهان جو شڪريو", "🌹", "#9D174D", "🌹 توهان جو شڪريو")
    )

    val EMOJI_CATEGORIES: List<EmojiCategory> = listOf(
        EmojiCategory(
            icon = "😀",
            name = "Smileys",
            emojis = listOf(
                "😀", "😃", "😄", "😁", "😆", "😅", "🤣", "😂",
                "🙂", "🙃", "🫠", "😉", "😊", "😇", "🥰", "😍",
                "🤩", "😘", "😗", "☺️", "😚", "😙", "🥲", "😋",
                "😛", "😜", "🤪", "😝", "🤑", "🤗", "🤭", "🫢",
                "🫣", "🤫", "🤔", "🫡", "🤐", "🤨", "😐", "😑",
                "😶", "🫥", "😏", "😒", "🙄", "😬", "😮‍💨", "🤥",
                "😌", "😔", "😪", "🤤", "😴", "😷", "🤒", "🤕",
                "🤢", "🤮", "🤧", "🥵", "🥶", "🥴", "😵", "😵‍💫",
                "🤯", "🤠", "🥳", "🥸", "😎", "🤓", "🧐", "😕",
                "🫤", "😟", "🙁", "☹️", "😮", "😯", "😲", "😳",
                "🥺", "🥹", "😦", "😧", "😨", "😰", "😥", "😢",
                "😭", "😱", "😖", "😣", "😞", "😓", "😩", "😫",
                "🥱", "😤", "😡", "😠", "🤬", "😈", "👿", "💀",
                "☠️", "💩", "🤡", "👹", "👺", "👻", "👽", "👾",
                "🤖", "😺", "😸", "😹", "😻", "😼", "😽", "🙀"
            )
        ),
        EmojiCategory(
            icon = "👍",
            name = "Gestures",
            emojis = listOf(
                "👋", "🤚", "🖐️", "✋", "🖖", "🫱", "🫲", "🫳",
                "🫴", "👌", "🤌", "🤏", "✌️", "🤞", "🫰", "🤟",
                "🤘", "🤙", "👈", "👉", "👆", "🖕", "👇", "☝️",
                "🫵", "👍", "👎", "✊", "👊", "🤛", "🤜", "👏",
                "🙌", "🫶", "👐", "🤲", "🤝", "🙏", "✍️", "💅",
                "🤳", "💪", "🦾", "🦵", "🦶", "👂", "👃", "🧠",
                "🫀", "🫁", "🦷", "🦴", "👀", "👁️", "👅", "👄",
                "👶", "🧒", "👦", "👧", "🧑", "👨", "👩", "🧓",
                "👴", "👵", "🧕", "👳‍♂️", "👳‍♀️", "🧔", "👮", "👷"
            )
        ),
        EmojiCategory(
            icon = "❤️",
            name = "Hearts",
            emojis = listOf(
                "❤️", "🩷", "🧡", "💛", "💚", "💙", "🩵", "💜",
                "🤎", "🖤", "🩶", "🤍", "💔", "❤️‍🔥", "❤️‍🩹", "❣️",
                "💕", "💞", "💓", "💗", "💖", "💘", "💝", "💟",
                "💋", "💌", "💐", "🌹", "🥀", "🌺", "🌸", "🌼",
                "🌻", "🌷", "🪷", "✨", "⭐", "🌟", "💫", "🔥",
                "💥", "💯", "💢", "💦", "💨", "🕳️", "💬", "👁️‍🗨️"
            )
        ),
        EmojiCategory(
            icon = "🌿",
            name = "Nature",
            emojis = listOf(
                "🐶", "🐱", "🐭", "🐹", "🐰", "🦊", "🐻", "🐼",
                "🐻‍❄️", "🐨", "🐯", "🦁", "🐮", "🐷", "🐸", "🐵",
                "🙈", "🙉", "🙊", "🐔", "🐧", "🐦", "🐤", "🦆",
                "🦅", "🦉", "🦇", "🐺", "🐗", "🐴", "🦄", "🐝",
                "🦋", "🐌", "🐞", "🐜", "🐢", "🐍", "🦎", "🐙",
                "🐬", "🐳", "🐋", "🦈", "🐊", "🐘", "🦒", "🐪",
                "🐫", "🐎", "🐐", "🐑", "🐕", "🐈", "🐓", "🦚",
                "🌲", "🌳", "🌴", "🌱", "🌿", "☘️", "🍀", "🍁",
                "🍂", "🍃", "🌾", "🌵", "☀️", "🌤️", "⛅", "🌧️",
                "⛈️", "🌩️", "🌨️", "❄️", "🌈", "🌊", "💧", "🌙"
            )
        ),
        EmojiCategory(
            icon = "🍎",
            name = "Food",
            emojis = listOf(
                "🍏", "🍎", "🍐", "🍊", "🍋", "🍌", "🍉", "🍇",
                "🍓", "🫐", "🍈", "🍒", "🍑", "🥭", "🍍", "🥥",
                "🥝", "🍅", "🍆", "🥑", "🥦", "🥬", "🥒", "🌶️",
                "🌽", "🥕", "🧄", "🧅", "🥔", "🍠", "🥐", "🍞",
                "🥖", "🧀", "🥚", "🍳", "🥞", "🧇", "🍗", "🍖",
                "🌭", "🍔", "🍟", "🍕", "🥪", "🌮", "🌯", "🥗",
                "🍲", "🍛", "🍜", "🍝", "🍚", "🍨", "🍧", "🍦",
                "🍰", "🎂", "🧁", "🍫", "🍬", "🍭", "🍯", "☕",
                "🍵", "🧃", "🥤", "🧋", "🥛", "🫖", "🍽️", "🥄"
            )
        ),
        EmojiCategory(
            icon = "🎉",
            name = "Objects",
            emojis = listOf(
                "🎉", "🎊", "🎈", "🎁", "🎀", "🏆", "🥇", "🥈",
                "🥉", "⚽", "🏏", "🏀", "🏈", "🎾", "🏐", "🎮",
                "🎯", "🎲", "🎵", "🎶", "🎤", "🎧", "🎸", "🥁",
                "📱", "💻", "⌨️", "🖥️", "🖨️", "📷", "📸", "🎥",
                "📺", "📻", "⏰", "⌚", "💡", "🔦", "🔋", "🔌",
                "💰", "💵", "💳", "💎", "🔑", "🔒", "🔓", "🔨",
                "✏️", "🖊️", "📝", "📖", "📚", "📅", "📌", "📎",
                "🚗", "🚕", "🚌", "🚑", "🚒", "🚓", "🚲", "🏍️",
                "✈️", "🚀", "🚂", "🚢", "🏠", "🕌", "🕋", "🏥"
            )
        ),
        EmojiCategory(
            icon = "🇵🇰",
            name = "Symbols",
            emojis = listOf(
                "🇵🇰", "🇸🇦", "🇦🇪", "🇹🇷", "🇬🇧", "🇺🇸", "🇨🇦", "🇦🇺",
                "☪️", "☮️", "♾️", "✅", "☑️", "✔️", "❌", "❎",
                "➕", "➖", "➗", "✖️", "❗", "❓", "❕", "❔",
                "‼️", "⁉️", "🔴", "🟠", "🟡", "🟢", "🔵", "🟣",
                "⚫", "⚪", "🟤", "🔺", "🔻", "🔶", "🔷", "🔸",
                "🔹", "▪️", "▫️", "🔔", "🔕", "📢", "📣", "♻️"
            )
        )
    )

    val POPULAR_EMOJIS: List<String> = EMOJI_CATEGORIES.flatMap { it.emojis }

    fun getOrCreateStickerPng(context: Context, sticker: SindhiSticker): File {
        val dir = File(context.cacheDir, "stickers").apply { mkdirs() }
        val file = File(dir, "${sticker.id}.png")
        if (file.exists() && file.length() > 0L) {
            return file
        }

        val width = 512
        val height = 220
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor(sticker.bgColorHex)
            style = Paint.Style.FILL
        }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(180, 255, 255, 255)
            style = Paint.Style.STROKE
            strokeWidth = 8f
        }
        val rect = RectF(10f, 10f, width - 10f, height - 10f)
        canvas.drawRoundRect(rect, 44f, 44f, bgPaint)
        canvas.drawRoundRect(rect, 44f, 44f, borderPaint)

        val emojiPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 54f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(sticker.emoji, width / 2f, 78f, emojiPaint)

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 56f
            typeface = Typeface.DEFAULT_BOLD
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(sticker.title, width / 2f, 162f, textPaint)

        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        bitmap.recycle()
        return file
    }
}
