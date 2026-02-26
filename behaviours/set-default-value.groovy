/**
 * Behaviour: Pre-populate a custom field with a default value when the
 * create/edit screen is first loaded (Initialiser script).
 *
 * How to use:
 *  1. In ScriptRunner → Behaviours, create a new Behaviour and attach it to
 *     the relevant project(s) and screen(s).
 *  2. Add an "Initialiser" script and paste this code.
 *  3. Adjust CUSTOM_FIELD_NAME and DEFAULT_VALUE to match your instance.
 */

// ── Configuration ────────────────────────────────────────────────────────────
def CUSTOM_FIELD_NAME = "Team"          // Name of the custom field
def DEFAULT_VALUE     = "Platform"     // Value to set when the field is empty
// ─────────────────────────────────────────────────────────────────────────────

import com.onresolve.jira.groovy.user.FormField

FormField customField = getFieldByName(CUSTOM_FIELD_NAME)

// Only set the default when the field has no value yet (e.g. on the Create screen)
if (!customField.getValue()) {
    customField.setFormValue(DEFAULT_VALUE)
}
