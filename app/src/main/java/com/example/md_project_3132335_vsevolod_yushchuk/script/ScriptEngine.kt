package com.example.md_project_3132335_vsevolod_yushchuk.script

import android.content.Context
import java.io.BufferedReader

class ScriptEngine(
    private val context: Context,
    fileName: String
) {

    private val events = mutableListOf<ScriptEvent>()

    private var currentIndex = 0

    init {
        loadScript(fileName)
    }

    fun next(): ScriptEvent? {

        if (currentIndex >= events.size)
            return null

        return events[currentIndex++]
    }

    fun reset() {
        currentIndex = 0
    }

    fun loadScript(fileName: String) {

        events.clear()
        currentIndex = 0

        val reader: BufferedReader =
            context.assets.open(fileName).bufferedReader()

        while (true) {

            val line = reader.readLine()?.trim() ?: break

            if (line.isBlank())
                continue

            if (line.startsWith("//"))
                continue

            if (line == "#choice") {

                val options = mutableListOf<ScriptEvent.ChoiceOption>()

                while (true) {

                    val optionLine = reader.readLine()?.trim() ?: break

                    if (optionLine == "#endchoice")
                        break

                    val parts = optionLine.split("|", limit = 2)

                    if (parts.size == 2) {

                        options.add(
                            ScriptEvent.ChoiceOption(
                                text = parts[0].trim(),
                                nextScript = parts[1].trim()
                            )
                        )
                    }
                }

                events.add(
                    ScriptEvent.Choice(
                        question = "",
                        options = options
                    )
                )

                continue
            }

            parseLine(line)?.let {
                events.add(it)
            }
        }

        reader.close()
    }

    private fun parseLine(line: String): ScriptEvent? {

        return when {

            line.startsWith("#sprite ") -> {

                val sprite = line.removePrefix("#sprite ").trim()

                ScriptEvent.ChangeSprite(sprite)
            }

            line.startsWith("#background ") -> {

                ScriptEvent.ChangeBackground(
                    line.removePrefix("#background ").trim()
                )
            }

            line.startsWith("#music ") -> {

                ScriptEvent.PlayMusic(
                    line.removePrefix("#music ").trim()
                )
            }

            line == "#stopmusic" -> {

                ScriptEvent.StopMusic
            }

            line == "#wait_shake" -> {

                ScriptEvent.WaitForShake
            }

            ":" in line -> {

                val parts = line.split(":", limit = 2)

                ScriptEvent.Dialogue(
                    speaker = parts[0].trim(),
                    text = parts[1].trim()
                )
            }

            else -> {

                ScriptEvent.Unknown(line)
            }
        }
    }
}