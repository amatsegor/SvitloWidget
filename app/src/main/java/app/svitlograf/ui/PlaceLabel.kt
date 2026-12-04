package app.svitlograf.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import app.svitlograf.R
import app.svitlograf.model.Place

/**
 * The place's name, or "Address N" while it has none. Not [Place.displayName]: stringResource
 * follows the in-app language switch, which MainActivity applies as a configuration change without
 * recreating.
 */
@Composable
fun Place.label(): String = name.ifBlank { stringResource(R.string.place_default, id) }
