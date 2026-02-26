/**
 * Behaviour: Hide a custom field when the priority is "Low".
 *
 * How to use:
 *  1. In ScriptRunner → Behaviours, create a new Behaviour and attach it to
 *     the relevant project(s) and screen(s).
 *  2. Add a "Priority" field change listener script and paste this code.
 *  3. Adjust CUSTOM_FIELD_NAME and HIDDEN_PRIORITY to match your instance.
 */

// ── Configuration ────────────────────────────────────────────────────────────
def CUSTOM_FIELD_NAME = "Escalation Reason"  // Name of the field to show/hide
def HIDDEN_PRIORITY   = "Low"                // Priority value that hides the field
// ─────────────────────────────────────────────────────────────────────────────

import com.onresolve.jira.groovy.user.FormField

FormField priorityField = getFieldByName("Priority")
FormField customField   = getFieldByName(CUSTOM_FIELD_NAME)

def selectedPriority = priorityField.getValue()?.toString()

if (selectedPriority == HIDDEN_PRIORITY) {
    customField.setHidden(true)
    customField.setRequired(false)
    customField.setFormValue(null)   // clear any previously entered value
} else {
    customField.setHidden(false)
}
