package com.clearscreen.app.service

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.clearscreen.app.data.AdEventStore
import java.util.Locale

class AdAccessibilityService : AccessibilityService() {
    private val adContext = listOf(
        "广告", "赞助内容", "推广", "advertisement", "sponsored", "sponsor", "skip ad"
    )
    private val actionLabels = listOf(
        "跳过广告", "跳过", "关闭广告", "关闭", "skip ad", "skip", "close ad"
    )

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED &&
            event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return

        val root = rootInActiveWindow ?: return
        val packageName = event.packageName?.toString() ?: return
        val prefs = getSharedPreferences("settings", MODE_PRIVATE)
        val allowed = prefs.getStringSet("enabled_packages", emptySet()) ?: emptySet()
        if (packageName !in allowed) return

        val pageText = buildString {
            append(event.text.joinToString(" "))
            append(" ")
            append(root.contentDescription ?: "")
            append(" ")
            append(root.text ?: "")
        }.lowercase(Locale.ROOT)

        if (adContext.none { pageText.contains(it) }) return

        val target = findActionNode(root) ?: return
        val clicked = target.performAction(AccessibilityNodeInfo.ACTION_CLICK)
        if (clicked) {
            AdEventStore(applicationContext).use {
                it.record(packageName, "点击明确的广告跳过/关闭控件")
            }
        }
    }

    private fun findActionNode(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        val label = listOfNotNull(node.text?.toString(), node.contentDescription?.toString())
            .joinToString(" ").lowercase(Locale.ROOT)
        if (actionLabels.any { label == it || label.contains(it) } &&
            node.isEnabled && node.isClickable) return node

        for (index in 0 until node.childCount) {
            val child = node.getChild(index) ?: continue
            val found = findActionNode(child)
            if (found != null) return found
        }
        return null
    }

    override fun onInterrupt() = Unit
}
