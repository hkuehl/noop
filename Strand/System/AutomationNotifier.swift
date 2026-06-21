import Foundation
import UserNotifications

/// Posts local notifications when automations fire — so the user can tell WHICH automation buzzed
/// their strap without opening the strap log. Mirrors `BatteryNotifier` / `IllnessNotifier` in
/// pattern: authorization is requested up front (when the relevant toggle is enabled), and at fire
/// time we only check status (no second system prompt). On-device only.
enum AutomationNotifier {

    static func requestAuthorization() {
        UNUserNotificationCenter.current()
            .requestAuthorization(options: [.alert, .sound]) { _, _ in }
    }

    /// Called when the inactivity reminder buzzes the strap.
    static func postInactivity(minutes: Int) {
        post(identifier: "automation-inactivity",
             title: "Inactivity reminder",
             body: "You've been sitting for \(minutes) minutes — time to move.")
    }

    /// Called when the strap's firmware smart alarm fires (STRAP_DRIVEN_ALARM_EXECUTED event).
    static func postSmartAlarm() {
        post(identifier: "automation-smart-alarm",
             title: "Smart alarm",
             body: "Your strap just buzzed your wake alarm.")
    }

    private static func post(identifier: String, title: String, body: String) {
        let center = UNUserNotificationCenter.current()
        center.getNotificationSettings { settings in
            guard settings.authorizationStatus == .authorized else { return }
            let content = UNMutableNotificationContent()
            content.title = title
            content.body = body
            content.sound = .default
            center.add(UNNotificationRequest(identifier: identifier,
                                             content: content, trigger: nil))
        }
    }
}
