/**
 * Listener: Send a notification e-mail when a new Jira issue is created.
 *
 * How to use:
 *  1. In ScriptRunner → Listeners, create a new Listener.
 *  2. Set the event to "Issue Created".
 *  3. Paste this script into the script body.
 *  4. Adjust the RECIPIENT_EMAIL and, optionally, the email body below.
 */

// ── Configuration ────────────────────────────────────────────────────────────
def RECIPIENT_EMAIL = "team@example.com"   // Address that receives the notification
// cambio cualquiera
// ─────────────────────────────────────────────────────────────────────────────

import com.atlassian.jira.component.ComponentAccessor
import com.atlassian.jira.event.issue.IssueEvent
import com.atlassian.mail.Email
import com.atlassian.mail.server.MailServerManager

// The event is injected automatically by ScriptRunner as `event`
IssueEvent issueEvent = event as IssueEvent
def issue    = issueEvent.issue
def reporter = issue.reporter?.displayName ?: "Unknown"

// Build the e-mail
def subject = "[Jira] New issue created: ${issue.key} – ${issue.summary}"
def body    = """\
A new Jira issue has been created.

Key     : ${issue.key}
Summary : ${issue.summary}
Type    : ${issue.issueType?.name}
Priority: ${issue.priority?.name}
Reporter: ${reporter}
URL     : ${ComponentAccessor.applicationProperties.getString('jira.baseurl')}/browse/${issue.key}
""".stripIndent()

// Send via the configured SMTP mail server
def mailServerManager = ComponentAccessor.getComponent(MailServerManager)
def smtpServer        = mailServerManager.defaultSMTPMailServer

if (smtpServer) {
    def email = new Email(RECIPIENT_EMAIL)
    email.subject = subject
    email.body    = body
    smtpServer.send(email)
    log.info("Notification sent to ${RECIPIENT_EMAIL} for issue ${issue.key}")
} else {
    log.warn("No SMTP mail server configured – notification not sent for ${issue.key}")
}
