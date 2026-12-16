package com.example.md_project_3132335_vsevolod_yushchuk.script

sealed class ScriptEvent {

    data class Dialogue(
        val speaker: String,
        val text: String
    ) : ScriptEvent()

    data class ChangeSprite(
        val spriteName: String
    ) : ScriptEvent()

    data class ChangeBackground(
        val backgroundName: String
    ) : ScriptEvent()

    data class PlayMusic(
        val musicName: String
    ) : ScriptEvent()

    object StopMusic : ScriptEvent()

    object WaitForShake : ScriptEvent()

    data class Unknown(
        val line: String
    ) : ScriptEvent()

    data class Choice(
        val question: String,
        val options: List<ChoiceOption>
    ) : ScriptEvent()

    data class ChoiceOption(
        val text: String,
        val nextScript: String
    )
}