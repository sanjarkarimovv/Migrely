/// Navigation events and notifications travel on one channel, so a screen subscribes once, before
/// `onEnter`, and the two keep their order.
public enum ViewModelEvent<Notification: PresentationNotification>: Sendable {
    case navigation(any PresentationNavigationEvent)
    case notification(Notification)
}
