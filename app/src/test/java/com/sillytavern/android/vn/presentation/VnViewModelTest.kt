package com.sillytavern.android.vn.presentation

import com.sillytavern.android.vn.domain.model.Background
import com.sillytavern.android.vn.domain.model.BackgroundTransition
import com.sillytavern.android.vn.domain.model.CharacterSprite
import com.sillytavern.android.vn.domain.model.Dialogue
import com.sillytavern.android.vn.domain.model.SpritePosition
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class VnViewModelTest {
    private lateinit var viewModel: VnViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel = VnViewModel()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createTestDialogue(
        id: Long = 1,
        characterName: String = "TestChar",
        text: String = "Hello",
        background: Background? = null,
        sprites: List<CharacterSprite> = emptyList()
    ) = Dialogue(
        id = id,
        characterName = characterName,
        text = text,
        background = background,
        sprites = sprites
    )

    private fun createTestSprite(
        characterId: Long = 1,
        name: String = "Sprite",
        imageUrl: String = "http://example.com/sprite.png",
        position: SpritePosition = SpritePosition.CENTER
    ) = CharacterSprite(
        characterId = characterId,
        name = name,
        imageUrl = imageUrl,
        position = position
    )

    private fun createTestBackground(
        name: String = "BG",
        imageUrl: String = "http://example.com/bg.png",
        transition: BackgroundTransition = BackgroundTransition.FADE
    ) = Background(
        name = name,
        imageUrl = imageUrl,
        transition = transition
    )

    @Test
    fun `loadDialogues should set first dialogue as current`() {
        val dialogues = listOf(
            createTestDialogue(id = 1, text = "First"),
            createTestDialogue(id = 2, text = "Second")
        )

        viewModel.loadDialogues(dialogues)

        assertNotNull(viewModel.currentDialogue.value)
        assertEquals("First", viewModel.currentDialogue.value?.text)
        assertEquals(0, viewModel.dialogueIndex.value)
    }

    @Test
    fun `loadDialogues should update sprites from first dialogue`() {
        val sprites = listOf(createTestSprite(name = "Hero"))
        val dialogues = listOf(createTestDialogue(sprites = sprites))

        viewModel.loadDialogues(dialogues)

        assertEquals(1, viewModel.sprites.value.size)
        assertEquals("Hero", viewModel.sprites.value[0].name)
    }

    @Test
    fun `loadDialogues should update background from first dialogue`() {
        val bg = createTestBackground(name = "Castle")
        val dialogues = listOf(createTestDialogue(background = bg))

        viewModel.loadDialogues(dialogues)

        assertNotNull(viewModel.background.value)
        assertEquals("Castle", viewModel.background.value?.name)
    }

    @Test
    fun `loadDialogues with empty list should not set dialogue`() {
        viewModel.loadDialogues(emptyList())

        assertNull(viewModel.currentDialogue.value)
        assertEquals(0, viewModel.dialogueIndex.value)
    }

    @Test
    fun `loadDialogues should clear previous dialogues`() {
        val first = listOf(createTestDialogue(id = 1, text = "First"))
        val second = listOf(createTestDialogue(id = 2, text = "Second"))

        viewModel.loadDialogues(first)
        viewModel.loadDialogues(second)

        assertEquals("Second", viewModel.currentDialogue.value?.text)
        assertEquals(0, viewModel.dialogueIndex.value)
    }

    @Test
    fun `nextDialogue should advance to next dialogue`() {
        val dialogues = listOf(
            createTestDialogue(id = 1, text = "First"),
            createTestDialogue(id = 2, text = "Second"),
            createTestDialogue(id = 3, text = "Third")
        )
        viewModel.loadDialogues(dialogues)

        viewModel.nextDialogue()

        assertEquals(1, viewModel.dialogueIndex.value)
        assertEquals("Second", viewModel.currentDialogue.value?.text)
    }

    @Test
    fun `nextDialogue should not advance past last dialogue`() {
        val dialogues = listOf(createTestDialogue(id = 1, text = "Only"))
        viewModel.loadDialogues(dialogues)

        viewModel.nextDialogue()

        assertEquals(0, viewModel.dialogueIndex.value)
        assertEquals("Only", viewModel.currentDialogue.value?.text)
    }

    @Test
    fun `nextDialogue should update sprites and background`() {
        val sprite1 = createTestSprite(name = "Sprite1")
        val sprite2 = createTestSprite(name = "Sprite2")
        val bg1 = createTestBackground(name = "BG1")
        val bg2 = createTestBackground(name = "BG2")
        val dialogues = listOf(
            createTestDialogue(sprites = listOf(sprite1), background = bg1),
            createTestDialogue(sprites = listOf(sprite2), background = bg2)
        )
        viewModel.loadDialogues(dialogues)

        viewModel.nextDialogue()

        assertEquals("Sprite2", viewModel.sprites.value[0].name)
        assertEquals("BG2", viewModel.background.value?.name)
    }

    @Test
    fun `previousDialogue should go back to previous dialogue`() {
        val dialogues = listOf(
            createTestDialogue(id = 1, text = "First"),
            createTestDialogue(id = 2, text = "Second")
        )
        viewModel.loadDialogues(dialogues)
        viewModel.nextDialogue()

        viewModel.previousDialogue()

        assertEquals(0, viewModel.dialogueIndex.value)
        assertEquals("First", viewModel.currentDialogue.value?.text)
    }

    @Test
    fun `previousDialogue should not go below zero`() {
        val dialogues = listOf(createTestDialogue(id = 1, text = "Only"))
        viewModel.loadDialogues(dialogues)

        viewModel.previousDialogue()

        assertEquals(0, viewModel.dialogueIndex.value)
        assertEquals("Only", viewModel.currentDialogue.value?.text)
    }

    @Test
    fun `toggleBgm should toggle state`() {
        assertEquals(false, viewModel.isBgmPlaying.value)

        viewModel.toggleBgm()
        assertEquals(true, viewModel.isBgmPlaying.value)

        viewModel.toggleBgm()
        assertEquals(false, viewModel.isBgmPlaying.value)
    }

    @Test
    fun `dialogueIndex should track current position correctly`() {
        val dialogues = listOf(
            createTestDialogue(id = 1, text = "First"),
            createTestDialogue(id = 2, text = "Second"),
            createTestDialogue(id = 3, text = "Third")
        )
        viewModel.loadDialogues(dialogues)

        assertEquals(0, viewModel.dialogueIndex.value)

        viewModel.nextDialogue()
        assertEquals(1, viewModel.dialogueIndex.value)

        viewModel.nextDialogue()
        assertEquals(2, viewModel.dialogueIndex.value)

        viewModel.previousDialogue()
        assertEquals(1, viewModel.dialogueIndex.value)
    }

    @Test
    fun `background should not change when next dialogue has null background`() {
        val bg = createTestBackground(name = "BG1")
        val dialogues = listOf(
            createTestDialogue(background = bg),
            createTestDialogue(background = null)
        )
        viewModel.loadDialogues(dialogues)

        viewModel.nextDialogue()

        assertEquals("BG1", viewModel.background.value?.name)
    }
}
