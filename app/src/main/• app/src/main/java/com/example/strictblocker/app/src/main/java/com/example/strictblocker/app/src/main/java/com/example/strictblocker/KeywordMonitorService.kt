package com.example.strictblocker

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class KeywordMonitorService : AccessibilityService() {

    private val blockedKeywords = listOf(
        "porn", "xxx", "xnxx", "xvideos", "pornhub", "xhamster",
        "redtube", "youporn", "hentai", "nsfw", "sexvideo", "brazzers",
        "onlyfans", "chaturbate", "rule34", "nude", "adultvideo"
    )

    private var lastTriggerTime = 0L

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val rootNode = rootInActiveWindow ?: return
        val pkgName = event?.packageName?.toString() ?: ""

        // Ignore our own blocker app
        if (pkgName == packageName) return

        // Check URL bar / typed text in browsers
        if (containsBlockedKeyword(rootNode)) {
            val now = System.currentTimeMillis()
            if (now - lastTriggerTime > 2000) {
                lastTriggerTime = now
                performGlobalAction(GLOBAL_ACTION_HOME)
                val intent = Intent(this, MotivationActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                }
                startActivity(intent)
            }
        }
    }

    private fun containsBlockedKeyword(node: AccessibilityNodeInfo?): Boolean {
        if (node == null) return false

        val text = node.text?.toString()?.lowercase()?.replace(" ", "") ?: ""
        if (text.isNotEmpty() && blockedKeywords.any { text.contains(it) }) {
            return true
        }

        for (i in 0 until node.childCount) {
            if (containsBlockedKeyword(node.getChild(i))) {
                return true
            }
        }
        return false
    }

    override fun onInterrupt() {}
}
