import Foundation

/// A multicast stream of one-time events with no replay, like Android's `MutableSharedFlow()`.
///
/// - Each `subscribe()` returns a new stream, so a screen that disappears and appears again can listen
///   again (a finished `AsyncStream` cannot be iterated twice).
/// - Events sent while nobody listens are dropped, as on Android (replay 0).
/// - Two identical events in a row are both delivered.
@MainActor
public final class EventChannel<Event: Sendable> {
    private var continuations: [UUID: AsyncStream<Event>.Continuation] = [:]

    public init() {}

    /// How many streams are listening. For tests.
    public var subscriberCount: Int { continuations.count }

    public func subscribe() -> AsyncStream<Event> {
        let (stream, continuation) = AsyncStream<Event>.makeStream(bufferingPolicy: .unbounded)
        let id = UUID()
        continuations[id] = continuation
        continuation.onTermination = { [weak self] _ in
            Task { @MainActor in self?.continuations[id] = nil }
        }
        return stream
    }

    public func send(_ event: Event) {
        for continuation in continuations.values {
            continuation.yield(event)
        }
    }
}
