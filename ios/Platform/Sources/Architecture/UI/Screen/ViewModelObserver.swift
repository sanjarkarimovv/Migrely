import ArchitecturePresentation
import SwiftUI

/// Connects a screen to its view model, the iOS twin of Android's `ViewModelObserver` and
/// `ScreenEnterObserver`.
///
/// - Subscribes to the view model's events before it calls `onEnter`, so nothing sent during
///   `onEnter` is lost.
/// - `onEnter` runs once per screen; `onResume` runs when the screen appears again (back from a pushed
///   screen) and when the app returns from the background while the screen is visible. A screen hidden under a
///   pushed one is not resumed: it is not listening, and it resumes when it appears again.
/// - The subscription ends with the screen's task, so a screen that leaves stops listening.
public struct ViewModelObserver<ViewState: Sendable & Equatable, Notification: PresentationNotification>:
    ViewModifier
{
    private let viewModel: BaseViewModel<ViewState, Notification>
    private let onEnter: @MainActor () -> Void
    private let onResume: @MainActor () -> Void
    private let onNavigationEvent: @MainActor (any PresentationNavigationEvent) -> Void
    private let onNotification: @MainActor (Notification) -> Void

    @State private var hasEntered = false
    @State private var isVisible = false
    @State private var wasInBackground = false
    @Environment(\.scenePhase) private var scenePhase

    public init(
        viewModel: BaseViewModel<ViewState, Notification>,
        onEnter: @escaping @MainActor () -> Void,
        onResume: @escaping @MainActor () -> Void = {},
        onNavigationEvent: @escaping @MainActor (any PresentationNavigationEvent) -> Void,
        onNotification: @escaping @MainActor (Notification) -> Void = { _ in }
    ) {
        self.viewModel = viewModel
        self.onEnter = onEnter
        self.onResume = onResume
        self.onNavigationEvent = onNavigationEvent
        self.onNotification = onNotification
    }

    public func body(content: Content) -> some View {
        content
            .onAppear { isVisible = true }
            .onDisappear { isVisible = false }
            .task {
                let events = viewModel.events.subscribe()
                if hasEntered {
                    onResume()
                } else {
                    hasEntered = true
                    onEnter()
                }
                for await event in events {
                    switch event {
                    case .navigation(let navigationEvent):
                        onNavigationEvent(navigationEvent)
                    case .notification(let notification):
                        onNotification(notification)
                    }
                }
            }
            .onChange(of: scenePhase) { _, newPhase in
                switch newPhase {
                case .background:
                    wasInBackground = true
                case .active where wasInBackground && hasEntered && isVisible:
                    wasInBackground = false
                    onResume()
                default:
                    break
                }
            }
    }
}
