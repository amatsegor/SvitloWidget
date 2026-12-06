package app.svitlograf.ui.island

import app.svitlograf.ui.component.TextInputConfig
import app.svitlograf.ui.component.TextInputFocus

/** How a [ButtonItem] looks. */
enum class ButtonRole { Filled, Tonal, Text, Destructive, Attention }

/** How a [ButtonRowSpec] arranges its items. */
enum class ButtonRowLayout {
    /** Side by side, wrapping onto more lines. */
    Flow,

    /** Half the width each; a single item still takes half. */
    Halves,

    /** One item at the full width. */
    Fill,

    /** One below the other. */
    Stack,
}

/** One button; [symbol] is an SF Symbol name such as "plus", or null. */
class ButtonItem(
    val label: String,
    val role: ButtonRole,
    val symbol: String? = null,
    val enabled: Boolean = true,
    val onClick: () -> Unit,
)

/** A row, or a stack, of buttons in one native view. */
class ButtonRowSpec(val items: List<ButtonItem>, val layout: ButtonRowLayout)

/** A title and subtitle with a switch. */
class ToggleRowSpec(
    val title: String,
    val subtitle: String,
    val checked: Boolean,
    val onChange: (Boolean) -> Unit,
)

/** A single-line text field; [focus] says when the native field takes focus. */
class TextInputSpec(
    val value: String,
    val config: TextInputConfig,
    val focus: TextInputFocus,
    val onValueChange: (String) -> Unit,
)

/** A labelled menu of [options] showing [valueText]. */
class MenuPickerSpec(
    val label: String,
    val valueText: String,
    val options: List<String>,
    val selectedIndex: Int,
    val enabled: Boolean,
    val onSelect: (Int) -> Unit,
)

/** Equal-width segments, one of them selected. */
class SegmentedPickerSpec(
    val labels: List<String>,
    val selectedIndex: Int,
    val onSelect: (Int) -> Unit,
)

/** A horizontal selector of places and, with an [addLabel], an add button. */
class PlaceSelectorSpec(
    val labels: List<String>,
    val ids: List<Int>,
    val selectedId: Int,
    val addLabel: String?,
    val onSelect: (Int) -> Unit,
    val onAdd: () -> Unit,
)

/** Wrapping single-choice chips; tapping the selected one again selects null. */
class ChoiceChipsSpec(
    val options: List<String>,
    val selected: String?,
    val onSelect: (String?) -> Unit,
)
